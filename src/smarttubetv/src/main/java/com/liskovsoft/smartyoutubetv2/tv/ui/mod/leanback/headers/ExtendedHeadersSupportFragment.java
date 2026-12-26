package com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.headers;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnLayoutChangeListener;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.leanback.app.HeadersSupportFragment;
import androidx.leanback.widget.ItemBridgeAdapter;
import androidx.leanback.widget.ObjectAdapter;
import androidx.leanback.widget.PageRow;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowHeaderPresenter;
import androidx.leanback.widget.VerticalGridView;
import androidx.recyclerview.widget.RecyclerView;
import com.liskovsoft.sharedutils.helpers.Helpers;
import com.liskovsoft.sharedutils.helpers.KeyHelpers;
import com.liskovsoft.smartyoutubetv2.common.misc.AccountProfiles;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.presenter.SpacerHeaderItemPresenter;

public class ExtendedHeadersSupportFragment extends HeadersSupportFragment {
    public interface OnHeaderLongPressedListener {
        /**
         * Called when a header item has been long pressed.
         *
         * @param viewHolder Row ViewHolder object corresponding to the selected Header.
         * @param row Row object corresponding to the selected Header.
         */
        void onHeaderLongPressed(RowHeaderPresenter.ViewHolder viewHolder, Row row);
    }

    private OnHeaderLongPressedListener mOnHeaderLongPressedListener;
    private SpacerHeaderItemPresenter mSpacerPresenter;
    private boolean mPinPosted;

    public ExtendedHeadersSupportFragment() {
        Helpers.setField(this, "mAdapterListener", mCustomAdapterListener);
    }

    public void setOnHeaderLongPressedListener(OnHeaderLongPressedListener listener) {
        mOnHeaderLongPressedListener = listener;
    }

    public void setSpacerPresenter(SpacerHeaderItemPresenter presenter) {
        mSpacerPresenter = presenter;
        pinAccountsToBottom();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        VerticalGridView grid = getVerticalGridView();
        if (grid != null) {
            grid.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> pinAccountsToBottom());
            grid.addOnChildAttachStateChangeListener(new RecyclerView.OnChildAttachStateChangeListener() {
                @Override
                public void onChildViewAttachedToWindow(@NonNull View child) {
                    pinAccountsToBottom();
                }

                @Override
                public void onChildViewDetachedFromWindow(@NonNull View child) {
                    // NOP
                }
            });
        }
        pinAccountsToBottom();
    }

    public void pinAccountsToBottom() {
        VerticalGridView grid = getVerticalGridView();
        if (grid == null || mSpacerPresenter == null) {
            return;
        }
        if (mPinPosted) {
            return;
        }
        mPinPosted = true;
        grid.post(() -> {
            mPinPosted = false;
            applyBottomPin();
        });
    }

    private void applyBottomPin() {
        VerticalGridView grid = getVerticalGridView();
        ObjectAdapter adapter = getAdapter();
        if (grid == null || adapter == null || mSpacerPresenter == null || getContext() == null) {
            return;
        }

        int spacerPos = findSpacerPosition(adapter);
        if (spacerPos < 0) {
            updateSpacerHeight(0);
            return;
        }

        int available = grid.getHeight() - grid.getPaddingTop() - grid.getPaddingBottom();
        if (available <= 0) {
            return;
        }

        int childCount = grid.getChildCount();
        if (childCount < adapter.size()) {
            // Not every header is laid out: keep the list scrollable and drop the gap.
            updateSpacerHeight(0);
            return;
        }

        int spacing = getResources().getDimensionPixelSize(R.dimen.browse_headers_vertical_spacing);
        int contentWithoutSpacer = 0;
        int laidOutRows = 0;
        for (int i = 0; i < childCount; i++) {
            View child = grid.getChildAt(i);
            int position = grid.getChildAdapterPosition(child);
            if (position == spacerPos) {
                continue;
            }
            contentWithoutSpacer += child.getHeight();
            laidOutRows++;
        }

        int expectedRows = adapter.size() - 1;
        if (laidOutRows < expectedRows) {
            // Real sections already overflow the sidebar: keep the list scrollable.
            updateSpacerHeight(0);
            return;
        }

        contentWithoutSpacer += spacing * Math.max(0, adapter.size() - 1);

        int bottomPad = Math.round(16 * getResources().getDisplayMetrics().density);
        int spacer = AccountProfiles.bottomPinSpacerPx(available, contentWithoutSpacer, bottomPad);
        updateSpacerHeight(spacer);
    }

    private void updateSpacerHeight(int spacerPx) {
        if (mSpacerPresenter.getHeightPx() == spacerPx) {
            return;
        }
        mSpacerPresenter.setHeightPx(spacerPx);
        VerticalGridView grid = getVerticalGridView();
        ObjectAdapter adapter = getAdapter();
        if (grid == null || adapter == null) {
            return;
        }
        int spacerPos = findSpacerPosition(adapter);
        if (spacerPos < 0) {
            return;
        }
        RecyclerView.ViewHolder holder = grid.findViewHolderForAdapterPosition(spacerPos);
        if (holder != null) {
            View item = holder.itemView;
            ViewGroupLayout(item, spacerPx);
            if (item instanceof android.view.ViewGroup && ((android.view.ViewGroup) item).getChildCount() > 0) {
                ViewGroupLayout(((android.view.ViewGroup) item).getChildAt(0), spacerPx);
            }
        } else if (getBridgeAdapter() != null) {
            getBridgeAdapter().notifyItemChanged(spacerPos);
        }
    }

    private static void ViewGroupLayout(View view, int heightPx) {
        if (view == null) {
            return;
        }
        android.view.ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params == null) {
            params = new android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT, heightPx);
        } else {
            params.height = heightPx;
        }
        view.setLayoutParams(params);
        view.setFocusable(false);
        view.setClickable(false);
    }

    private static int findSpacerPosition(ObjectAdapter adapter) {
        for (int i = 0; i < adapter.size(); i++) {
            Object item = adapter.get(i);
            if (item instanceof PageRow) {
                PageRow row = (PageRow) item;
                if (row.getHeaderItem() != null
                        && AccountProfiles.isSpacerSection((int) row.getHeaderItem().getId())) {
                    return i;
                }
            }
        }
        return -1;
    }

    private final ItemBridgeAdapter.AdapterListener mCustomAdapterListener =
            new ItemBridgeAdapter.AdapterListener() {
                @Override
                public void onCreate(final ItemBridgeAdapter.ViewHolder viewHolder) {
                    ItemBridgeAdapter.Wrapper wrapper = (ItemBridgeAdapter.Wrapper) Helpers.getField(ExtendedHeadersSupportFragment.this, "mWrapper");
                    OnLayoutChangeListener layoutChangeListener = (OnLayoutChangeListener) Helpers.getField(ExtendedHeadersSupportFragment.this, "sLayoutChangeListener");

                    View headerView = viewHolder.getViewHolder().view;
                    headerView.setOnClickListener(v -> {
                        OnHeaderClickedListener onHeaderClickedListener =
                                (OnHeaderClickedListener) Helpers.getField(ExtendedHeadersSupportFragment.this, "mOnHeaderClickedListener");
                        if (onHeaderClickedListener != null) {
                            onHeaderClickedListener.onHeaderClicked(
                                    (RowHeaderPresenter.ViewHolder) viewHolder.getViewHolder(),
                                    (Row) viewHolder.getItem());
                        }
                    });

                    // NEW CODE
                    headerView.setOnLongClickListener(v -> {
                        if (mOnHeaderLongPressedListener != null) {
                            mOnHeaderLongPressedListener.onHeaderLongPressed(
                                    (RowHeaderPresenter.ViewHolder) viewHolder.getViewHolder(),
                                    (Row) viewHolder.getItem());
                            return true; // don't provoke single click event
                        }

                        return false; // work as usual
                    });

                    // NEW CODE
                    headerView.setOnKeyListener((v, keyCode, event) -> {
                        if (mOnHeaderLongPressedListener != null) {
                            if (KeyHelpers.isMenuKey(keyCode)) {
                                if (event.getAction() == KeyEvent.ACTION_DOWN) {
                                    mOnHeaderLongPressedListener.onHeaderLongPressed(
                                            (RowHeaderPresenter.ViewHolder) viewHolder.getViewHolder(),
                                            (Row) viewHolder.getItem());
                                }
                            }
                        }

                        return false; // enable navigation events
                    });

                    if (wrapper != null) {
                        viewHolder.itemView.addOnLayoutChangeListener(layoutChangeListener);
                    } else {
                        headerView.addOnLayoutChangeListener(layoutChangeListener);
                    }
                }

                @Override
                public void onBind(ItemBridgeAdapter.ViewHolder viewHolder) {
                    pinAccountsToBottom();
                }
            };
}
