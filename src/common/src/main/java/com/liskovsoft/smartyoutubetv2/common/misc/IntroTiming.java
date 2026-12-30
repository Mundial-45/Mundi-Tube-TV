package com.liskovsoft.smartyoutubetv2.common.misc;

public final class IntroTiming {
    private IntroTiming() {}

    /** Returns the duration when the last seconds should be skipped, otherwise -1. */
    public static long automaticOutroTarget(int seconds, long position, long duration, boolean live) {
        if (seconds <= 0 || live || position < 0 || duration <= 0) return -1;
        long lead = 1000L * seconds;
        if (duration < 2 * lead + 10000 || duration - position > lead) return -1;
        return duration;
    }

    /** Returns -1 for resumed, live or too short videos. */
    public static long automaticTarget(int seconds, long position, long duration, boolean live) {
        long target = 1000L * seconds;
        if (seconds <= 0 || live || position < 0 || position > 1500 || duration - target < 10000) {
            return -1;
        }
        return target;
    }
}
