package com.google.android.exoplayer2.audio;

import com.google.android.exoplayer2.C;
import java.nio.ByteBuffer;

public final class MundiProcessor extends BaseAudioProcessor {
    private final DialogueDsp dsp = new DialogueDsp();
    public static volatile int[] settings = new int[10];
    public static final int LIGHT_ENGINE = 1;
    public static volatile boolean compareOriginal;
    public static volatile boolean deviceLightAudio;
    private static volatile long memoryPressureUntilMs;

    public static void onMemoryPressure() {
        memoryPressureUntilMs = android.os.SystemClock.elapsedRealtime() + 60_000L;
    }
    public static volatile int bufferedAudioUs;
    public static volatile int inferenceUs;
    public static volatile int inferenceBudgetUs;
    public static volatile String audioEngineReason = "disabled";
    public static volatile long lastPcm;
    public static volatile int mode;
    private final SpeechFocus focus=new SpeechFocus();
    private ByteBuffer work=ByteBuffer.allocateDirect(0).order(java.nio.ByteOrder.nativeOrder());

    @Override public boolean configure(int hz, int channels, int format) {
        boolean changed = setInputFormat(hz, channels, format);
        if (changed && isActive() && hz > 0) {
            dsp.configureLeveler(hz);
            focus.prepare(hz);
        }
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
        bufferedAudioUs=0;
        updateInferenceStats("disabled");
    }

    private void updateInferenceStats(String reason) {
        audioEngineReason = reason;
        inferenceUs = focus.inferenceUs();
        inferenceBudgetUs = focus.inferenceBudgetUs();
    }

    @Override public void queueInput(ByteBuffer input) {
        lastPcm = android.os.SystemClock.elapsedRealtime();
        int[] p=settings;
        boolean original = compareOriginal;
        boolean pressure = lastPcm < memoryPressureUntilMs;
        boolean light = deviceLightAudio || pressure || (p.length > 23 && p[23] == LIGHT_ENGINE);
        String lightReason = pressure ? "memory-pressure" : deviceLightAudio ? "device-light" : "manual-light";
        int amount=p.length>21 && p[0]!=0 && !light ? p[21] : 0;

        int capacity=input.remaining()+focus.pending();
        if(amount==0 && focus.pending()==0){
            ByteBuffer output=replaceOutputBuffer(capacity);
            mode = light && p[0]!=0 ? 2 : 0;
            bufferedAudioUs = 0;
            updateInferenceStats(light && p[0]!=0 ? lightReason : "disabled");
            if (original) output.put(input);
            else dsp.process(input,output,sampleRateHz,channelCount,p);
            output.flip();
            return;
        }
        if(work.capacity()<capacity)work=ByteBuffer.allocateDirect(capacity+4096).order(java.nio.ByteOrder.nativeOrder());
        work.clear();
        focus.process(input,work,sampleRateHz,channelCount,amount,original);
        bufferedAudioUs = (int) (1_000_000L * focus.pending() / (2L * channelCount * sampleRateHz));
        mode = amount > 0 && SpeechFocus.supported(sampleRateHz) && !focus.overloaded() ? 1 : 2;
        updateInferenceStats(amount == 0 ? (light ? lightReason : "disabled")
                : focus.overloaded() ? "inference-over-budget"
                : mode == 1 ? "intelligent" : "unsupported-pcm-or-library");
        work.flip();
        ByteBuffer output=replaceOutputBuffer(work.remaining());
        if (original) output.put(work);
        else dsp.process(work,output,sampleRateHz,channelCount,p);
        output.flip();
    }

    @Override protected void onQueueEndOfStream(){
        if(focus.pending()==0)return;
        work.clear();
        focus.drain(work);
        bufferedAudioUs = 0;
        work.flip();
        ByteBuffer output=replaceOutputBuffer(work.remaining());
        if (compareOriginal) output.put(work);
        else dsp.process(work,output,sampleRateHz,channelCount,settings);
        output.flip();
    }
}
