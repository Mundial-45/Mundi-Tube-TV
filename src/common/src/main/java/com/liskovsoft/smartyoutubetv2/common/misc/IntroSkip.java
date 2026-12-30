package com.liskovsoft.smartyoutubetv2.common.misc;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;

import com.liskovsoft.smartyoutubetv2.common.R;

public final class IntroSkip {
    private static final String PREFERENCES = "mundi_intro";
    private static final String SECONDS = "auto_seconds";
    private static final int[] OPTIONS = {0, 15, 30, 60, 90};

    private IntroSkip() {}

    public static int configuredSeconds(Context context) {
        if (context == null) return 0;
        int selected = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getInt(SECONDS, 0);
        for (int seconds : OPTIONS) if (selected == seconds) return selected;
        return 0;
    }

    public static void open(Context context) {
        while (context instanceof ContextWrapper && !(context instanceof Activity)) {
            context = ((ContextWrapper) context).getBaseContext();
        }
        if (!(context instanceof Activity)) return;
        Activity host = (Activity) context;
        if (host.isFinishing() || host.isDestroyed()) return;
        SharedPreferences preferences = host.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        int selected = configuredSeconds(host);
        String[] labels = new String[OPTIONS.length];
        int checked = 0;
        for (int index = 0; index < OPTIONS.length; index++) {
            int seconds = OPTIONS[index];
            labels[index] = seconds == 0 ? host.getString(R.string.mundi_intro_off)
                    : host.getString(R.string.mundi_intro_seconds, seconds);
            if (selected == seconds) checked = index;
        }
        new AlertDialog.Builder(host).setTitle(R.string.mundi_intro_auto)
                .setSingleChoiceItems(labels, checked, (dialog, index) -> {
                    preferences.edit().putInt(SECONDS, OPTIONS[index]).apply();
                    dialog.dismiss();
                })
                .setNegativeButton(android.R.string.cancel, null).show();
    }
}
