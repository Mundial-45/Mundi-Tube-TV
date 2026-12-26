import com.liskovsoft.smartyoutubetv2.common.misc.ChannelBlacklist;
import com.liskovsoft.smartyoutubetv2.common.misc.CrashLog;
import com.liskovsoft.smartyoutubetv2.common.misc.LiteMemoryPolicy;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

class TestStability {
    public static void main(String[] args) throws Exception {
        blacklist();
        crashLog();
        litePolicy();
        System.out.println("PASS: blacklist matching, crash log helpers, lite memory policy");
    }

    static void blacklist() {
        assert ChannelBlacklist.idsMatch("UC123", "UC123");
        assert !ChannelBlacklist.idsMatch("UC123", "UC999");
        assert !ChannelBlacklist.idsMatch(null, "UC123");

        assert ChannelBlacklist.namesMatch("Canal Uno", "canal uno");
        assert ChannelBlacklist.namesMatch("Canal\u00A0Uno", "Canal Uno");
        assert ChannelBlacklist.namesMatch("Canal Uno\u00A0• 1,2 M de visualizaciones", "Canal Uno");
        assert ChannelBlacklist.namesMatch("Canal Uno • ayer", "canal uno");
        assert !ChannelBlacklist.namesMatch("Canal Uno", "Canal Dos");

        assert ChannelBlacklist.matches("UC123", "Otro", "UC123", "Nombre distinto");
        assert ChannelBlacklist.matches(null, "Canal Uno", null, "Canal\u00A0Uno • hoy");

        assert ChannelBlacklist.matchesVideo("UC55", "Bloqueado", "UC55", null, null, "Titulo", false);
        assert ChannelBlacklist.matchesVideo(null, "Canal TV", null, null, null, "Canal TV", true);
        assert ChannelBlacklist.matchesVideo(null, "Canal TV", null, null, null, "canal tv", true);
        assert !ChannelBlacklist.matchesVideo(null, "Canal TV", null, "Otro autor", null, "Canal TV", false);
        assert ChannelBlacklist.matchesVideo(null, "Canal TV", "UCxx", "Canal\u00A0TV • 3 días", null, "Video", false);
        System.out.println("PASS: blacklist ID, normalized names, search channel cards, case-insensitivity");
    }

    static void crashLog() throws Exception {
        String formatted = CrashLog.format(1700000000000L, "main", new IllegalStateException("boom"));
        assert formatted.contains("time=1700000000000");
        assert formatted.contains("thread=main");
        assert formatted.contains("IllegalStateException");
        assert formatted.contains("boom");
        assert CrashLog.format(1L, null, null).contains("error=null");

        StringBuilder huge = new StringBuilder();
        for (int i = 0; i < 40_000; i++) huge.append('x');
        assert CrashLog.bound(huge.toString()).length() == CrashLog.MAX_CHARS;

        String summary = CrashLog.summarize("a\nb\nc\nd\ne\nf\ng");
        assert summary.equals("a\nb\nc\nd\ne");
        assert CrashLog.summarize("").isEmpty();
        assert CrashLog.summarize(null).isEmpty();

        File dir = Files.createTempDirectory("crashlog").toFile();
        CrashLog.write(dir, 42L, Thread.currentThread(), new RuntimeException("disk"));
        File stored = new File(dir, CrashLog.FILE_NAME);
        assert stored.isFile();
        String body = new String(Files.readAllBytes(stored.toPath()), StandardCharsets.UTF_8);
        assert body.contains("RuntimeException");
        assert body.contains("disk");
        String read = CrashLog.readSummary(dir);
        assert read.contains("time=42");
        CrashLog.write(null, 1L, null, new RuntimeException("ignored"));
        assert CrashLog.readSummary(null).isEmpty();
        System.out.println("PASS: crash log format, bounds, write and summary");
    }

    static void litePolicy() {
        assert LiteMemoryPolicy.useLite(true, 4096, 192);
        assert LiteMemoryPolicy.useLite(false, 2048, 192);
        assert LiteMemoryPolicy.useLite(false, 1512, 192);
        assert LiteMemoryPolicy.useLite(false, 4096, 96);
        assert !LiteMemoryPolicy.useLite(false, 3072, 192);
        System.out.println("PASS: lite mode ignores CPU count and uses RAM/heap");
    }
}
