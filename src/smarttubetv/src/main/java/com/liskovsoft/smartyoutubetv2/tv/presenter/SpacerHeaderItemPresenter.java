package com.liskovsoft.smartyoutubetv2.tv.presenter;

import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.RowHeaderPresenter;

/**
 * Invisible, non-focusable gap that pushes account rows to the bottom of the sidebar.
 */
public class SpacerHeaderItemPresenter extends RowHeaderPresenter {
    private int mHeightPx;

    public void setHeightPx(int heightPx) {
        mHeightPx = Math.max(0, heightPx);
    }

    public int getHeightPx() {
        return mHeightPx;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent) {
        View view = new FrameLayout(parent.getContext());
        view.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, mHeightPx));
        view.setFocusable(false);
        view.setFocusableInTouchMode(false);
        view.setClickable(false);
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(Presenter.ViewHolder viewHolder, Object item) {
        View view = viewHolder.view;
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params == null) {
            params = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, mHeightPx);
        } else {
            params.width = ViewGroup.LayoutParams.MATCH_PARENT;
            params.height = mHeightPx;
        }
        view.setLayoutParams(params);
        view.setFocusable(false);
        view.setFocusableInTouchMode(false);
        view.setClickable(false);
        if (view.getParent() instanceof View) {
            View parent = (View) view.getParent();
            parent.setFocusable(false);
            parent.setClickable(false);
        }
    }

    @Override
    public void onUnbindViewHolder(Presenter.ViewHolder viewHolder) {
        // NOP
    }

    @Override
    protected void onSelectLevelChanged(RowHeaderPresenter.ViewHolder holder) {
        holder.view.setAlpha(0f);
    }
}
