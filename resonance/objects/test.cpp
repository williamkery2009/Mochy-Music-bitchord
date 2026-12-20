#define HOST_TEST
#include "joc.cpp"
#include <cassert>
#include <cstdio>
int main(int argc,char** argv) {
    assert(argc==2);
    for(bool kemar:{false,true}) {
    auto *fp=fopen(argv[1],"rb");
    assert(fp);
    uint8_t packet[4096];
    float out[32768];
    auto *d=createSession(kemar);
    assert(d);
    int samples=0, count=0;
    auto verify=[&](int n) {
        if(n<0) std::fprintf(stderr,"%s\n",openjoc_decoder_last_error(d->decoder));
        assert(n>=0 && n%8==0);
        for(int i=0;i<n/4;i++) assert(std::isfinite(out[i]) && std::abs(out[i])<=1);
        samples+=n/8;
    };
    while(fread(packet,1,sizeof(packet),fp)==sizeof(packet)) {
        verify(process(d,packet,sizeof(packet),out,sizeof(out)));
        ++count;
    }
    verify(process(d,nullptr,0,out,sizeof(out)));
    printf("JOC 7.1.4 to binaural: %d packets, %d stereo frames at 48 kHz\n",count,samples);
    assert(count>2 && samples>=count*1536);
    delete d;
    d=createSession(kemar);
    assert(d);
    std::fill_n(packet,sizeof(packet),0);
    assert(process(d,packet,sizeof(packet),out,sizeof(out))<0);
    delete d;
    fclose(fp);
    }
}
