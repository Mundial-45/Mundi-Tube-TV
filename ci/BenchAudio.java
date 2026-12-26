import com.google.android.exoplayer2.audio.DialogueDsp;
import java.nio.*;
import java.util.Random;
public class BenchAudio {
 public static void main(String[] args) {
  DialogueDsp dsp = new DialogueDsp();
  ByteBuffer in=ByteBuffer.allocate(1920).order(ByteOrder.LITTLE_ENDIAN);
  ByteBuffer out=ByteBuffer.allocate(1920).order(ByteOrder.LITTLE_ENDIAN);
  new Random(17).nextBytes(in.array());
  int[][] settings={{1,80,-3,2,0,50,1,0,0,0,35},{1,65,-6,1,-2,95,1,-5,0,0,65}};
  long start=System.nanoTime(),checksum=0;
  for(int block=0;block<180000;block++){
   dsp.process(in.rewind(),out.clear(),48000,2,settings[(block/500)%2]);
   if(out.position()!=1920||in.hasRemaining())throw new AssertionError();
   checksum+=out.getShort(0);
  }
  System.out.println("1800 s stereo PCM16 / 48 kHz, alternating settings, no frame loss, JVM ms="+(System.nanoTime()-start)/1000000+" checksum="+checksum);
 }
}
