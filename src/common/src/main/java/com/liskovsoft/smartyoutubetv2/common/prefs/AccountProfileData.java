package com.liskovsoft.smartyoutubetv2.common.prefs;

import android.annotation.SuppressLint;
import android.content.Context;

import com.liskovsoft.mediaserviceinterfaces.oauth.Account;
import com.liskovsoft.smartyoutubetv2.common.R;
import com.liskovsoft.smartyoutubetv2.common.misc.AccountProfiles;
import com.liskovsoft.smartyoutubetv2.common.misc.AccountProfiles.Profile;

import java.util.LinkedHashMap;
import java.util.Map;

public class AccountProfileData {
    private static final String DATA_KEY = "mundi_account_profiles";
    @SuppressLint("StaticFieldLeak")
    private static AccountProfileData sInstance;
    private final AppPrefs mPrefs;
    private final Map<String, Profile> mProfiles = new LinkedHashMap<>();

    private AccountProfileData(Context context) {
        mPrefs = AppPrefs.instance(context);
        restore();
    }

    public static AccountProfileData instance(Context context) {
        if (sInstance == null) {
            sInstance = new AccountProfileData(context.getApplicationContext());
        }
        return sInstance;
    }

    public String displayName(Account account) {
        if (account == null) {
            return "";
        }
        Profile profile = mProfiles.get(keyOf(account));
        String custom = profile != null ? profile.customName : null;
        return AccountProfiles.displayName(custom, account.getName(), account.getEmail());
    }

    public String iconKey(Account account) {
        if (account == null) {
            return AccountProfiles.ICON_DEFAULT;
        }
        Profile profile = mProfiles.get(keyOf(account));
        return AccountProfiles.normalizeIcon(profile != null ? profile.iconKey : null);
    }

    public int iconResId(Account account) {
        return iconResId(iconKey(account));
    }

    public static int iconResId(String iconKey) {
        switch (AccountProfiles.normalizeIcon(iconKey)) {
            case "family":
                return R.drawable.mundi_account_family;
            case "kids":
                return R.drawable.mundi_account_kids;
            case "star":
                return R.drawable.mundi_account_star;
            case "music":
                return R.drawable.mundi_account_music;
            case "cinema":
                return R.drawable.mundi_account_cinema;
            case "sports":
                return R.drawable.mundi_account_sports;
            case "gaming":
                return R.drawable.mundi_account_gaming;
            case "tv":
                return R.drawable.mundi_account_tv;
            case "heart":
                return R.drawable.mundi_account_heart;
            case "home":
                return R.drawable.mundi_account_home;
            case "smiley":
                return R.drawable.mundi_account_smiley;
            case "default":
            default:
                return R.drawable.mundi_account_default;
        }
    }

    public void setCustomName(Account account, String customName) {
        if (account == null) {
            return;
        }
        String key = keyOf(account);
        Profile current = mProfiles.get(key);
        String icon = current != null ? current.iconKey : AccountProfiles.ICON_DEFAULT;
        String name = customName != null ? customName.trim() : "";
        if (name.isEmpty() && AccountProfiles.ICON_DEFAULT.equals(icon)) {
            mProfiles.remove(key);
        } else {
            mProfiles.put(key, new Profile(name, icon));
        }
        persist();
    }

    public void resetCustomName(Account account) {
        setCustomName(account, "");
    }

    public void setIconKey(Account account, String iconKey) {
        if (account == null) {
            return;
        }
        String key = keyOf(account);
        Profile current = mProfiles.get(key);
        String name = current != null ? current.customName : "";
        String icon = AccountProfiles.normalizeIcon(iconKey);
        if ((name == null || name.isEmpty()) && AccountProfiles.ICON_DEFAULT.equals(icon)) {
            mProfiles.remove(key);
        } else {
            mProfiles.put(key, new Profile(name, icon));
        }
        persist();
    }

    public Map<String, Profile> snapshot() {
        return new LinkedHashMap<>(mProfiles);
    }

    public static String keyOf(Account account) {
        return AccountProfiles.accountKey(account.getId(), account.getName(), account.getEmail());
    }

    private void persist() {
        mPrefs.setData(DATA_KEY, AccountProfiles.serialize(mProfiles));
    }

    private void restore() {
        mProfiles.clear();
        mProfiles.putAll(AccountProfiles.parse(mPrefs.getData(DATA_KEY)));
    }
}
