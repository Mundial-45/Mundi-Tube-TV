package com.liskovsoft.smartyoutubetv2.common.misc;

import java.util.Locale;

/**
 * Pure matching helpers for the channel blacklist. Kept free of Android types so
 * unit tests can cover ID, name, NBSP/bullet suffixes and channel-card titles.
 */
public final class ChannelBlacklist {
    private ChannelBlacklist() {
    }

    public static String normalize(String name) {
        if (name == null) {
            return "";
        }

        StringBuilder out = new StringBuilder(name.length());
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c == '\u00A0' || c == '\u202F' || c == '\u2007' || c == '\u2009') {
                c = ' ';
            }
            if (c == '\u2022' || c == '•') {
                break;
            }
            out.append(c);
        }

        String collapsed = out.toString().trim().replaceAll("\\s+", " ");
        return collapsed.toLowerCase(Locale.ROOT);
    }

    public static boolean idsMatch(String first, String second) {
        return first != null && !first.isEmpty() && first.equals(second);
    }

    public static boolean namesMatch(String first, String second) {
        String left = normalize(first);
        String right = normalize(second);
        return !left.isEmpty() && left.equals(right);
    }

    public static boolean matches(String blockedId, String blockedName, String channelId, String channelName) {
        return idsMatch(blockedId, channelId) || namesMatch(blockedName, channelName);
    }

    public static boolean matchesVideo(String blockedId, String blockedName, String channelId,
                                       String author, String rawAuthor, String title, boolean channelCard) {
        if (idsMatch(blockedId, channelId)) {
            return true;
        }
        if (namesMatch(blockedName, author) || namesMatch(blockedName, rawAuthor)) {
            return true;
        }
        return channelCard && namesMatch(blockedName, title);
    }
}
