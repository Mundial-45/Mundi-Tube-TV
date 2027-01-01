package com.liskovsoft.smartyoutubetv2.common.athan;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.widget.EditText;
import android.widget.Toast;

import com.liskovsoft.smartyoutubetv2.common.R;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.UiOptionItem;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.AppDialogPresenter;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Athan settings: on/off, city, method and minute corrections. Opened from Settings → Player. */
public final class AthanSettings {
    private static final Handler handler = new Handler(Looper.getMainLooper());

    private AthanSettings() {
    }

    public static void appendButton(Context context, AppDialogPresenter settingsPresenter) {
        settingsPresenter.appendSingleButton(UiOptionItem.from(context.getString(R.string.mundi_athan_title), option -> {
            settingsPresenter.closeDialog();
            show(context);
        }));
    }

    public static void show(Context context) {
        final Activity host = AthanSchedule.host(context);
        if (host == null) return;
        final SharedPreferences prefs = AthanSchedule.prefs(host);
        final AthanSchedule.Place place = AthanSchedule.place(host);
        final boolean on = place != null && prefs.getBoolean("on", false);
        List<String> rows = new ArrayList<>();
        List<Runnable> actions = new ArrayList<>();

        rows.add((on ? "✓" : "○") + "   " + host.getString(R.string.mundi_athan_title));
        actions.add(() -> {
            if (place == null) askCity(host);
            else {
                prefs.edit().putBoolean("on", !on).apply();
                show(host);
            }
        });
        rows.add(host.getString(R.string.mundi_athan_city) + "\n" + (place != null ? place.name : "—"));
        actions.add(() -> askCity(host));
        if (place != null) {
            rows.add(host.getString(R.string.mundi_athan_method) + "\n" + PrayerTimes.method(AthanSchedule.methodKey(host)).label);
            actions.add(() -> chooseMethod(host));
            rows.add(host.getString(R.string.mundi_athan_adjust));
            actions.add(() -> chooseAdjust(host));
            rows.add(host.getString(R.string.mundi_athan_today) + "\n"
                    + AthanSchedule.labelsOf(host, place, System.currentTimeMillis()).get(0));
            actions.add(() -> show(host));
            rows.add(host.getString(R.string.mundi_athan_test));
            actions.add(() -> AthanSchedule.show(host, "dhuhr", System.currentTimeMillis()));
        }

        new AlertDialog.Builder(host).setTitle(R.string.mundi_athan_title)
                .setItems(rows.toArray(new String[0]), (dialog, which) -> actions.get(which).run())
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void askCity(Activity host) {
        final EditText field = new EditText(host);
        field.setHint(R.string.mundi_athan_city);
        new AlertDialog.Builder(host).setTitle(R.string.mundi_athan_city).setView(field)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    String query = field.getText().toString().trim();
                    if (query.isEmpty()) show(host);
                    else searchCity(host, query);
                })
                .setNegativeButton(android.R.string.cancel, (dialog, which) -> show(host))
                .show();
    }

    private static void searchCity(Activity host, String query) {
        new Thread(() -> {
            final List<JSONObject> found = fetchCities(query);
            handler.post(() -> {
                if (found.isEmpty()) {
                    Toast.makeText(host, R.string.mundi_athan_not_found, Toast.LENGTH_LONG).show();
                    show(host);
                } else {
                    pickCity(host, found);
                }
            });
        }, "athan-city").start();
    }

    private static List<JSONObject> fetchCities(String query) {
        List<JSONObject> out = new ArrayList<>();
        try {
            String address = "https://geocoding-api.open-meteo.com/v1/search?count=8&format=json&language=es&name="
                    + URLEncoder.encode(query, "UTF-8");
            HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"))) {
                StringBuilder body = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) body.append(line);
                JSONArray results = new JSONObject(body.toString()).optJSONArray("results");
                if (results != null) {
                    for (int i = 0; i < results.length(); i++) out.add(results.getJSONObject(i));
                }
            } finally {
                connection.disconnect();
            }
        } catch (Exception ignored) {
            // Offline or no match: the caller shows the not-found message.
        }
        return out;
    }

    private static void pickCity(Activity host, List<JSONObject> found) {
        String[] names = new String[found.size()];
        for (int i = 0; i < found.size(); i++) {
            JSONObject city = found.get(i);
            List<String> parts = new ArrayList<>();
            for (String field : new String[]{"name", "admin1", "country"}) {
                String value = city.optString(field, "");
                if (!value.isEmpty()) parts.add(value);
            }
            names[i] = String.join(", ", parts);
        }
        new AlertDialog.Builder(host).setTitle(R.string.mundi_athan_city)
                .setItems(names, (dialog, which) -> {
                    JSONObject city = found.get(which);
                    AthanSchedule.prefs(host).edit()
                            .putString("name", city.optString("name", ""))
                            .putString("lat", String.valueOf(city.optDouble("latitude")))
                            .putString("lng", String.valueOf(city.optDouble("longitude")))
                            .putString("zone", city.optString("timezone", "UTC"))
                            .putString("country", city.optString("country_code", ""))
                            .remove("method")
                            .putBoolean("on", true)
                            .apply();
                    show(host);
                })
                .setNegativeButton(android.R.string.cancel, (dialog, which) -> show(host))
                .show();
    }

    private static void chooseMethod(Activity host) {
        final SharedPreferences prefs = AthanSchedule.prefs(host);
        List<String> labels = new ArrayList<>();
        for (PrayerTimes.Method method : PrayerTimes.METHODS) labels.add(method.label);
        String current = AthanSchedule.methodKey(host);
        int checked = 0;
        for (int i = 0; i < PrayerTimes.METHODS.size(); i++) {
            if (PrayerTimes.METHODS.get(i).key.equals(current)) checked = i;
        }
        new AlertDialog.Builder(host).setTitle(R.string.mundi_athan_method)
                .setSingleChoiceItems(labels.toArray(new String[0]), checked, (dialog, which) -> {
                    prefs.edit().putString("method", PrayerTimes.METHODS.get(which).key).apply();
                    dialog.dismiss();
                    show(host);
                })
                .setNegativeButton(android.R.string.cancel, (dialog, which) -> show(host))
                .show();
    }

    private static void chooseAdjust(Activity host) {
        final SharedPreferences prefs = AthanSchedule.prefs(host);
        String[] labels = new String[PrayerTimes.PRAYERS.size()];
        for (int i = 0; i < labels.length; i++) {
            String key = PrayerTimes.PRAYERS.get(i);
            labels[i] = AthanSchedule.prayerName(host, key) + "   "
                    + String.format(Locale.ROOT, "%+d min", prefs.getInt("adj." + key, 0));
        }
        new AlertDialog.Builder(host).setTitle(R.string.mundi_athan_adjust)
                .setItems(labels, (dialog, which) -> chooseMinutes(host, PrayerTimes.PRAYERS.get(which)))
                .setNegativeButton(android.R.string.cancel, (dialog, which) -> show(host))
                .show();
    }

    private static void chooseMinutes(Activity host, String key) {
        final SharedPreferences prefs = AthanSchedule.prefs(host);
        String[] steps = new String[31];
        for (int i = 0; i < steps.length; i++) steps[i] = String.format(Locale.ROOT, "%+d min", i - 15);
        new AlertDialog.Builder(host).setTitle(AthanSchedule.prayerName(host, key))
                .setSingleChoiceItems(steps, prefs.getInt("adj." + key, 0) + 15, (dialog, which) -> {
                    prefs.edit().putInt("adj." + key, which - 15).apply();
                    dialog.dismiss();
                    show(host);
                })
                .setNegativeButton(android.R.string.cancel, (dialog, which) -> show(host))
                .show();
    }
}
