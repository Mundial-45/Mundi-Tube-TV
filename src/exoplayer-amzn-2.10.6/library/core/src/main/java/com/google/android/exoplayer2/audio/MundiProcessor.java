package com.google.android.exoplayer2.audio;

import com.google.android.exoplayer2.C;
import java.nio.ByteBuffer;

public final class MundiProcessor extends BaseAudioProcessor {
    private final DialogueDsp dsp = new DialogueDsp();
    public static volatile int[] settings = new int[10];
    public static volatile long lastPcm;

    @Override public boolean configure(int hz, int channels, int format) {
        return setInputFormat(hz, channels, format);
    }

    @Override public boolean isActive() {
        return super.isActive() && encoding == C.ENCODING_PCM_16BIT &&
                (channelCount == 1 || channelCount == 2);
    }

    @Override protected void onFlush() {
        dsp.reset();
    }

    @Override public void queueInput(ByteBuffer input) {
        lastPcm = android.os.SystemClock.elapsedRealtime();
        ByteBuffer output = replaceOutputBuffer(input.remaining());
        dsp.process(input, output, sampleRateHz, channelCount, settings);
        output.flip();
    }
}
