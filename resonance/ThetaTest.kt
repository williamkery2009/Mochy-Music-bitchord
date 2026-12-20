package com.music.bitchord.playback.audio
import kotlin.math.*
fun main() {
 check(ThetaProfile.matches(true,"USB-Audio - AB13X USB Audio",false))
 check(!ThetaProfile.matches(true,"Other",false))
 check(ThetaProfile.matches(true,"Other",true))
 check(!ThetaProfile.matches(false,"AB13X",true))
 for(rate in listOf(44100,48000,96000,192000)) {
  val p=ThetaProfile()
  p.configure(rate)
  val b=AudioBlock(2,1024); b.reset(1024)
  fun test(hz:Int,m:Int,objects:Boolean=false):Double{
   p.clear()
   var ref=0.0;var out=0.0
   repeat(16){n->
    for(i in 0..1023){
     val x=(.12*sin(2*PI*hz*(n*1024+i)/rate)).toFloat()
     b.samples[2*i]=x;b.samples[2*i+1]=-x
     if(n>=12)ref+=x*x
    }
    p.render(b,m,true,objects)
    for(i in 0..1023){
     val y=b.samples[2*i]
     check(y.isFinite() && y == -b.samples[2*i+1])
     if(n>=12)out+=y*y
    }
   }
   return 10*log10(out/ref)
  }
  check(test(100,0)==0.0)
  val balanced=test(100,1);val bass=test(100,2);val obj=test(100,1,true)
  val mid=test(330,1);val high=test(2350,1)
  println("$rate Hz: 100 Hz balanced=$balanced, bass=$bass, objects=$obj; 330 Hz=$mid, 2350 Hz=$high")
  check(balanced in 1.4..2.0 && bass in 2.5..3.3 && obj in .8..1.2 && mid<0 && high>0)
  val copy=b.samples.clone()
  check(!p.render(b,2,false,false) && b.samples.contentEquals(copy))
 }
}
