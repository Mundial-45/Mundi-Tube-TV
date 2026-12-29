package com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.headers;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.view.View;
import android.util.TypedValue;
import android.widget.TextView;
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
    private int mHeaderHeight;
    private int mHeaderSpacing = -1;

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
            grid.setScrollEnabled(false);
            grid.setOverScrollMode(View.OVER_SCROLL_NEVER);
            int touchSlop = ViewConfiguration.get(grid.getContext()).getScaledTouchSlop();
            grid.addOnItemTouchListener(new RecyclerView.SimpleOnItemTouchListener() {
                private float downY;

                @Override
                public boolean onInterceptTouchEvent(@NonNull RecyclerView recycler, @NonNull MotionEvent event) {
                    if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                        downY = event.getY();
                    }
                    // Leanback's scroll flag controls focus scrolling. Consume vertical
                    // drags before RecyclerView can move the menu by touch.
                    return event.getActionMasked() == MotionEvent.ACTION_MOVE
                            && Math.abs(event.getY() - downY) > touchSlop;
                }
            });
            mHeaderSpacing = -1;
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

        if (grid.getWindowAlignment() != VerticalGridView.WINDOW_ALIGN_BOTH_EDGE) {
            grid.setWindowAlignment(VerticalGridView.WINDOW_ALIGN_BOTH_EDGE);
        }
        int[] location = new int[2];
        grid.getLocationOnScreen(location);
        android.graphics.Rect visibleWindow = new android.graphics.Rect();
        grid.getWindowVisibleDisplayFrame(visibleWindow);
        int visibleHeight = Math.min(grid.getHeight(), visibleWindow.bottom - location[1]);
        int bottomMargin = Math.round(12 * getResources().getDisplayMetrics().density);
        int available = visibleHeight - grid.getPaddingTop() - grid.getPaddingBottom() - bottomMargin;
        int count = adapter.size();
        if (available <= 0 || count == 0) {
            return;
        }

        boolean hasSpacer = findSpacerPosition(adapter) >= 0;
        int rows = count - (hasSpacer ? 1 : 0);
        if (rows == 0) {
            return;
        }

        float density = getResources().getDisplayMetrics().density;
        int standardHeight = Math.round(34 * density);
        int gaps = count - 1;
        int preferredSpacing = getResources().getDimensionPixelSize(R.dimen.browse_headers_vertical_spacing);
        int spacing = gaps == 0 ? 0
                : Math.max(0, Math.min(preferredSpacing, (available - rows * standardHeight) / gaps));
        if (mHeaderSpacing != spacing) {
            mHeaderSpacing = spacing;
            grid.setVerticalSpacing(spacing);
        }
        mHeaderHeight = Math.max(1, Math.min(standardHeight, (available - spacing * gaps) / rows));
        updateSpacerHeight(hasSpacer ? Math.max(0, available - mHeaderHeight * rows - spacing * gaps) : 0);

        for (int i = 0; i < grid.getChildCount(); i++) {
            RecyclerView.ViewHolder holder = grid.getChildViewHolder(grid.getChildAt(i));
            if (holder instanceof ItemBridgeAdapter.ViewHolder) {
                resizeHeader((ItemBridgeAdapter.ViewHolder) holder);
            }
        }
    }

    private void resizeHeader(ItemBridgeAdapter.ViewHolder holder) {
        View header = holder.getViewHolder().view;
        TextView label = header.findViewById(R.id.header_label);
        if (label == null || mHeaderHeight <= 0) {
            return;
        }
        View item = holder.itemView;
        if (item.getLayoutParams() != null && item.getLayoutParams().height != mHeaderHeight) {
            item.getLayoutParams().height = mHeaderHeight;
            item.requestLayout();
        }
        View icon = header.findViewById(R.id.header_icon);
        if (icon != null) {
            int size = Math.min(mHeaderHeight, Math.round(32 * getResources().getDisplayMetrics().density));
            if (icon.getLayoutParams().height != size) {
                icon.getLayoutParams().height = size;
                icon.getLayoutParams().width = size;
                icon.requestLayout();
            }
        }
        int textSize = Math.min(Math.round(18 * getResources().getDisplayMetrics().scaledDensity),
                Math.max(1, Math.round(mHeaderHeight * .68f)));
        if (label.getTextSize() != textSize) {
            label.setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize);
        }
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
                    resizeHeader(viewHolder);
                    pinAccountsToBottom();
                }
            };
}
