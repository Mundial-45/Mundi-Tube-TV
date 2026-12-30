package com.liskovsoft.smartyoutubetv2.common.misc;

public final class IntroTiming {
    private IntroTiming() {}

    /** Returns -1 for resumed, live or too short videos. */
    public static long automaticTarget(int seconds, long position, long duration, boolean live) {
        long target = 1000L * seconds;
        if (seconds <= 0 || live || position < 0 || position > 1500 || duration - target < 10000) {
            return -1;
        }
        return target;
    }
}
