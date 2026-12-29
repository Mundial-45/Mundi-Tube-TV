package com.google.android.exoplayer2.audio;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Streaming speech estimate. The model outputs the previous 480 frames. */
public final class SpeechFocus {
    private static final int N=480;
    private static native int bytes();
    private static native void start(ByteBuffer state);
    private static synchronized native void infer(ByteBuffer state,float[] mono);
    private static final int size;
    static {
        int n=0;
        try { System.loadLibrary("mundispeech"); n=bytes(); } catch(LinkageError ignored) {}
        size=n;
    }
    private final short[] history=new short[N*2], previous=new short[N*2];
    private final float[] mono=new float[N];
    private ByteBuffer state;
    private int used,channels,slow;
    private boolean primed,overload;
    private float mix;
    public static boolean supported(int rate){return size>0 && (rate==48000 || rate==44100);}
    public boolean overloaded(){return overload;}
    public int pending(){return channels*2*(used+(primed?N:0));}
    public void reset(){
        used=slow=0; primed=overload=false; mix=0;
        if(state!=null)start(state);
    }
    public void drain(ByteBuffer out){
        if(primed)for(int i=0;i<N*channels;i++)out.putShort(previous[i]);
        for(int i=0;i<used*channels;i++)out.putShort(history[i]);
        used=0; primed=false; mix=0;
        if(state!=null)start(state);
    }
    public void process(ByteBuffer in,ByteBuffer out,int rate,int ch,int reduction){
        process(in, out, rate, ch, reduction, false);
    }

    public void process(ByteBuffer in, ByteBuffer out, int rate, int ch, int reduction,
                        boolean original) {
        if(reduction<=0 || !supported(rate) || overload){
            if(pending()>0)drain(out);
            out.put(in);
            return;
        }
        if(state==null){state=ByteBuffer.allocateDirect(size).order(ByteOrder.nativeOrder());start(state);}
        channels=ch;
        float target=reduction<=85 ? reduction*.01f : .85f+.002f*(Math.min(100,reduction)-85);
        while(in.remaining()>=2*ch){
            short l=history[used*ch]=in.getShort();
            short r=ch==1?l:(history[used*ch+1]=in.getShort());
            mono[used++]=(l+r)*.5f;
            if(used<N)continue;
            long time=System.nanoTime();
            infer(state,mono);
            long cost=System.nanoTime()-time;
            slow=cost>6500000L?slow+1:Math.max(0,slow-1);
            if(primed){
                double dry=1, wet=1;
                for(int i=0;i<N;i++){
                    float center=ch==1?previous[i]:(previous[2*i]+previous[2*i+1])*.5f;
                    dry+=center*center; wet+=mono[i]*mono[i];
                }
                // Ease back when the estimate would erase a quiet syllable.
                float ratio=(float)Math.sqrt(wet/dry);
                float safe=slow>=6?0:target*Math.min(1f,.55f+1.35f*ratio);
                for(int i=0;i<N;i++){
                    mix+=(safe<mix?.018f:.002f)*(safe-mix);
                    float voice=mono[i]*1.48f;
                    for(int c=0;c<ch;c++){
                        float sample=(1-mix)*previous[i*ch+c]+mix*voice;
                        float excess=Math.abs(sample)-28000f;
                        if(excess>0)sample=Math.copySign(28000f+4760f*excess/(4760f+excess),sample);
                        out.putShort(original ? previous[i*ch+c] : (short)sample);
                    }
                }
            }
            System.arraycopy(history,0,previous,0,ch*N);
            used=0; primed=true;
            if(slow>=6){
                overload=true;
                drain(out);
                out.put(in);
                return;
            }
        }
    }
}
