package com.liskovsoft.smartyoutubetv2.common.prefs;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Pair;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.liskovsoft.sharedutils.helpers.Helpers;
import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.BrowsePresenter;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.SearchPresenter;
import com.liskovsoft.smartyoutubetv2.common.misc.ChannelBlacklist;
import com.liskovsoft.smartyoutubetv2.common.prefs.AppPrefs.ProfileChangeListener;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class BlockedChannelData implements ProfileChangeListener {
    private static final String BLOCKED_CHANNEL_DATA = "blocked_channel_data";
    @SuppressLint("StaticFieldLeak")
    private static BlockedChannelData sInstance;
    private final Context mContext;
    private final AppPrefs mPrefs;
    private final List<Channel> mChannels = new ArrayList<>();
    private final List<BlockedChannelListener> mListeners = new ArrayList<>();

    private static class Channel {
        public String channelId;
        public String channelName;

        public Channel(String channelId, String channelName) {
            this.channelId = channelId;
            this.channelName = channelName;
        }

        public static Channel fromString(String specs) {
            String[] split = Helpers.splitObj(specs);

            if (split == null || split.length != 2) {
                return null;
            }

            return new Channel(Helpers.parseStr(split[0]), Helpers.parseStr(split[1]));
        }

        boolean matches(String otherId, String otherName) {
            return ChannelBlacklist.matches(channelId, channelName, otherId, otherName);
        }

        @Override
        public boolean equals(@Nullable Object obj) {
            if (obj instanceof Channel) {
                Channel channel = (Channel) obj;
                return matches(channel.channelId, channel.channelName);
            }

            return super.equals(obj);
        }

        @NonNull
        @Override
        public String toString() {
            return Helpers.mergeObj(channelId, channelName);
        }
    }

    public interface BlockedChannelListener {
        void onChanged();
    }

    private BlockedChannelData(Context context) {
        mContext = context;
        mPrefs = AppPrefs.instance(context);
        mPrefs.addListener(this);
        restoreState();
    }

    public static BlockedChannelData instance(Context context) {
        if (sInstance == null) {
            sInstance = new BlockedChannelData(context.getApplicationContext());
        }

        return sInstance;
    }

    /**
     * Add a channel to the block list
     */
    public void addChannel(String channelId, String channelName) {
        if (Helpers.allNulls(channelId, channelName)) {
            return;
        }

        removeMatching(channelId, channelName);
        mChannels.add(new Channel(channelId, channelName));

        persistState();
        notifyListeners();
    }

    /**
     * Remove a channel from the list
     */
    public void removeChannel(String channelId, String channelName) {
        if (Helpers.allNulls(channelId, channelName) || mChannels.isEmpty()) {
            return;
        }

        removeMatching(channelId, channelName);

        persistState();
        notifyListeners();
    }

    /**
     * Check if a channel is blocked
     */
    public boolean containsChannel(String channelId, String channelName) {
        if (Helpers.allNulls(channelId, channelName) || mChannels.isEmpty()) {
            return false;
        }

        for (Channel channel : mChannels) {
            if (channel.matches(channelId, channelName)) {
                return true;
            }
        }

        return false;
    }

    public boolean containsVideo(Video video) {
        if (video == null || mChannels.isEmpty()) {
            return false;
        }

        String author = null;
        try {
            author = video.getAuthor();
        } catch (Throwable ignored) {
        }

        for (Channel channel : mChannels) {
            if (ChannelBlacklist.matchesVideo(channel.channelId, channel.channelName,
                    video.channelId, author, video.author, video.title, video.isChannel())) {
                return true;
            }
        }

        return false;
    }

    /**
     * Get all blocked channels with their names
     *
     * @return List of channelId -> channel name
     */
    public List<Pair<String, String>> getChannelIdsWithNames() {
        List<Pair<String, String>> result = new ArrayList<>();

        for (Channel item : mChannels) {
            result.add(new Pair<>(item.channelId, item.channelName));
        }

        return result;
    }

    /**
     * Get the count of blacklisted channels
     *
     * @return Number of blacklisted channels
     */
    public int getChannelCount() {
        return mChannels.size();
    }

    public boolean isEmpty() {
        return mChannels.isEmpty();
    }

    /**
     * Clear all blacklisted channels
     */
    public void clear() {
        mChannels.clear();
        persistState();
        notifyListeners();
    }

    private synchronized void restoreState() {
        String data = mPrefs.getProfileData(BLOCKED_CHANNEL_DATA);

        String[] split = Helpers.splitData(data);

        mChannels.clear();
        mChannels.addAll(Helpers.parseList(split, 0, Channel::fromString));
        // null

        restoreOldData(split);
    }

    private void restoreOldData(String[] split) {
        Map<String, String> channelIdsWithNames = Helpers.parseMap(split, 1, Helpers::parseStr, Helpers::parseStr);

        if (!channelIdsWithNames.isEmpty()) {
            for (Entry<String, String> entry : channelIdsWithNames.entrySet()) {
                Channel channel = new Channel(entry.getKey(), entry.getValue());
                if (!containsChannel(channel.channelId, channel.channelName)) {
                    mChannels.add(channel);
                }
            }
        }
    }

    public void persistNow() {
        persistStateInt();
    }

    private void persistState() {
        persistStateInt();
    }

    private synchronized void persistStateInt() {
        mPrefs.setProfileData(BLOCKED_CHANNEL_DATA, Helpers.mergeData(
                mChannels, null));
    }

    public void addListener(BlockedChannelListener listener) {
        if (!mListeners.contains(listener)) {
            mListeners.add(listener);
        }
    }

    public void removeListener(BlockedChannelListener listener) {
        mListeners.remove(listener);
    }

    private void notifyListeners() {
        for (BlockedChannelListener listener : mListeners) {
            listener.onChanged();
        }
        refreshVisibleSurfaces();
    }

    private void refreshVisibleSurfaces() {
        // Don't rebuild the sidebar here: that reloads the current section (Home) on every block.
        // The blocked video is already removed from the visible grid by the menu action.
        try {
            SearchPresenter.instance(mContext).refreshVisibleResults();
        } catch (Throwable ignored) {
        }
    }

    private void removeMatching(String channelId, String channelName) {
        Iterator<Channel> iterator = mChannels.iterator();
        while (iterator.hasNext()) {
            Channel channel = iterator.next();
            if (channel.matches(channelId, channelName)) {
                iterator.remove();
            }
        }
    }

    @Override
    public void onProfileChanged() {
        restoreState();
    }
}
