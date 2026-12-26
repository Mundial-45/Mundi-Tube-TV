package com.liskovsoft.smartyoutubetv2.common.misc;

/**
 * Low-memory policy for TV devices. Dual-core CPUs alone do not enable lite mode:
 * many Android TV boxes report two cores while still having enough RAM.
 */
public final class LiteMemoryPolicy {
    private LiteMemoryPolicy() {
    }

    public static boolean useLite(boolean lowRamDevice, long totalRamMiB, int memoryClassMiB) {
        return lowRamDevice || totalRamMiB <= 2048 || memoryClassMiB <= 96;
    }
}
