import com.google.android.exoplayer2.audio.DialogueDsp;
import java.nio.*;
import java.util.*;

class TestAudio {
    static ByteBuffer process(ByteBuffer input,int[] settings,int channels,int rate) {
        ByteBuffer out=ByteBuffer.allocate(input.remaining()).order(ByteOrder.LITTLE_ENDIAN);
        new DialogueDsp().process(input,out,rate,channels,settings);
        assert !input.hasRemaining() && !out.hasRemaining();
        return out.flip();
    }

    static double energy(int hz,int voice) {
        ByteBuffer in=ByteBuffer.allocate(96000).order(ByteOrder.LITTLE_ENDIAN);
        for(int i=0;i<48000;i++) in.putShort((short)(1500*Math.sin(i*2*Math.PI*hz/48000)));
        ByteBuffer out=process(in.flip(),new int[]{1,voice,0,0,0,0,0,0,0,0},1,48000);
        double total=0;
        while(out.hasRemaining()) total+=Math.abs((int)out.getShort());
        return total;
    }

    static void bands(){
        int band=11;
        for(int hz:new int[]{31,63,125,250,500,1000,2000,4000,8000,16000}){
            ByteBuffer input=ByteBuffer.allocate(96000).order(ByteOrder.LITTLE_ENDIAN);
            for(int i=0;i<48000;i++)input.putShort((short)(2000*Math.sin(2*Math.PI*i*hz/48000)));
            for(int db:new int[]{-12,0,12}){
                int[] settings=new int[21];settings[0]=1;settings[band]=db;
                ByteBuffer y=process(input.rewind(),settings,1,48000);
                double rms=0;
                for(int i=24000;i<48000;i++){double x=y.getShort(i*2);rms+=x*x;}
                double measured=10*Math.log10(rms/(24000*2000000.));
                assert Math.abs(measured-db)<0.1:hz+" "+measured;
            }
            band++;
        }
        System.out.println("PASS: 10 bands, -12/0/12 dB within 0.1 dB");
    }
    static double leveledTone(int channels, int toneHz, int amplitude, boolean lufs) {
        int rate = 48000;
        int frames = 20 * rate;
        DialogueDsp dsp = new DialogueDsp();
        dsp.configureLeveler(rate);
        ByteBuffer in = ByteBuffer.allocate(frames * channels * 2).order(ByteOrder.LITTLE_ENDIAN);
        ByteBuffer out = ByteBuffer.allocate(in.capacity()).order(ByteOrder.LITTLE_ENDIAN);
        for (int i = 0; i < frames; i++) {
            short sample = (short) (amplitude * Math.sin(i * 2.0 * Math.PI * toneHz / rate));
            for (int c = 0; c < channels; c++) in.putShort(sample);
        }
        int[] settings = new int[26];
        settings[0] = 1;
        settings[6] = 100;
        settings[25] = lufs ? 1 : 0;
        dsp.process(in.flip(), out, rate, channels, settings);
        assert out.position() == frames * channels * 2;
        double inputPower = 0, outputPower = 0;
        for (int i = (frames - rate) * channels * 2; i < out.position(); i += 2) {
            double input = in.getShort(i), output = out.getShort(i);
            inputPower += input * input;
            outputPower += output * output;
        }
        return 10 * Math.log10(outputPower / inputPower);
    }

    static void loudness() {
        double mono = leveledTone(1, 1000, 5000, true);
        double stereo = leveledTone(2, 1000, 5000, true);
        assert Math.abs(mono + .67) < .15 : mono;
        assert Math.abs(stereo + 3) < .05 : stereo;
        assert Math.abs(leveledTone(1, 1000, 40, true)) < .05;
        assert leveledTone(1, 40, 5000, true) > 1;
        assert Math.abs(leveledTone(2, 1000, 5000, false) - mono) < .15;
        System.out.println("PASS: K weighting, stereo sum, silence gate and RMS compatibility");
    }

    public static void main(String[] args) {
        bands();
        loudness();
        for(int rate:new int[]{44100,48000}) for(int channels:new int[]{1,2}) {
            ByteBuffer in=ByteBuffer.allocate(rate*channels*2).order(ByteOrder.LITTLE_ENDIAN);
            new Random(42).nextBytes(in.array());
            assert Arrays.equals(in.array(),process(in,new int[10],channels,rate).array());
            ByteBuffer out=process(in.rewind(),new int[]{1,100,12,12,12,90,1,12,0,1},channels,rate);
            while(out.hasRemaining()) {
                int x=out.getShort();
                assert Math.abs(x)<=32000;
                if(channels==2) assert x==out.getShort();
            }
            if(channels==2) {
                out=process(in.rewind(),new int[]{1,0,0,0,0,0,0,0,100,0},2,rate);
                while(out.hasRemaining()) {assert out.getShort()==0;out.getShort();}
            }
        }
        for(int reduction:new int[]{0,50,100}){
            ByteBuffer pair=ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN);
            pair.putShort((short)4000).putShort((short)-4000).putShort((short)3000).putShort((short)3000);
            ByteBuffer y=process(pair.flip(),new int[]{1,0,0,0,0,0,0,0,0,0,reduction},2,48000);
            assert y.getShort()==4000-40*reduction && y.getShort()==-4000+40*reduction;
            assert y.getShort()==3000 && y.getShort()==3000;
        }
        assert energy(2200,100)>1.5*energy(2200,0);
        assert energy(80,100)<.8*energy(80,0);
        System.out.println("PASS: bypass, frame count, peak, mono, pan, voice response");
    }
}
