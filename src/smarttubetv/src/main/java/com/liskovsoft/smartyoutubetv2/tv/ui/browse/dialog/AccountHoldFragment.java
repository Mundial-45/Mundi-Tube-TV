package com.liskovsoft.smartyoutubetv2.tv.ui.browse.dialog;

import androidx.fragment.app.Fragment;
import androidx.leanback.app.BrowseSupportFragment;

/**
 * Empty main fragment used when an account sidebar row is focused
 * before any real section fragment exists.
 */
public class AccountHoldFragment extends Fragment implements BrowseSupportFragment.MainFragmentAdapterProvider {
    private final BrowseSupportFragment.MainFragmentAdapter<Fragment> mMainFragmentAdapter =
            new BrowseSupportFragment.MainFragmentAdapter<Fragment>(this) {
                @Override
                public void setEntranceTransitionState(boolean state) {
                    // Keep the placeholder still.
                }
            };

    @Override
    public BrowseSupportFragment.MainFragmentAdapter<Fragment> getMainFragmentAdapter() {
        return mMainFragmentAdapter;
    }
}
