#include "voicing.h"
#include <cassert>
#include <cstdio>
#include <limits>

static float response(int mode,int hz,float right) {
    Voicing v;
    float src[3072],out[3072];
    double energy=0, input=0;
    for(int n=0;n<32;n++) {
        for(int i=0;i<1536;i++) {
            src[i*2]=.1f*std::sin((n*1536+i)*6.283185307179586*hz/48000);
            src[i*2+1]=src[i*2]*right;
        }
        v.render(src,out,1536,mode);
        for(int i=0;i<3072;i+=2) {
            assert(out[i+1]==out[i]*right);
            energy+=out[i]*out[i];
            input+=src[i]*src[i];
        }
    }
    return 10*std::log10(energy/input)-3;
}
int main(){
    float bass=response(1,60,1), vocal=response(1,2000,1), side=response(2,5000,-1);
    printf("Relative to neutral: bass %.2f dB, center %.2f dB, side %.2f dB\n",bass,vocal,side);
    assert(bass>1 && bass<2 && vocal>.4f && vocal<1.5f && side>1 && side<1.5f);
    assert(std::abs(response(0,900,1))<.001f);
    assert(std::abs(response(2,50,-1))<.06f);
    Voicing v;
    float src[3072]{},out[3072];
    src[400]=4; src[401]=-2;
    v.render(src,out,1536,0);
    assert(out[400]<=.966f && out[401]==-.5f*out[400] && v.gain<.6f);
    for(auto& x:src) x=.1f;
    src[0]=std::numeric_limits<float>::quiet_NaN();
    for(int i=0;i<20;i++) {
        v.render(src,out,1536,i%3);
        for(float x:out) assert(std::isfinite(x) && std::abs(x)<.966f);
    }
    assert(v.gain>.99f);
}
