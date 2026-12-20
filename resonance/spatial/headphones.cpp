#include <cmath>
#include <cstring>
#include <algorithm>
#ifdef __aarch64__
#include <arm_neon.h>
#endif
#include "kemar.h"

static float limitPeak(float v) {
    float excess = std::abs(v) - .9f;
    if (excess <= 0) return v;
    return std::copysign(1.f - .1f/(1.f+10.f*excess),v);
}

// Android interleaved FL FR [C LFE BL BR [SL SR]]. Each sink owns its history.
static void binaural(const float* in, float* out, int frames, int channels, int rate, float* history) {
    const auto& bank = kemar[rate == 48000];
    for (int start=0; start<frames; start+=128) {
        int n=std::min(128,frames-start);
        float left[128]{}, right[128]{}, lane[256];
        for (int ch=0; ch<channels; ++ch) {
            float* prev=history+128*ch;
            std::memcpy(lane,prev,128*sizeof(float));
            for(int i=0;i<n;++i) lane[128+i]=in[(start+i)*channels+ch];
            std::memcpy(prev,lane+n,128*sizeof(float));
            if(ch==3) {
                for(int i=0;i<n;++i) {
                    float bass=.5f*lane[128-32+i];
                    left[i]+=bass; right[i]+=bass;
                }
                continue;
            }
            int angle=ch<2 ? 0 : ch==2 ? 1 : channels==6 ? 2 : ch<6 ? 3 : 4;
            for(int k=0;k<128;++k) {
                const float* x=lane+128-k;
                float l=bank[angle][ch&1][k], r=bank[angle][1-(ch&1)][k];
                if(ch==2) l=r=.5f*(l+r);
                int i=0;
#ifdef __aarch64__
                for(;i+4<=n;i+=4) {
                    auto v=vld1q_f32(x+i);
                    vst1q_f32(left+i,vfmaq_n_f32(vld1q_f32(left+i),v,l));
                    vst1q_f32(right+i,vfmaq_n_f32(vld1q_f32(right+i),v,r));
                }
#endif
                for(;i<n;++i) {
                    left[i]+=x[i]*l;
                    right[i]+=x[i]*r;
                }
            }
        }
        // Equal reference level for the front pair across stereo and surround.
        // The previous 0.38 multichannel gain imposed an extra 5.05 dB cut.
        constexpr float gain=.68f;
        for(int i=0;i<n;++i) {
            const float peak=gain*std::max(std::abs(left[i]),std::abs(right[i]));
            const float linked=peak>.9f ? gain*limitPeak(peak)/peak : gain;
            out[2*(start+i)]=std::clamp(linked*left[i],-1.f,1.f);
            out[2*(start+i)+1]=std::clamp(linked*right[i],-1.f,1.f);
        }
    }
}

#ifndef HOST_TEST
#include <jni.h>
extern "C" JNIEXPORT void JNICALL
Java_com_music_bitchord_playback_audio_Headphones_render(
    JNIEnv* env,jobject,jfloatArray input,jfloatArray output,jint n,jint ch,jint rate,jobject storage) {
    auto* history=static_cast<float*>(env->GetDirectBufferAddress(storage));
    if(!history || n<1 || n>4096 || (ch!=2 && ch!=6 && ch!=8) ||
       env->GetDirectBufferCapacity(storage)<(1024+n*(ch+2))*4LL ||
       env->GetArrayLength(input)<n*ch || env->GetArrayLength(output)<n*2) return;
    float* in=history+1024;
    float* out=in+n*ch;
    env->GetFloatArrayRegion(input,0,n*ch,in);
    if(env->ExceptionCheck()) return;
    binaural(in,out,n,ch,rate,history);
    env->SetFloatArrayRegion(output,0,n*2,out);
}
#endif
