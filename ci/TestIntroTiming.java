import com.liskovsoft.smartyoutubetv2.common.misc.IntroTiming;

public final class TestIntroTiming {
    public static void main(String[] args) {
        assert IntroTiming.automaticTarget(30, 0, 60000, false) == 30000;
        assert IntroTiming.automaticTarget(30, 1501, 60000, false) == -1;
        assert IntroTiming.automaticTarget(30, 0, 39000, false) == -1;
        assert IntroTiming.automaticTarget(30, 0, 60000, true) == -1;
        assert IntroTiming.automaticTarget(0, 0, 60000, false) == -1;
        assert IntroTiming.automaticOutroTarget(20, 110000, 120000, false) == 120000;
        assert IntroTiming.automaticOutroTarget(20, 10000, 120000, false) == -1;
        assert IntroTiming.automaticOutroTarget(0, 110000, 120000, false) == -1;
        assert IntroTiming.automaticOutroTarget(20, 110000, 120000, true) == -1;
        assert IntroTiming.automaticOutroTarget(60, 0, 100000, false) == -1;
        System.out.println("PASS: automatic intro respects start, resume, duration and live");
        System.out.println("PASS: automatic end skip only in the last seconds of longer videos");
    }
}
