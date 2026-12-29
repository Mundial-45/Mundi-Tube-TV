import com.google.android.exoplayer2.audio.SpeechFocus;
import java.nio.*;
class TestSpeech {
 static ByteBuffer buffer(int n){return ByteBuffer.allocateDirect(n).order(ByteOrder.nativeOrder());}
 public static void main(String[] args){
  assert SpeechFocus.supported(48000);
  for(int rate:new int[]{44100,48000,32000})for(int channels:new int[]{1,2}){
   SpeechFocus f=new SpeechFocus();
   int frames=rate*3+71;
   ByteBuffer x=buffer(2*frames*channels), y=buffer(x.capacity());
   for(int i=0;i<frames;i++)for(int c=0;c<channels;c++)x.putShort((short)(4000*Math.sin(i*2*Math.PI*330/rate)));
   x.flip();
   int end=x.limit();
   while(x.position()<end){
    x.limit(Math.min(end,x.position()+2*channels*337));
    f.process(x,y,rate,channels,100);
    assert x.position()==y.position()+f.pending();
   }
   f.drain(y);
   assert y.position()==end;
   x.rewind(); y.flip();
   if(rate==32000)assert x.equals(y);
   else {
    double a=0,b=0;
    while(y.hasRemaining()){a+=Math.abs(x.getShort());b+=Math.abs(y.getShort());}
    assert b<a*.65 : b/a;
   }
   f.reset(); x.rewind(); y.clear();
   f.process(x,y,rate,channels,0);
   assert x.rewind().equals(y.flip());
   // An original comparison must preserve samples and buffer accounting.
   f.reset(); x.rewind(); y.clear();
   int compareEnd = x.limit();
   while (x.position() < compareEnd) {
    x.limit(Math.min(compareEnd, x.position() + 2 * channels * 337));
    f.process(x, y, rate, channels, 85, true);
    assert x.position() == y.position() + f.pending();
   }
   f.drain(y);
   assert x.rewind().equals(y.flip());
   // Switch the effect on/off before, inside and after inference boundaries.
   f.reset(); x.rewind(); y.clear();
   int block = 0;
   while (x.position() < compareEnd) {
    x.limit(Math.min(compareEnd, x.position() + 2 * channels * 137));
    int amount = block % 9 < 6 ? 65 : 0;
    f.process(x, y, rate, channels, amount, block % 2 == 0);
    assert x.position() == y.position() + f.pending();
    block++;
   }
   f.drain(y);
   assert y.position() == compareEnd && f.pending() == 0;
   x.limit(666*2*channels);x.rewind();y.clear();
   f.process(x,y,rate,channels,85);
   f.reset(); assert f.pending()==0;
  }
  System.out.println("SpeechFocus PCM tests passed");
 }
}
