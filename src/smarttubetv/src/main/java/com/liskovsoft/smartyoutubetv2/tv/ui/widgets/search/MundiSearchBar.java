package com.liskovsoft.smartyoutubetv2.tv.ui.widgets.search;

import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.liskovsoft.smartyoutubetv2.tv.R;

public class MundiSearchBar extends LinearLayout {
    private TextView mHint;

    public MundiSearchBar(Context context) {
        super(context);
        init();
    }

    public MundiSearchBar(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public MundiSearchBar(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        setFocusable(true);
        setFocusableInTouchMode(true);
        setClickable(true);
        int padH = dp(16);
        int padV = dp(8);
        setPaddingRelative(padH, padV, padH, padV);
        setBackgroundResource(R.drawable.mundi_search_bar);

        ImageView icon = new ImageView(getContext());
        int iconSize = dp(22);
        LayoutParams iconParams = new LayoutParams(iconSize, iconSize);
        iconParams.setMarginEnd(dp(10));
        icon.setLayoutParams(iconParams);
        icon.setImageResource(R.drawable.mundi_search_icon);
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);

        mHint = new TextView(getContext());
        mHint.setLayoutParams(new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        mHint.setText(R.string.mundi_search_hint);
        mHint.setTextColor(0xE6FFFFFF);
        mHint.setTextSize(16);
        mHint.setSingleLine(true);
        mHint.setEllipsize(android.text.TextUtils.TruncateAt.END);

        addView(icon);
        addView(mHint);
        setContentDescription(getContext().getString(R.string.mundi_search_hint));
    }

    public void refreshHint() {
        if (mHint != null) {
            mHint.setText(R.string.mundi_search_hint);
            setContentDescription(getContext().getString(R.string.mundi_search_hint));
        }
    }

    public void applyThirdWidth() {
        int width = getResources().getDisplayMetrics().widthPixels / 3;
        if (width <= 0) {
            return;
        }
        android.view.ViewGroup.LayoutParams params = getLayoutParams();
        if (params == null) {
            params = new LayoutParams(width, dp(44));
        } else {
            params.width = width;
            params.height = dp(44);
        }
        setLayoutParams(params);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
