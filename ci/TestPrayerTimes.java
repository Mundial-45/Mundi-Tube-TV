import com.liskovsoft.smartyoutubetv2.common.athan.PrayerTimes;
import java.util.Map;

public class TestPrayerTimes {
    static void check(double lat, double lng, double tz, int y, int m, int d, String method, double... expected) {
        Map<String, Double> r = PrayerTimes.compute(lat, lng, tz, y, m, d, PrayerTimes.method(method));
        for (int i = 0; i < PrayerTimes.PRAYERS.size(); i++) {
            String key = PrayerTimes.PRAYERS.get(i);
            double got = r.get(key);
            if (Math.abs(got - expected[i]) > 0.001) {
                throw new AssertionError(method + " " + key + " expected " + expected[i] + " got " + got);
            }
        }
    }

    public static void main(String[] args) {
        // Same expected values as the Athan app's own JavaScript (AthanTimesTest.kt).
        check(40.4168, -3.7038, 1.0, 2027, 1, 1, "mwl", 6.999518, 13.304532, 15.680706, 17.996164, 19.520959);
        check(48.8566, 2.3522, 2.0, 2027, 6, 21, "france", 4.218028, 13.872733, 18.161585, 21.980634, 23.527483);
        check(34.0132, -6.8326, 0.0, 2027, 3, 15, "morocco", 5.171373, 12.604534, 16.006711, 18.596732, 19.885812);
        check(21.4225, 39.8262, 3.0, 2027, 9, 1, "ummqura", 4.766283, 12.347125, 15.760291, 18.638842, 20.138842);
        check(59.91, 10.75, 2.0, 2027, 6, 21, "mwl", 2.345983, 13.312795, 18.006847, 22.746731, 24.193651);
        if (!PrayerTimes.methodKeyFor("ma").equals("morocco")) throw new AssertionError("MA");
        if (!PrayerTimes.methodKeyFor("XX").equals("mwl")) throw new AssertionError("default");
        System.out.println("TestPrayerTimes OK");
    }
}
