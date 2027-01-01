package com.liskovsoft.smartyoutubetv2.common.athan;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.liskovsoft.smartyoutubetv2.common.R;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

/** Prayer time notice and countdown, taken from the Athan app. Only the notice screen is on a separate activity. */
public final class AthanSchedule {
    public static final long UNANSWERED_MS = 60_000L;
    public static final long COUNTDOWN_MS = 5 * 60_000L;
    // How long after the hour the notice still appears if the app is opened late.
    private static final long LATE_MS = 3 * 60_000L;
    private static final String NOTICE = "com.liskovsoft.smartyoutubetv2.tv.ui.athan.AthanNoticeActivity";

    /** True while the notice is on screen. */
    public static volatile boolean showing;

    private static final Handler handler = new Handler(Looper.getMainLooper());
    private static Activity front;
    private static TextView countdown;

    public static final class Place {
        public final String name;
        public final double lat;
        public final double lng;
        public final String zone;
        public final String country;

        Place(String name, double lat, double lng, String zone, String country) {
            this.name = name;
            this.lat = lat;
            this.lng = lng;
            this.zone = zone;
            this.country = country;
        }
    }

    private AthanSchedule() {
    }

    public static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences("athan", Context.MODE_PRIVATE);
    }

    public static Place place(Context context) {
        SharedPreferences p = prefs(context);
        String zone = p.getString("zone", null);
        if (zone == null) return null;
        return new Place(p.getString("name", ""), Double.parseDouble(p.getString("lat", "0")),
                Double.parseDouble(p.getString("lng", "0")), zone, p.getString("country", ""));
    }

    public static String methodKey(Context context) {
        String saved = prefs(context).getString("method", null);
        if (saved != null) return saved;
        Place place = place(context);
        return PrayerTimes.methodKeyFor(place != null ? place.country : "");
    }

    public static String prayerName(Context context, String key) {
        switch (key) {
            case "fajr": return context.getString(R.string.mundi_athan_fajr);
            case "dhuhr": return context.getString(R.string.mundi_athan_dhuhr);
            case "asr": return context.getString(R.string.mundi_athan_asr);
            case "maghrib": return context.getString(R.string.mundi_athan_maghrib);
            default: return context.getString(R.string.mundi_athan_isha);
        }
    }

    private static double offset(String zone, long noon) {
        // Morocco went back to GMT on 20/09/2026 and some devices still add an hour.
        if ((zone.equals("Africa/Casablanca") || zone.equals("Africa/El_Aaiun")) && noon >= 1789869600000L) return 0.0;
        return TimeZone.getTimeZone(zone).getOffset(noon) / 3600000.0;
    }

    /** Epoch time of each prayer of one day in the chosen place, with the person's minute corrections. */
    public static Map<String, Long> day(Context context, Place place, int year, int month, int day) {
        Calendar utcDay = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcDay.clear();
        utcDay.set(year, month - 1, day);
        long utc = utcDay.getTimeInMillis();
        double tz = offset(place.zone, utc + 12 * 3600000L);
        Map<String, Double> hours = PrayerTimes.compute(place.lat, place.lng, tz, year, month, day,
                PrayerTimes.method(methodKey(context)));
        SharedPreferences p = prefs(context);
        Map<String, Long> out = new LinkedHashMap<>();
        for (String key : PrayerTimes.PRAYERS) {
            Double h = hours.get(key);
            if (h == null || h.isNaN()) continue;
            long minutes = Math.round(h * 60) + p.getInt("adj." + key, 0) - Math.round(tz * 60);
            out.put(key, utc + minutes * 60000L);
        }
        return out;
    }

    private static Calendar local(Place place, long now, int shift) {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        c.setTimeInMillis(now + (long) (offset(place.zone, now) * 3600000));
        c.add(Calendar.DAY_OF_MONTH, shift);
        return c;
    }

    public static Map<String, Long> today(Context context, Place place, long now) {
        Calendar c = local(place, now, 0);
        return day(context, place, c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }

    public static String clock(Place place, long stamp) {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        c.setTimeInMillis(stamp + (long) (offset(place.zone, stamp) * 3600000));
        return String.format(Locale.ROOT, "%02d:%02d", c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE));
    }

    /** The next prayer and its time, while it is five minutes away or less. */
    private static Map.Entry<String, Long> next(Context context, long now) {
        if (!prefs(context).getBoolean("on", false)) return null;
        Place place = place(context);
        if (place == null) return null;
        Map.Entry<String, Long> best = null;
        for (int shift = -1; shift <= 1; shift++) {
            Calendar c = local(place, now, shift);
            Map<String, Long> times = day(context, place, c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
            for (Map.Entry<String, Long> entry : times.entrySet()) {
                long stamp = entry.getValue();
                if (stamp > now && stamp - now <= COUNTDOWN_MS && (best == null || stamp < best.getValue())) {
                    best = entry;
                }
            }
        }
        return best;
    }

    private static final Runnable tick = new Runnable() {
        @Override
        public void run() {
            Activity activity = front;
            if (activity == null) return;
            try {
                check(activity);
            } catch (RuntimeException ignored) {
                // A broken day table must not stop the countdown.
            }
            boolean counting = paintCountdown(activity);
            handler.postDelayed(this, counting ? 1000 : 5000);
        }
    };

    private static void hideCountdown() {
        if (countdown != null && countdown.getParent() instanceof ViewGroup) {
            ((ViewGroup) countdown.getParent()).removeView(countdown);
        }
        countdown = null;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /** Top left corner of whatever is on screen. */
    private static boolean paintCountdown(Activity activity) {
        long now = System.currentTimeMillis();
        Map.Entry<String, Long> coming = showing ? null : next(activity, now);
        if (coming == null) {
            hideCountdown();
            return false;
        }
        ViewGroup root = activity.getWindow().getDecorView().findViewById(android.R.id.content);
        if (root == null) return false;
        if (countdown == null || countdown.getParent() != root) {
            hideCountdown();
            countdown = new TextView(activity);
            countdown.setTextColor(Color.WHITE);
            countdown.setTextSize(16f);
            countdown.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            countdown.setPadding(dp(activity, 10), dp(activity, 5), dp(activity, 10), dp(activity, 5));
            GradientDrawable background = new GradientDrawable();
            background.setColor(0xcc2a1a4d);
            background.setCornerRadius(dp(activity, 8));
            countdown.setBackground(background);
            countdown.setFocusable(false);
            root.addView(countdown, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.LEFT));
        }
        long left = (coming.getValue() - now + 999) / 1000;
        countdown.setText("🕌 " + prayerName(activity, coming.getKey()) + "  "
                + String.format(Locale.ROOT, "%d:%02d", left / 60, left % 60));
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) countdown.getLayoutParams();
        params.setMargins(dp(activity, 12), dp(activity, 12), 0, 0);
        countdown.setLayoutParams(params);
        countdown.bringToFront();
        return true;
    }

    private static void check(Activity activity) {
        if (showing) return;
        SharedPreferences prefs = prefs(activity);
        if (!prefs.getBoolean("on", false)) return;
        Place place = place(activity);
        if (place == null) return;
        long now = System.currentTimeMillis();
        // Isha can fall after midnight, so the previous day is looked at too.
        for (int shift = -1; shift <= 0; shift++) {
            Calendar c = local(place, now, shift);
            Map<String, Long> times = day(activity, place, c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
            for (Map.Entry<String, Long> entry : times.entrySet()) {
                long stamp = entry.getValue();
                long late = now - stamp;
                if (late < 0 || late > LATE_MS || prefs.getLong("shown." + entry.getKey(), 0L) == stamp) continue;
                prefs.edit().putLong("shown." + entry.getKey(), stamp).apply();
                show(activity, entry.getKey(), stamp);
                return;
            }
        }
    }

    public static void show(Context context, String key, long stamp) {
        showing = true;
        try {
            Intent intent = new Intent().setClassName(context.getPackageName(), NOTICE)
                    .putExtra("prayer", key).putExtra("time", stamp)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_USER_ACTION);
            context.startActivity(intent);
        } catch (RuntimeException failure) {
            showing = false;
        }
    }

    /** Starts the countdown on the activity in front, and pauses it while the notice is open. */
    public static void watch(Application app) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                if (activity.getClass().getName().equals(NOTICE)) return;
                front = activity;
                handler.removeCallbacks(tick);
                handler.postDelayed(tick, 1500);
            }

            @Override
            public void onActivityPaused(Activity activity) {
                if (front == activity) {
                    front = null;
                    handler.removeCallbacks(tick);
                    hideCountdown();
                }
            }

            @Override public void onActivityCreated(Activity activity, Bundle state) { }
            @Override public void onActivityStarted(Activity activity) { }
            @Override public void onActivityStopped(Activity activity) { }
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
            @Override public void onActivityDestroyed(Activity activity) { }
        });
    }

    static Activity host(Context context) {
        Context c = context;
        while (c != null) {
            if (c instanceof Activity) return (Activity) c;
            c = c instanceof ContextWrapper ? ((ContextWrapper) c).getBaseContext() : null;
        }
        return null;
    }

    static List<String> labelsOf(Context context, Place place, long now) {
        List<String> rows = new ArrayList<>();
        Map<String, Long> times = today(context, place, now);
        StringBuilder text = new StringBuilder();
        for (Map.Entry<String, Long> entry : times.entrySet()) {
            if (text.length() > 0) text.append("   ");
            text.append(prayerName(context, entry.getKey())).append(' ').append(clock(place, entry.getValue()));
        }
        rows.add(text.toString());
        return rows;
    }
}
