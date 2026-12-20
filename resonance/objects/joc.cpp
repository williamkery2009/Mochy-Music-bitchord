#include "openjoc.h"
#include <algorithm>
#include <cmath>
#include <cstdint>

// One session per ExoPlayer decoder, including the preloaded AutoMix deck.
static openjoc_decoder* createSession() {
    openjoc_decoder_config c{};
    if (openjoc_decoder_config_init_v1_7(&c)!=OPENJOC_STATUS_OK) return nullptr;
    c.render_mode=OPENJOC_RENDER_BINAURAL;
    c.virtual_layout="7.1.4";
    c.hrtf_preset=OPENJOC_HRTF_SADIE_D1_KU100;
    c.lfe_policy=OPENJOC_LFE_EQUAL_POWER_DUAL_MONO;
    c.drc=OPENJOC_DRC_DISABLED;
    openjoc_decoder *session=nullptr;
    return openjoc_decoder_create(&c,&session)==OPENJOC_STATUS_OK ? session : nullptr;
}

// Keep quiet passages quiet. Apply a fixed +3 dB trim with a linked soft knee.
static void copyStereo(const float *src, float *dst, size_t frames) {
    for(size_t i=0;i<frames*2;i+=2) {
        const float l=src[i], r=src[i+1];
        float gain=1.41253754f;
        float peak=gain*std::max(std::abs(l),std::abs(r));
        if (!std::isfinite(l)||!std::isfinite(r)||!std::isfinite(peak)) {
            dst[i]=dst[i+1]=0;
            continue;
        }
        if (peak>.9f) gain*=(1.f-.1f/(1.f+10.f*(peak-.9f)))/peak;
        dst[i]=std::clamp(l*gain,-1.f,1.f);
        dst[i+1]=std::clamp(r*gain,-1.f,1.f);
    }
}

// Each Media3 sample must contain one complete E-AC-3 access unit.
// The direct API validates JOC and object metadata before accepting the packet.
static int process(openjoc_decoder *d,const uint8_t *packet,size_t bytes,float *out,size_t capacity) {
    auto status=packet ? openjoc_decoder_send_packet(d,packet,bytes,OPENJOC_NO_PTS,0)
                       : openjoc_decoder_drain(d);
    if(status==OPENJOC_STATUS_NEED_MORE_INPUT || status==OPENJOC_STATUS_END_OF_STREAM) return 0;
    if(status!=OPENJOC_STATUS_FRAME_AVAILABLE) return -1;
    size_t used=0;
    for (;;) {
        openjoc_pcm_frame f{};
        f.struct_size=sizeof(f);
        status=openjoc_decoder_receive_frame(d,&f);
        if(status==OPENJOC_STATUS_NEED_MORE_INPUT || status==OPENJOC_STATUS_END_OF_STREAM) break;
        if(status!=OPENJOC_STATUS_FRAME_AVAILABLE || f.sample_format!=1 || f.channel_count!=2 ||
           f.sample_rate!=48000 || !f.data || !f.sample_count || f.sample_count>(capacity-used)/8 ||
           f.data_len!=8*f.sample_count) return -1;
        copyStereo(f.data,out+used/4,f.sample_count);
        used+=f.data_len;
    }
    return static_cast<int>(used);
}

#ifndef HOST_TEST
#include <jni.h>
#define BRIDGE(name) Java_androidx_media3_decoder_ffmpeg_FfmpegAudioDecoder_##name
extern "C" JNIEXPORT jlong JNICALL BRIDGE(jocCreate)(JNIEnv*,jclass) {
    return reinterpret_cast<jlong>(createSession());
}
extern "C" JNIEXPORT void JNICALL BRIDGE(jocClose)(JNIEnv*,jclass,jlong h) {
    if(h) openjoc_decoder_destroy(reinterpret_cast<openjoc_decoder*>(h));
}
extern "C" JNIEXPORT jint JNICALL BRIDGE(jocProcess)(JNIEnv* env,jclass,jlong h,jobject in,jint size,jobject out) {
    if(!h || !out || size<0 || (in && (!size || size>env->GetDirectBufferCapacity(in)))) return -1;
    auto *data=in ? static_cast<uint8_t*>(env->GetDirectBufferAddress(in)) : nullptr;
    auto *pcm=static_cast<float*>(env->GetDirectBufferAddress(out));
    auto capacity=env->GetDirectBufferCapacity(out);
    if((in && !data) || !pcm || capacity<8 || capacity>INT32_MAX) return -1;
    return process(reinterpret_cast<openjoc_decoder*>(h),data,size,pcm,capacity);
}
#endif
