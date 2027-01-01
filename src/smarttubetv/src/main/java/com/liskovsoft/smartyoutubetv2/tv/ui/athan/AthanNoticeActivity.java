package com.liskovsoft.smartyoutubetv2.tv.ui.athan;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.liskovsoft.smartyoutubetv2.common.R;
import com.liskovsoft.smartyoutubetv2.common.athan.AthanSchedule;

/** Full screen prayer time notice. Playback is paused by the activity lifecycle while it is open. */
public class AthanNoticeActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable unanswered = this::finish;

    @Override
    protected void onResume() {
        super.onResume();
        handler.postDelayed(unanswered, AthanSchedule.UNANSWERED_MS);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(unanswered);
        super.onPause();
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        AthanSchedule.showing = true;
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        AthanSchedule.Place place = AthanSchedule.place(this);
        String prayer = getIntent().getStringExtra("prayer");
        long stamp = getIntent().getLongExtra("time", 0L);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setBackgroundColor(0xff1a1033);

        box.addView(text("🕌", 48f, Color.WHITE));
        box.addView(text(AthanSchedule.prayerName(this, prayer == null ? "isha" : prayer), 40f, Color.WHITE));
        if (place != null) {
            box.addView(text(AthanSchedule.clock(place, stamp) + "  ·  " + place.name, 18f, 0xffc9b8ff));
        }

        Button close = new Button(this);
        close.setText(R.string.mundi_athan_close);
        close.setTextSize(18f);
        close.setOnClickListener(view -> finish());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(220), LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(28);
        box.addView(close, params);

        setContentView(box);
        close.requestFocus();
    }

    private TextView text(String value, float size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(16), dp(6), dp(16), dp(6));
        return view;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        if (isFinishing()) AthanSchedule.showing = false;
        super.onDestroy();
    }
}
