#pragma once
#include <algorithm>
#include <cmath>
#include <cstddef>

// The JOC bridge accepts only 48 kHz stereo output. All filter state belongs to
// one decoder and is reset on a seek. No allocation, extra delay or shared deck state.
struct Voicing {
    float bass=0, body=0, presence=0, lowSide=0;
    float tone=0, space=0, gain=1;
    bool initialized=false;

    void render(const float* src, float* dst, size_t frames, int mode) {
        const float warm = mode==1 ? 1.f : mode==2 ? .60f : 0.f;
        const float wide = mode==2 ? 1.f : 0.f;
        if (!initialized) { tone=warm; space=wide; initialized=true; }
        // Matched one-pole sections at 145, 950, 4200 and 500 Hz.
        for(size_t i=0; i<frames*2; i+=2) {
            tone += .00104f*(warm-tone);
            space += .00104f*(wide-space);
            const float l=src[i], r=src[i+1];
            if (!std::isfinite(l) || !std::isfinite(r) || std::abs(l)>128 || std::abs(r)>128) {
                dst[i]=dst[i+1]=0;
                continue;
            }
            const float mid=.5f*(l+r), side=.5f*(l-r);
            bass += .01880f*(mid-bass);
            body += .11693f*(mid-body);
            presence += .42292f*(mid-presence);
            lowSide += .06335f*(side-lowSide);
            // Keep low frequencies anchored and keep the centre in both ears.
            const float center=mid+tone*(.19f*bass+.18f*(presence-body));
            const float ambient=side+.16f*space*(side-lowSide);
            dst[i]=1.41253754f*(center+ambient);
            dst[i+1]=1.41253754f*(center-ambient);
        }
        // Scan backwards within the decoded packet for a 2 ms attack.
        // Carry a linked 90 ms release across packets. A peak on either
        // side reduces both gains equally, preserving interaural level cues.
        float ahead=1;
        for(size_t i=frames; i>0; --i) {
            float* pair=dst+2*(i-1);
            const float peak=std::max(std::abs(pair[0]),std::abs(pair[1]));
            const float target=peak>.965f ? .965f/peak : 1.f;
            ahead=std::min(target,ahead+1.f/96.f);
            // Store the envelope separately from PCM in bounded scratch.
            envelope[i-1]=ahead;
        }
        for(size_t i=0;i<frames;i++) {
            gain=std::min(envelope[i],gain+.00023145f*(1.f-gain));
            dst[2*i]*=gain;
            dst[2*i+1]*=gain;
        }
    }
    static constexpr size_t maxFrames=16384;
    float envelope[maxFrames]{};
};
