package com.google.android.exoplayer2.audio;

import com.google.android.exoplayer2.C;
import java.nio.ByteBuffer;

public final class MundiProcessor extends BaseAudioProcessor {
    private final DialogueDsp dsp = new DialogueDsp();
    public static volatile int[] settings = new int[10];
    public static volatile long lastPcm;
    public static volatile int mode;
    private final SpeechFocus focus=new SpeechFocus();
    private ByteBuffer work=ByteBuffer.allocateDirect(0).order(java.nio.ByteOrder.nativeOrder());

    @Override public boolean configure(int hz, int channels, int format) {
        boolean changed = setInputFormat(hz, channels, format);
        if (changed && isActive() && hz > 0) dsp.configureLeveler(hz);
        return changed;
    }

    @Override public boolean isActive() {
        return super.isActive() && encoding == C.ENCODING_PCM_16BIT &&
                (channelCount == 1 || channelCount == 2);
    }

    @Override protected void onFlush() {
        dsp.reset();
        focus.reset();
        mode=0;
    }

    @Override public void queueInput(ByteBuffer input) {
        lastPcm = android.os.SystemClock.elapsedRealtime();
        int[] p=settings;
        int amount=p.length>21 && p[0]!=0?p[21]:0;
        mode=amount==0?0:(!SpeechFocus.supported(sampleRateHz)||focus.overloaded()?2:1);
        int capacity=input.remaining()+focus.pending();
        if(amount==0 && focus.pending()==0){
            ByteBuffer output=replaceOutputBuffer(capacity);
            dsp.process(input,output,sampleRateHz,channelCount,p);
            output.flip();
            return;
        }
        if(work.capacity()<capacity)work=ByteBuffer.allocateDirect(capacity+4096).order(java.nio.ByteOrder.nativeOrder());
        work.clear();
        focus.process(input,work,sampleRateHz,channelCount,amount);
        work.flip();
        ByteBuffer output=replaceOutputBuffer(work.remaining());
        dsp.process(work,output,sampleRateHz,channelCount,p);
        output.flip();
    }

    @Override protected void onQueueEndOfStream(){
        if(focus.pending()==0)return;
        work.clear();
        focus.drain(work);
        work.flip();
        ByteBuffer output=replaceOutputBuffer(work.remaining());
        dsp.process(work,output,sampleRateHz,channelCount,settings);
        output.flip();
    }
}
