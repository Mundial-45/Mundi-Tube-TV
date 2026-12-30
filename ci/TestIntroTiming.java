import com.liskovsoft.smartyoutubetv2.common.misc.IntroTiming;

public final class TestIntroTiming {
    public static void main(String[] args) {
        assert IntroTiming.automaticTarget(30, 0, 60000, false) == 30000;
        assert IntroTiming.automaticTarget(30, 1501, 60000, false) == -1;
        assert IntroTiming.automaticTarget(30, 0, 39000, false) == -1;
        assert IntroTiming.automaticTarget(30, 0, 60000, true) == -1;
        assert IntroTiming.automaticTarget(0, 0, 60000, false) == -1;
        System.out.println("PASS: automatic intro respects start, resume, duration and live");
    }
}
