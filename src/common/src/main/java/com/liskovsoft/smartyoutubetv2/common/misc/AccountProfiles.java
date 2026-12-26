package com.liskovsoft.smartyoutubetv2.common.misc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pure helpers for custom account names, icon keys and sidebar rows.
 * Persistence lives in {@code app_prefs} via AccountProfileData.
 */
public final class AccountProfiles {
    public static final int SECTION_BASE = 200_000;
    public static final int SPACER_SECTION_ID = 199_000;
    public static final int CLICK_IGNORE = 0;
    public static final int CLICK_SWITCH = 1;
    public static final String ICON_DEFAULT = "default";
    public static final String[] ICON_KEYS = {
            "default", "family", "kids", "star", "music", "cinema",
            "sports", "gaming", "tv", "heart", "home", "smiley"
    };

    private AccountProfiles() {
    }

    public static String accountKey(int id, String name, String email) {
        if (id > 0) {
            return "id:" + id;
        }
        if (email != null && !email.trim().isEmpty()) {
            return "email:" + email.trim().toLowerCase(Locale.US);
        }
        if (name != null && !name.trim().isEmpty()) {
            return "name:" + name.trim().toLowerCase(Locale.US);
        }
        return "unknown";
    }

    public static String originalName(String name, String email) {
        if (name != null && !name.trim().isEmpty()) {
            return name.trim();
        }
        if (email != null && !email.trim().isEmpty()) {
            return email.trim();
        }
        return "";
    }

    public static String displayName(String customName, String originalName, String email) {
        if (customName != null && !customName.trim().isEmpty()) {
            return customName.trim();
        }
        return originalName(originalName, email);
    }

    public static String normalizeIcon(String iconKey) {
        if (iconKey == null) {
            return ICON_DEFAULT;
        }
        String key = iconKey.trim().toLowerCase(Locale.US);
        for (String known : ICON_KEYS) {
            if (known.equals(key)) {
                return known;
            }
        }
        return ICON_DEFAULT;
    }

    public static boolean isAccountSection(int sectionId) {
        return sectionId >= SECTION_BASE && sectionId < SECTION_BASE + 1_000;
    }

    public static boolean isSpacerSection(int sectionId) {
        return sectionId == SPACER_SECTION_ID;
    }

    public static boolean isAccountChromeSection(int sectionId) {
        return isAccountSection(sectionId) || isSpacerSection(sectionId);
    }

    public static int sectionId(int index) {
        return SECTION_BASE + index;
    }

    /**
     * Decide what a sidebar account click should do.
     * Missing rows stay ignored so a stale header cannot crash the browse view.
     */
    public static int sidebarClick(SidebarRow row) {
        if (row == null || row.account == null) {
            return CLICK_IGNORE;
        }
        if (row.selected || row.account.selected) {
            return CLICK_IGNORE;
        }
        return CLICK_SWITCH;
    }

    public static int sidebarClick(boolean hasAccount, boolean alreadySelected) {
        if (!hasAccount || alreadySelected) {
            return CLICK_IGNORE;
        }
        return CLICK_SWITCH;
    }

    /**
     * Extra height that pins account rows to the bottom of the sidebar.
     * Returns 0 when the list already fills or overflows the viewport.
     */
    public static int bottomPinSpacerPx(int availablePx, int contentWithoutSpacerPx, int bottomPadPx) {
        if (availablePx <= 0) {
            return 0;
        }
        int spacer = availablePx - Math.max(0, contentWithoutSpacerPx) - Math.max(0, bottomPadPx);
        return Math.max(0, spacer);
    }

    public static String serialize(Map<String, Profile> profiles) {
        if (profiles == null || profiles.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, Profile> entry : profiles.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null) {
                continue;
            }
            if (out.length() > 0) {
                out.append('\n');
            }
            Profile profile = entry.getValue();
            out.append(escape(entry.getKey())).append('\t')
                    .append(escape(profile.customName)).append('\t')
                    .append(escape(normalizeIcon(profile.iconKey)));
        }
        return out.toString();
    }

    public static Map<String, Profile> parse(String data) {
        Map<String, Profile> profiles = new LinkedHashMap<>();
        if (data == null || data.isEmpty()) {
            return profiles;
        }
        String[] lines = data.split("\n");
        for (String line : lines) {
            if (line == null || line.isEmpty()) {
                continue;
            }
            String[] parts = line.split("\t", -1);
            if (parts.length < 1) {
                continue;
            }
            String key = unescape(parts[0]);
            if (key.isEmpty()) {
                continue;
            }
            String custom = parts.length > 1 ? unescape(parts[1]) : "";
            String icon = parts.length > 2 ? unescape(parts[2]) : ICON_DEFAULT;
            profiles.put(key, new Profile(custom, normalizeIcon(icon)));
        }
        return profiles;
    }

    public static List<SidebarRow> sidebarRows(List<AccountRef> accounts, Map<String, Profile> profiles, String activeMark) {
        if (accounts == null || accounts.isEmpty()) {
            return Collections.emptyList();
        }
        Map<String, Profile> safeProfiles = profiles != null ? profiles : Collections.<String, Profile>emptyMap();
        List<SidebarRow> rows = new ArrayList<>();
        for (int i = 0; i < accounts.size(); i++) {
            AccountRef account = accounts.get(i);
            if (account == null) {
                continue;
            }
            String key = accountKey(account.id, account.name, account.email);
            Profile profile = safeProfiles.get(key);
            String custom = profile != null ? profile.customName : null;
            String icon = profile != null ? profile.iconKey : ICON_DEFAULT;
            String title = displayName(custom, account.name, account.email);
            if (account.selected && activeMark != null && !activeMark.isEmpty()) {
                title = activeMark + " " + title;
            }
            rows.add(new SidebarRow(sectionId(i), key, title, normalizeIcon(icon), account.selected, account));
        }
        return rows;
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n");
    }

    private static String unescape(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' && i + 1 < value.length()) {
                char next = value.charAt(++i);
                if (next == 't') {
                    out.append('\t');
                } else if (next == 'n') {
                    out.append('\n');
                } else {
                    out.append(next);
                }
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    public static final class Profile {
        public final String customName;
        public final String iconKey;

        public Profile(String customName, String iconKey) {
            this.customName = customName != null ? customName : "";
            this.iconKey = normalizeIcon(iconKey);
        }
    }

    public static final class AccountRef {
        public final int id;
        public final String name;
        public final String email;
        public final boolean selected;

        public AccountRef(int id, String name, String email, boolean selected) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.selected = selected;
        }
    }

    public static final class SidebarRow {
        public final int sectionId;
        public final String accountKey;
        public final String title;
        public final String iconKey;
        public final boolean selected;
        public final AccountRef account;

        public SidebarRow(int sectionId, String accountKey, String title, String iconKey, boolean selected, AccountRef account) {
            this.sectionId = sectionId;
            this.accountKey = accountKey;
            this.title = title;
            this.iconKey = iconKey;
            this.selected = selected;
            this.account = account;
        }
    }
}
