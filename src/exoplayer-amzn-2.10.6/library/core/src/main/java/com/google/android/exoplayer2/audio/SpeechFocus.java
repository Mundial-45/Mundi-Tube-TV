package com.google.android.exoplayer2.audio;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Streaming speech estimate at 48 kHz, with one 10 ms block of lookahead. */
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
    private final float[] modelBlock=new float[N];
    private int frames = N;
    private ByteBuffer state;
    private int used,channels;
    private final InferenceTiming timing = new InferenceTiming();
    private boolean primed,overload;
    private float mix;
    public static boolean supported(int rate){return size>0 && (rate==48000 || rate==44100);}
    public boolean overloaded(){return overload;}
    public int inferenceUs(){return (int) (timing.averageNs / 1000);}
    public int inferenceBudgetUs(){return (int) (timing.budgetNs / 1000);}

    // Protect the decoder and UI from sustained inference cost. Isolated stalls
    // are tolerated. The budget tracks each sample rate's actual block duration.
    static final class InferenceTiming {
        private long averageNs, budgetNs;
        private int recentSlow, samples;

        boolean record(long elapsedNs, int rate) {
            budgetNs = 6_500_000L; // 65% of one 10 ms source block
            averageNs = samples == 0 ? elapsedNs : averageNs + (elapsedNs - averageNs) / 8;
            recentSlow = ((recentSlow << 1) | (elapsedNs > budgetNs ? 1 : 0)) & 0xFFFF;
            samples = Math.min(16, samples + 1);
            return (recentSlow & 0x3F) == 0x3F
                    || (samples == 16 && Integer.bitCount(recentSlow) >= 10);
        }

        void reset() {
            averageNs = budgetNs = 0;
            recentSlow = samples = 0;
        }
    }
    public int pending(){return channels*2*(used+(primed?frames:0));}

    static void resample(float[] input, int inputFrames, float[] output, int outputFrames) {
        for (int i = 0; i < outputFrames; i++) {
            int position = i * inputFrames;
            int index = position / outputFrames;
            int next = Math.min(inputFrames - 1, index + 1);
            float fraction = (position % outputFrames) / (float) outputFrames;
            output[i] = input[index] + (input[next] - input[index]) * fraction;
        }
    }

    public void prepare(int rate) {
        if (supported(rate) && state == null) {
            state = ByteBuffer.allocateDirect(size).order(ByteOrder.nativeOrder());
            start(state);
        }
    }
    public void reset(){
        used=0; primed=overload=false; mix=0;
        timing.reset();
        if(state!=null)start(state);
    }
    public void drain(ByteBuffer out){
        if(primed)for(int i=0;i<frames*channels;i++)out.putShort(previous[i]);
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
        prepare(rate);
        int nextFrames = rate / 100;
        if (pending() > 0 && (channels != ch || frames != nextFrames)) drain(out);
        channels=ch;
        frames = nextFrames;
        boolean convertRate = frames != N;
        float target=reduction<=85 ? reduction*.01f : .85f+.002f*(Math.min(100,reduction)-85);
        while(in.remaining()>=2*ch){
            short l=history[used*ch]=in.getShort();
            short r=ch==1?l:(history[used*ch+1]=in.getShort());
            mono[used++]=(l+r)*.5f;
            if(used<frames)continue;
            long time=System.nanoTime();
            if (convertRate) {
                resample(mono, frames, modelBlock, N);
                infer(state, modelBlock);
                resample(modelBlock, N, mono, frames);
            } else {
                infer(state, mono);
            }
            long cost=System.nanoTime()-time;
            boolean overBudget = timing.record(cost, rate);
            if(primed){
                double dry=1, wet=1;
                for(int i=0;i<frames;i++){
                    float center=ch==1?previous[i]:(previous[2*i]+previous[2*i+1])*.5f;
                    dry+=center*center; wet+=mono[i]*mono[i];
                }
                // Ease back when the estimate would erase a quiet syllable.
                float ratio=(float)Math.sqrt(wet/dry);
                float safe=overBudget?0:target*Math.min(1f,.55f+1.35f*ratio);
                for(int i=0;i<frames;i++){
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
            System.arraycopy(history,0,previous,0,ch*frames);
            used=0; primed=true;
            if(overBudget){
                overload=true;
                drain(out);
                out.put(in);
                return;
            }
        }
    }
}
