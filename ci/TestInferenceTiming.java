package com.google.android.exoplayer2.audio;

public final class TestInferenceTiming {
    public static void main(String[] args) {
        SpeechFocus.InferenceTiming timing = new SpeechFocus.InferenceTiming();
        for (int i = 0; i < 32; i++) {
            assert !timing.record(i % 8 == 0 ? 20_000_000 : 2_000_000, 48000);
        }
        timing.reset();
        for (int i = 0; i < 5; i++) assert !timing.record(7_000_000, 48000);
        assert timing.record(7_000_000, 48000);
        timing.reset();
        for (int i = 0; i < 32; i++) assert !timing.record(7_000_000, 44100);
        timing.reset();
        for (int i = 0; i < 15; i++) {
            assert !timing.record(i % 3 == 2 ? 2_000_000 : 7_000_000, 48000);
        }
        assert timing.record(7_000_000, 48000);
        System.out.println("PASS: sample-rate budgets, isolated spikes and sustained overload");
    }
}
