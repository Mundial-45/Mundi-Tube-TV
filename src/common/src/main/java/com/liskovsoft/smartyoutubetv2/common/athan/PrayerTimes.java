package com.liskovsoft.smartyoutubetv2.common.athan;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Prayer times ported from the Athan app (Mundial-45/athan: prayer-times.js).
 * The results must stay equal to that app; TestPrayerTimes compares them.
 * Morocco uses the calculated times here, not the official Habous tables.
 */
public final class PrayerTimes {
    public static final class Method {
        public final String key;
        public final String label;
        public final double fajr;
        public final double isha;
        public final int ishaMinutes;

        Method(String key, String label, double fajr, double isha, int ishaMinutes) {
            this.key = key;
            this.label = label;
            this.fajr = fajr;
            this.isha = isha;
            this.ishaMinutes = ishaMinutes;
        }
    }

    public static final List<Method> METHODS = Collections.unmodifiableList(Arrays.asList(
            new Method("france", "Muslims of France 12°/12°", 12.0, 12.0, 0),
            new Method("mwl", "Liga Islámica Mundial", 18.0, 17.0, 0),
            new Method("ministry", "Argelia / Turquía 18°/17°", 18.0, 17.0, 0),
            new Method("isna", "ISNA 15°/15°", 15.0, 15.0, 0),
            new Method("ummqura", "Umm al-Qura", 18.5, 0.0, 90),
            new Method("egypt", "Egipto", 19.5, 17.5, 0),
            new Method("karachi", "Karachi 18°/18°", 18.0, 18.0, 0),
            new Method("kuwait", "Kuwait", 18.0, 17.5, 0),
            new Method("tehran", "Teherán", 17.7, 14.0, 0),
            new Method("russia", "Rusia", 16.0, 15.0, 0),
            new Method("france15", "Francia 15°/15°", 15.0, 15.0, 0),
            new Method("paris", "Grande Mosquée de Paris 18°/17°", 18.0, 17.0, 0),
            new Method("fajr14", "14°/14°", 14.0, 14.0, 0),
            new Method("morocco", "Marruecos (Habous)", 19.0, 17.0, 0),
            new Method("tunisia", "Túnez 18°/18°", 18.0, 18.0, 0),
            new Method("diyanet", "Diyanet", 18.0, 17.0, 0),
            new Method("dubai", "Dubái 18,2°", 18.2, 18.2, 0),
            new Method("qatar", "Qatar", 18.0, 0.0, 90),
            new Method("gulf", "Golfo", 19.5, 0.0, 90),
            new Method("ummqura2", "Umm al-Qura Ramadán", 18.5, 0.0, 120),
            new Method("jakim", "JAKIM 20°/18°", 20.0, 18.0, 0),
            new Method("singapore", "MUIS 20°/18°", 20.0, 18.0, 0),
            new Method("indonesia", "Kemenag 20°/18°", 20.0, 18.0, 0),
            new Method("jafari", "Jafari 16°/14°", 16.0, 14.0, 0),
            new Method("a12_90", "12° + 90 min", 12.0, 0.0, 90)));

    /** Prayers kept in the notice and in the settings, in day order. */
    public static final List<String> PRAYERS = Collections.unmodifiableList(
            Arrays.asList("fajr", "dhuhr", "asr", "maghrib", "isha"));

    private static final Map<String, String> COUNTRY_METHODS = new HashMap<>();

    static {
        String[][] pairs = {
                {"FR", "france"}, {"BE", "france"}, {"MA", "morocco"}, {"DZ", "ministry"}, {"TN", "tunisia"},
                {"TR", "diyanet"}, {"SA", "ummqura"}, {"YE", "ummqura"}, {"AE", "dubai"}, {"QA", "qatar"},
                {"BH", "gulf"}, {"OM", "gulf"}, {"KW", "kuwait"}, {"EG", "egypt"}, {"SD", "egypt"}, {"SY", "egypt"},
                {"IQ", "egypt"}, {"JO", "egypt"}, {"LB", "egypt"}, {"PS", "egypt"}, {"LY", "egypt"},
                {"PK", "karachi"}, {"IN", "karachi"}, {"BD", "karachi"}, {"AF", "karachi"}, {"MY", "jakim"},
                {"BN", "jakim"}, {"SG", "singapore"}, {"ID", "indonesia"}, {"IR", "tehran"}, {"RU", "russia"},
                {"US", "isna"}, {"CA", "isna"}};
        for (String[] pair : pairs) COUNTRY_METHODS.put(pair[0], pair[1]);
    }

    private PrayerTimes() {
    }

    public static String methodKeyFor(String country) {
        String key = country == null ? null : COUNTRY_METHODS.get(country.toUpperCase(java.util.Locale.ROOT));
        return key != null ? key : "mwl";
    }

    public static Method method(String key) {
        for (Method method : METHODS) {
            if (method.key.equals(key)) return method;
        }
        return METHODS.get(1);
    }

    private static double rad(double d) { return d * Math.PI / 180; }
    private static double deg(double r) { return r * 180 / Math.PI; }
    private static double sind(double d) { return Math.sin(rad(d)); }
    private static double cosd(double d) { return Math.cos(rad(d)); }
    private static double tand(double d) { return Math.tan(rad(d)); }

    private static double fix(double a, double m) {
        double v = a - m * Math.floor(a / m);
        return v < 0 ? v + m : v;
    }

    private static double julian(int year, int month, int day) {
        int y = year;
        int m = month;
        if (m <= 2) {
            y -= 1;
            m += 12;
        }
        double a = Math.floor(y / 100.0);
        double b = 2 - a + Math.floor(a / 4);
        return Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + day + b - 1524.5;
    }

    /** Declination in degrees and equation of time in hours. */
    private static double[] sun(double jd) {
        double jc = (jd - 2451545.0) / 36525;
        double gml = fix(280.46646 + jc * (36000.76983 + jc * 0.0003032), 360.0);
        double gma = 357.52911 + jc * (35999.05029 - 0.0001537 * jc);
        double ecc = 0.016708634 - jc * (0.000042037 + 0.0000001267 * jc);
        double ctr = sind(gma) * (1.914602 - jc * (0.004817 + 0.000014 * jc))
                + sind(2 * gma) * (0.019993 - 0.000101 * jc) + sind(3 * gma) * 0.000289;
        double om = 125.04 - 1934.136 * jc;
        double app = gml + ctr - 0.00569 - 0.00478 * sind(om);
        double me = 23 + (26 + (21.448 - jc * (46.815 + jc * (0.00059 - jc * 0.001813))) / 60) / 60;
        double oc = me + 0.00256 * cosd(om);
        double decl = deg(Math.asin(sind(oc) * sind(app)));
        double vy = tand(oc / 2) * tand(oc / 2);
        double eqt = 4 * deg(vy * sind(2 * gml) - 2 * ecc * sind(gma) + 4 * ecc * vy * sind(gma) * cosd(2 * gml)
                - 0.5 * vy * vy * sind(4 * gml) - 1.25 * ecc * ecc * sind(2 * gma));
        return new double[]{decl, eqt / 60};
    }

    /** Local decimal hours of each prayer (NaN when the sun never reaches the angle). */
    public static Map<String, Double> compute(double lat, double lng, double tz, int year, int month, int day, Method method) {
        double jd = julian(year, month, day) - lng / (15 * 24);
        final double latitude = lat;
        java.util.function.DoubleFunction<double[]> pos = t -> sun(jd + t / 24);
        java.util.function.DoubleUnaryOperator midDay = t -> fix(12 - pos.apply(t)[1], 24.0);
        AngleTime angleTime = (angle, t, before) -> {
            double decl = pos.apply(t)[0];
            double arg = (-sind(angle) - sind(decl) * sind(latitude)) / (cosd(decl) * cosd(latitude));
            if (arg < -1 || arg > 1) return Double.NaN;
            return midDay.applyAsDouble(t) + (before ? -1 : 1) * deg(Math.acos(arg)) / 15;
        };
        java.util.function.DoubleUnaryOperator asrTime = t -> {
            double decl = pos.apply(t)[0];
            return angleTime.at(-deg(Math.atan(1 / (1 + tand(Math.abs(latitude - decl))))), t, false);
        };

        Map<String, Double> guess = new HashMap<>();
        guess.put("fajr", 5.0);
        guess.put("sunrise", 6.0);
        guess.put("dhuhr", 12.0);
        guess.put("asr", 13.0);
        guess.put("sunset", 18.0);
        guess.put("isha", 18.0);
        Map<String, Double> r = new HashMap<>();
        for (int pass = 0; pass < 2; pass++) {
            r = new HashMap<>();
            r.put("fajr", angleTime.at(method.fajr, guess.get("fajr"), true));
            r.put("sunrise", angleTime.at(0.833, guess.get("sunrise"), true));
            r.put("dhuhr", midDay.applyAsDouble(guess.get("dhuhr")));
            r.put("asr", asrTime.applyAsDouble(guess.get("asr")));
            r.put("sunset", angleTime.at(0.833, guess.get("sunset"), false));
            r.put("isha", method.ishaMinutes > 0 ? Double.NaN : angleTime.at(method.isha, guess.get("isha"), false));
            for (Map.Entry<String, Double> entry : r.entrySet()) {
                if (!entry.getValue().isNaN()) guess.put(entry.getKey(), entry.getValue());
            }
        }
        double shift = tz - lng / 15;
        for (String key : new ArrayList<>(r.keySet())) r.put(key, r.get(key) + shift);
        r.put("dhuhr", midDay.applyAsDouble(guess.get("dhuhr")) + shift);

        double sunrise = r.get("sunrise");
        double sunset = r.get("sunset");
        if (!Double.isNaN(sunrise) && !Double.isNaN(sunset)) {
            double night = fix(sunrise - sunset, 24.0);
            double pf = method.fajr / 60 * night;
            double fajr = r.get("fajr");
            if (Double.isNaN(fajr) || fix(sunrise - fajr, 24.0) > pf) r.put("fajr", sunrise - pf);
            if (method.ishaMinutes == 0) {
                double pi = method.isha / 60 * night;
                double isha = r.get("isha");
                if (Double.isNaN(isha) || fix(isha - sunset, 24.0) > pi) r.put("isha", sunset + pi);
            }
        }
        if (method.ishaMinutes > 0 && !Double.isNaN(sunset)) {
            r.put("isha", sunset + (1 + method.ishaMinutes) / 60.0);
        }
        r.put("maghrib", sunset + 1 / 60.0);
        return r;
    }

    private interface AngleTime {
        double at(double angle, double t, boolean before);
    }
}
