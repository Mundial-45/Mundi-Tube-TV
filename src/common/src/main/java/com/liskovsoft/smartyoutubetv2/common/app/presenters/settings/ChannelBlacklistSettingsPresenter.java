package com.liskovsoft.smartyoutubetv2.common.app.presenters.settings;

import android.content.Context;
import android.util.Pair;

import com.liskovsoft.smartyoutubetv2.common.R;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.UiOptionItem;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.AppDialogPresenter;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.base.BasePresenter;
import com.liskovsoft.smartyoutubetv2.common.prefs.BlockedChannelData;

import java.util.List;

public class ChannelBlacklistSettingsPresenter extends BasePresenter<Void> {
    public ChannelBlacklistSettingsPresenter(Context context) {
        super(context);
    }

    public static ChannelBlacklistSettingsPresenter instance(Context context) {
        return new ChannelBlacklistSettingsPresenter(context);
    }

    public void show() {
        BlockedChannelData data = BlockedChannelData.instance(getContext());
        AppDialogPresenter dialog = AppDialogPresenter.instance(getContext());
        List<Pair<String, String>> channels = data.getChannelIdsWithNames();

        if (channels.isEmpty()) {
            dialog.appendSingleButton(UiOptionItem.from(
                    getContext().getString(R.string.mundi_blacklist_empty)));
        } else {
            for (Pair<String, String> channel : channels) {
                String label = channel.second != null && !channel.second.isEmpty()
                        ? channel.second : channel.first;
                dialog.appendSingleButton(UiOptionItem.from(
                        getContext().getString(R.string.mundi_blacklist_remove) + " · " + label,
                        option -> {
                            data.removeChannel(channel.first, channel.second);
                            show();
                        }));
            }
            dialog.appendSingleButton(UiOptionItem.from(
                    getContext().getString(R.string.mundi_blacklist_clear),
                    option -> {
                        data.clear();
                        show();
                    }));
        }

        dialog.showDialog(getContext().getString(R.string.mundi_blacklist_title));
    }
}
