import com.google.android.exoplayer2.audio.SpeechFocus;
import java.nio.*;
public class MeasureFocus {
    public static void main(String[] args) throws Exception {
        byte[] source=System.in.readAllBytes();
        ByteBuffer in=ByteBuffer.wrap(source).order(ByteOrder.LITTLE_ENDIAN);
        ByteBuffer out=ByteBuffer.allocate(source.length).order(ByteOrder.LITTLE_ENDIAN);
        SpeechFocus processor=new SpeechFocus();
        processor.process(in,out,48000,1,Integer.parseInt(args[0]));
        processor.drain(out);
        if (!SpeechFocus.supported(48000) || processor.overloaded() || out.hasRemaining())
            throw new IllegalStateException("PCM path unavailable or incomplete");
        System.out.write(out.array());
    }
}
