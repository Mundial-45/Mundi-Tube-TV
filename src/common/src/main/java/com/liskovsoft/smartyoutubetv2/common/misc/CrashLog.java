package com.liskovsoft.smartyoutubetv2.common.misc;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Bounded local crash log. Every method swallows failures so the uncaught
 * exception handler cannot crash while recording a crash.
 */
public final class CrashLog {
    public static final String FILE_NAME = "last_crash.txt";
    public static final int MAX_CHARS = 24_000;

    private CrashLog() {
    }

    public static String format(long timeMs, String threadName, Throwable error) {
        StringBuilder sb = new StringBuilder();
        sb.append("time=").append(timeMs).append('\n');
        sb.append("thread=").append(threadName == null ? "?" : threadName).append('\n');

        if (error == null) {
            sb.append("error=null\n");
            return bound(sb.toString());
        }

        appendThrowable(sb, error, false);
        Throwable cause = error.getCause();
        int depth = 0;
        while (cause != null && cause != error && depth < 4 && sb.length() < MAX_CHARS) {
            appendThrowable(sb, cause, true);
            cause = cause.getCause();
            depth++;
        }
        return bound(sb.toString());
    }

    public static String summarize(String content) {
        if (content == null) {
            return "";
        }
        String trimmed = content.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        String[] lines = trimmed.split("\n");
        StringBuilder sb = new StringBuilder();
        int limit = Math.min(lines.length, 5);
        for (int i = 0; i < limit; i++) {
            if (i > 0) {
                sb.append('\n');
            }
            sb.append(lines[i]);
        }
        return bound(sb.toString());
    }

    public static void write(File cacheDir, long timeMs, Thread thread, Throwable error) {
        if (cacheDir == null) {
            return;
        }

        File tmp = null;
        try {
            if (!cacheDir.exists() && !cacheDir.mkdirs()) {
                return;
            }
            tmp = new File(cacheDir, FILE_NAME + ".tmp");
            File dest = new File(cacheDir, FILE_NAME);
            byte[] body = format(timeMs, thread != null ? thread.getName() : null, error)
                    .getBytes(StandardCharsets.UTF_8);
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(body);
                out.getFD().sync();
            }
            if (dest.exists() && !dest.delete()) {
                return;
            }
            if (!tmp.renameTo(dest)) {
                try (FileOutputStream out = new FileOutputStream(dest)) {
                    out.write(body);
                }
            }
        } catch (Throwable ignored) {
            // Crash logging must never throw.
        } finally {
            try {
                if (tmp != null && tmp.exists()) {
                    tmp.delete();
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public static String readSummary(File cacheDir) {
        try {
            if (cacheDir == null) {
                return "";
            }
            File file = new File(cacheDir, FILE_NAME);
            if (!file.isFile() || file.length() <= 0) {
                return "";
            }
            int size = (int) Math.min(file.length(), MAX_CHARS);
            byte[] buf = new byte[size];
            try (FileInputStream in = new FileInputStream(file)) {
                int n = in.read(buf);
                if (n <= 0) {
                    return "";
                }
                return summarize(new String(buf, 0, n, StandardCharsets.UTF_8));
            }
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static String bound(String text) {
        if (text == null) {
            return "";
        }
        if (text.length() <= MAX_CHARS) {
            return text;
        }
        return text.substring(0, MAX_CHARS);
    }

    private static void appendThrowable(StringBuilder sb, Throwable error, boolean causedBy) {
        if (causedBy) {
            sb.append("Caused by: ");
        }
        sb.append(error.getClass().getName());
        if (error.getMessage() != null) {
            sb.append(": ").append(error.getMessage());
        }
        sb.append('\n');
        StackTraceElement[] trace = error.getStackTrace();
        if (trace == null) {
            return;
        }
        for (StackTraceElement element : trace) {
            if (sb.length() >= MAX_CHARS) {
                break;
            }
            sb.append("  at ").append(element).append('\n');
        }
    }
}
