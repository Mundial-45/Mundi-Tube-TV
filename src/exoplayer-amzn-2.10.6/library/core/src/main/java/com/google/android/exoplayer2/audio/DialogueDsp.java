package com.google.android.exoplayer2.audio;

import java.nio.ByteBuffer;

/** PCM16, linked stereo dynamics. One instance per sink. */
public final class DialogueDsp {
    private final float[] low = new float[2], body = new float[2], speech = new float[2];
    private float envelope, gain = 1;
    private int[] previous;
    private static final int[] hz={31,63,125,250,500,1000,2000,4000,8000,16000};
    private final double[] coeff=new double[50], state=new double[40];
    private final int[] bands=new int[10];
    private int count, sampleRate;

    private static final double GATE_POWER = 1e-5; // −50 dBFS
    private static final double PCM_POWER = 32768.0 * 32768.0;
    private double[] rmsWindow;
    private final double[] weighting = new double[10];
    private final double[] weightingState = new double[8];
    private boolean loudnessMeter;
    private int rmsPosition, rmsFrames;
    private double rmsSum;
    private float levelingDb, attack, release;

    public void configureLeveler(int rate) {
        int frames = Math.multiplyExact(rate, 3);
        if (rmsWindow == null || rmsWindow.length != frames) {
            rmsWindow = new double[frames];
        }
        attack = (float) -Math.expm1(-1.0 / (rate * 2.5));
        release = (float) -Math.expm1(-1.0 / (rate * 4.0));
        configureWeighting(rate);
        resetLeveler();
    }

    // ITU-R BS.1770 K weighting: high shelf followed by an RLB high pass.
    private void configureWeighting(int rate) {
        double k = Math.tan(Math.PI * 1681.974450955533 / rate);
        double q = 0.7071752369554196;
        double high = Math.pow(10, 3.999843853973347 / 20);
        double middle = Math.pow(high, .4996667741545416);
        double norm = 1 + k / q + k * k;
        weighting[0] = (high + middle * k / q + k * k) / norm;
        weighting[1] = 2 * (k * k - high) / norm;
        weighting[2] = (high - middle * k / q + k * k) / norm;
        weighting[3] = 2 * (k * k - 1) / norm;
        weighting[4] = (1 - k / q + k * k) / norm;
        k = Math.tan(Math.PI * 38.13547087602444 / rate);
        q = .5003270373238773;
        norm = 1 + k / q + k * k;
        weighting[5] = 1;
        weighting[6] = -2;
        weighting[7] = 1;
        weighting[8] = 2 * (k * k - 1) / norm;
        weighting[9] = (1 - k / q + k * k) / norm;
    }

    private double weightedSample(double input, int channel) {
        int stateIndex = channel * 4;
        for (int section = 0; section < 10; section += 5, stateIndex += 2) {
            double output = input * weighting[section] + weightingState[stateIndex];
            weightingState[stateIndex] = input * weighting[section + 1]
                    - output * weighting[section + 3] + weightingState[stateIndex + 1];
            weightingState[stateIndex + 1] = input * weighting[section + 2]
                    - output * weighting[section + 4];
            input = output;
        }
        return input;
    }

    private void resetLeveler() {
        java.util.Arrays.fill(weightingState, 0);
        rmsPosition = rmsFrames = 0;
        rmsSum = 0;
        levelingDb = 0;
    }

    private float adaptiveGain(float left, float right, int channels, float amount, double targetPower) {
        double power;
        if (loudnessMeter) {
            double weightedLeft = weightedSample(left, 0);
            double weightedRight = channels == 2 ? weightedSample(right, 1) : 0;
            power = (weightedLeft * weightedLeft + weightedRight * weightedRight) / PCM_POWER;
        } else {
            power = (left * left + right * right) / (2 * PCM_POWER);
        }
        if (rmsFrames == rmsWindow.length) {
            rmsSum -= rmsWindow[rmsPosition];
        } else {
            rmsFrames++;
        }
        rmsWindow[rmsPosition] = power;
        rmsSum += power;
        if (++rmsPosition == rmsWindow.length) rmsPosition = 0;
        if (rmsFrames < rmsWindow.length) return 1f;

        double meanPower = rmsSum / rmsFrames;
        if (meanPower < GATE_POWER) {
            levelingDb = Math.min(0, levelingDb) * (1 - release);
        } else {
            double correction = 10 * Math.log10(targetPower / meanPower);
            float requested = amount * (float) Math.max(-3, Math.min(3, correction));
            levelingDb += (requested - levelingDb) * (requested < levelingDb ? attack : release);
        }
        return db(levelingDb);
    }

    // Peaking EQ, transposed direct form II. Skip flat bands and frequencies above Nyquist.
    private void configure(int rate,int[] settings) {
        count=0;
        if(rate!=sampleRate)java.util.Arrays.fill(state,0);
        sampleRate=rate;
        for(int i=0;i<10;i++){
            int gain=settings.length>11+i?settings[11+i]:0;
            if(gain==0 || hz[i]*2>=rate){
                java.util.Arrays.fill(state,i*4,i*4+4,0);
                continue;
            }
            bands[count++]=i;
            double a=Math.pow(10,gain/40.0), w=2*Math.PI*hz[i]/rate;
            double alpha=Math.sin(w)/(2*1.41), norm=1/(1+alpha/a);
            int k=i*5;
            coeff[k]=(1+alpha*a)*norm;
            coeff[k+1]=-2*Math.cos(w)*norm;
            coeff[k+2]=(1-alpha*a)*norm;
            coeff[k+3]=coeff[k+1];
            coeff[k+4]=(1-alpha/a)*norm;
        }
    }

    private float equalize(float sample,int channel){
        double x=sample;
        for(int n=0;n<count;n++){
            int i=bands[n], k=i*5, j=i*4+channel*2;
            double y=coeff[k]*x+state[j];
            state[j]=coeff[k+1]*x-coeff[k+3]*y+state[j+1];
            state[j+1]=coeff[k+2]*x-coeff[k+4]*y;
            x=y;
        }
        return (float)x;
    }

    public void reset() {
        for (int i = 0; i < 2; i++) low[i] = body[i] = speech[i] = 0;
        envelope = 0;
        resetLeveler();
        gain = 1;
        previous = null;
        java.util.Arrays.fill(state,0);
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
        if(previous!=p || sampleRate!=rate) configure(rate,p);
        previous = p;
        float a = pole(220,rate), b = pole(950,rate), c = pole(4000,rate);
        boolean night = p.length > 26 && p[26] != 0;
        boolean bassBoost = p.length > 27 && p[27] != 0;
        int compression = night ? Math.max(75, p[5]) : p[5];
        float bass = db(p[2] - .05f*p[1] + (bassBoost ? 3f : 0f)), mid = db(p[3]);
        float presence = db(p[3] + .07f*p[1]), treble = db(p[4]);
        float level = db(p[7]), threshold = 26000 - 210*compression;
        float left = 1 - Math.max(0,p[8])/100f, right = 1 + Math.min(0,p[8])/100f;
        // Positive reduction attenuates only the stereo difference, never the centre.
        float narrow = p.length>10 ? Math.min(100,Math.max(0,p[10]))*.005f : 0;
        float amount = Math.max(0, Math.min(100, p[6])) / 100f;
        boolean leveling = amount > 0 && rmsWindow != null && rmsWindow.length == 3L * rate;
        boolean useLoudness = leveling && rate >= 8000 && p.length > 25 && p[25] != 0;
        if (loudnessMeter != useLoudness || (!leveling && rmsFrames != 0)) {
            resetLeveler();
            loudnessMeter = useLoudness;
        }
        int targetOffset = p.length > 22 ? Math.max(-20, Math.min(10, p[22])) : 0;
        double targetPower = leveling ? Math.pow(10, (-20 + targetOffset + (loudnessMeter ? .691 : 0)) / 10.0) : 0;
        while (in.remaining() >= channels * 2) {
            float inputLeft = in.getShort();
            float inputRight = channels == 1 ? inputLeft : in.getShort();
            // The RMS meter reads the signal before EQ and manual gain.
            float correction = leveling ? adaptiveGain(inputLeft, inputRight, channels, amount, targetPower) : 1f;
            float l = filter(inputLeft,0,a,b,c,bass,mid,presence,treble);
            float r = channels == 1 ? l : filter(inputRight,1,a,b,c,bass,mid,presence,treble);
            if(count>0){
                l=equalize(l,0);
                r=channels==2?equalize(r,1):l;
            }
            if (channels == 2 && narrow > 0) {
                float cross = (l-r)*narrow;
                l -= cross;
                r += cross;
            }
            if (p[9] != 0) l = r = (l+r)*.5f;
            float peak = Math.max(Math.abs(l),Math.abs(r));
            envelope += (peak-envelope) * (peak > envelope ? 500f : 5f) / rate;
            float target = level;
            if (envelope > threshold) target *= 1 - compression*.009f*(1-threshold/envelope);
            gain += (target-gain) * (target < gain ? 500f : 8f) / rate;
            float safe = Math.min(gain * correction, 32000f/Math.max(1,peak));
            out.putShort((short)Math.round(l*safe*(channels == 1 ? 1 : left)));
            if (channels == 2) out.putShort((short)Math.round(r*safe*right));
        }
        out.put(in);
    }
}
