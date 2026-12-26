package com.google.android.exoplayer2.audio;

import java.nio.ByteBuffer;

/** PCM16, linked stereo dynamics. One instance per sink. */
public final class DialogueDsp {
    private final float[] low = new float[2], body = new float[2], speech = new float[2];
    private float envelope, average, gain = 1;
    private int[] previous;

    public void reset() {
        for (int i = 0; i < 2; i++) low[i] = body[i] = speech[i] = 0;
        envelope = average = 0;
        gain = 1;
        previous = null;
    }

    private static float pole(int hz, int rate) {
        return (float)(1 - Math.exp(-2 * Math.PI * hz / rate));
    }

    private float filter(float x, int ch, float a, float b, float c,
                         float bass, float mid, float presence, float treble) {
        low[ch] += a * (x - low[ch]);
        body[ch] += b * (x - body[ch]);
        speech[ch] += c * (x - speech[ch]);
        return low[ch]*bass + (body[ch]-low[ch])*mid +
                (speech[ch]-body[ch])*presence + (x-speech[ch])*treble;
    }

    private static float db(float value) {
        return (float)Math.pow(10, value / 20);
    }

    // Enabled, dialogue %, bass/mids/highs dB, compression %, auto, gain dB, pan, mono
    public void process(ByteBuffer in, ByteBuffer out, int rate, int channels, int[] p) {
        if (p[0] == 0) {
            if (previous != null) reset();
            out.put(in);
            return;
        }
        previous = p;
        float a = pole(220,rate), b = pole(950,rate), c = pole(4000,rate);
        float bass = db(p[2] - .05f*p[1]), mid = db(p[3]);
        float presence = db(p[3] + .07f*p[1]), treble = db(p[4]);
        float level = db(p[7]), threshold = 26000 - 210*p[5];
        float left = 1 - Math.max(0,p[8])/100f, right = 1 + Math.min(0,p[8])/100f;
        // Positive reduction attenuates only the stereo difference, never the centre.
        float narrow = p.length>10 ? Math.min(100,Math.max(0,p[10]))*.005f : 0;
        while (in.remaining() >= channels * 2) {
            float l = filter(in.getShort(),0,a,b,c,bass,mid,presence,treble);
            float r = channels == 1 ? l : filter(in.getShort(),1,a,b,c,bass,mid,presence,treble);
            if (channels == 2 && narrow > 0) {
                float cross = (l-r)*narrow;
                l -= cross;
                r += cross;
            }
            if (p[9] != 0) l = r = (l+r)*.5f;
            float peak = Math.max(Math.abs(l),Math.abs(r));
            envelope += (peak-envelope) * (peak > envelope ? 500f : 5f) / rate;
            average += (peak-average) * 2f/rate;
            float target = level;
            if (p[6] != 0 && average > 250) target *= Math.max(.4f,Math.min(3,4500/average));
            if (envelope > threshold) target *= 1 - p[5]*.009f*(1-threshold/envelope);
            gain += (target-gain) * (target < gain ? 500f : 8f) / rate;
            float safe = Math.min(gain, 32000f/Math.max(1,peak));
            out.putShort((short)Math.round(l*safe*(channels == 1 ? 1 : left)));
            if (channels == 2) out.putShort((short)Math.round(r*safe*right));
        }
        out.put(in);
    }
}
