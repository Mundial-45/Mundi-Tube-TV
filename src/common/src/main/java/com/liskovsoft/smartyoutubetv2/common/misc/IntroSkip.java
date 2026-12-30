package com.liskovsoft.smartyoutubetv2.common.misc;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;

import com.liskovsoft.smartyoutubetv2.common.R;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.AppDialogPresenter;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.OptionItem;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.UiOptionItem;

public final class IntroSkip {
    private static final String PREFERENCES = "mundi_intro";
    private static final String SECONDS = "auto_seconds";
    private static final int[] OPTIONS = {0, 5, 15, 30, 60, 90};

    private IntroSkip() {}

    public static int configuredSeconds(Context context) {
        if (context == null) return 0;
        int selected = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getInt(SECONDS, 0);
        for (int seconds : OPTIONS) if (selected == seconds) return selected;
        return 0;
    }

    public static void appendPlayerSettings(Context context, AppDialogPresenter presenter) {
        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        int selected = configuredSeconds(context);
        java.util.List<OptionItem> options = new java.util.ArrayList<>();
        for (int seconds : OPTIONS) {
            options.add(UiOptionItem.from(optionLabel(context, seconds),
                    option -> preferences.edit().putInt(SECONDS, seconds).apply(), selected == seconds));
        }
        presenter.appendRadioCategory(context.getString(R.string.mundi_intro_auto), options);
    }

    private static String endLabel(Context context, int seconds) {
        return seconds == 0 ? context.getString(R.string.mundi_intro_off)
                : context.getString(R.string.mundi_outro_seconds, seconds);
    }

    private static String optionLabel(Context context, int seconds) {
        return seconds == 0 ? context.getString(R.string.mundi_intro_off)
                : context.getString(R.string.mundi_intro_seconds, seconds);
    }

    public static void choose(Activity host, String title, int selected, boolean allowDefault,
                              java.util.function.IntConsumer listener) {
        choose(host, title, selected, allowDefault, false, listener);
    }

    public static void choose(Activity host, String title, int selected, boolean allowDefault, boolean end,
                              java.util.function.IntConsumer listener) {
        int offset = allowDefault ? 1 : 0;
        String[] labels = new String[OPTIONS.length + offset];
        if (allowDefault) labels[0] = host.getString(R.string.mundi_intro_default);
        int checked = 0;
        for (int index = 0; index < OPTIONS.length; index++) {
            int seconds = OPTIONS[index];
            labels[index + offset] = end ? endLabel(host, seconds) : optionLabel(host, seconds);
            if (selected == seconds) checked = index + offset;
        }
        new AlertDialog.Builder(host).setTitle(title)
                .setSingleChoiceItems(labels, checked, (dialog, index) -> {
                    dialog.dismiss();
                    listener.accept(index < offset ? -1 : OPTIONS[index - offset]);
                })
                .setNegativeButton(android.R.string.cancel, null).show();
    }
}
