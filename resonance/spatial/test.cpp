#define HOST_TEST
#include "headphones.cpp"
#include <cassert>
#include <random>
#include <vector>
#include <cstdio>
int main() {
    std::mt19937 gen(17);
    for(int rate:{44100,48000}) for(int ch:{2,6,8}) {
        constexpr int n=4096;
        std::vector<float> x(n*ch), y(n*2), z(n*2);
        float h[1024]{};
        for(int c=0;c<ch;c++) {
            x[c]=1;
            binaural(x.data(),y.data(),n,ch,rate,h);
            x[c]=0;
            float l=0,r=0;
            for(int i=0;i<n;i++) {
                l+=y[2*i]*y[2*i]; r+=y[2*i+1]*y[2*i+1];
                if(c==2||c==3) assert(y[2*i]==y[2*i+1]);
                if(i>=128) assert(!y[2*i]&&!y[2*i+1]);
            }
            assert(l>0 && r>0);
            if(c!=2 && c!=3) assert(c%2 ? r>l : l>r);
        }
        if (ch>2) {
            std::vector<float> pair(2*n), ref(2*n);
            float history[1024]{};
            for(int i=0;i<n;++i) {
                pair[2*i]=x[i*ch]=.12f*std::sin(i*.068f);
                pair[2*i+1]=x[i*ch+1]=.16f*std::cos(i*.11f);
            }
            binaural(pair.data(),ref.data(),n,2,rate,history);
            binaural(x.data(),y.data(),n,ch,rate,h);
            for(int i=0;i<2*n;++i) assert(std::abs(y[i]-ref[i])<1e-6f);
            std::fill_n(h,1024,0.f);
        }
        for(auto &v:x) v=std::uniform_real_distribution<float>(-1,1)(gen);
        binaural(x.data(),y.data(),n,ch,rate,h);
        std::fill_n(h,1024,0.f);
        for(int i=0;i<n;) {
            int len=std::min(n-i,1+int(gen()%257));
            binaural(x.data()+i*ch,z.data()+i*2,len,ch,rate,h);
            i+=len;
        }
        for(int i=0;i<2*n;i++) assert(std::abs(y[i]-z[i])<1e-5 && std::abs(y[i])<=1);
        printf("passed %d Hz, %d channels\n",rate,ch);
    }
}
