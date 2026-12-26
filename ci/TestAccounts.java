import com.liskovsoft.smartyoutubetv2.common.misc.AccountProfiles;
import com.liskovsoft.smartyoutubetv2.common.misc.AccountProfiles.AccountRef;
import com.liskovsoft.smartyoutubetv2.common.misc.AccountProfiles.Profile;
import com.liskovsoft.smartyoutubetv2.common.misc.AccountProfiles.SidebarRow;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

class TestAccounts {
    public static void main(String[] args) {
        keysAndFallback();
        persistenceRoundTrip();
        sidebarMapping();
        sidebarClicks();
        bottomPin();
        System.out.println("PASS: custom account names, icons, persistence, sidebar mapping, clicks and bottom pin");
    }

    static void keysAndFallback() {
        assert "id:7".equals(AccountProfiles.accountKey(7, "Ana", "ana@example.com"));
        assert "email:ana@example.com".equals(AccountProfiles.accountKey(0, "Ana", "Ana@Example.com"));
        assert "name:ana".equals(AccountProfiles.accountKey(-1, "Ana", null));

        assert "Casa".equals(AccountProfiles.displayName("Casa", "Ana", "ana@example.com"));
        assert "Ana".equals(AccountProfiles.displayName("  ", "Ana", "ana@example.com"));
        assert "Ana".equals(AccountProfiles.displayName(null, "Ana", "ana@example.com"));
        assert "ana@example.com".equals(AccountProfiles.displayName(null, null, "ana@example.com"));
        assert AccountProfiles.ICON_DEFAULT.equals(AccountProfiles.normalizeIcon(null));
        assert AccountProfiles.ICON_DEFAULT.equals(AccountProfiles.normalizeIcon("unknown"));
        assert "family".equals(AccountProfiles.normalizeIcon("Family"));
        System.out.println("PASS: account keys and fallback to the original name");
    }

    static void persistenceRoundTrip() {
        Map<String, Profile> stored = new LinkedHashMap<>();
        stored.put("id:1", new Profile("Salón", "tv"));
        stored.put("id:2", new Profile("", "kids"));
        String data = AccountProfiles.serialize(stored);
        Map<String, Profile> restored = AccountProfiles.parse(data);
        assert restored.size() == 2;
        assert "Salón".equals(restored.get("id:1").customName);
        assert "tv".equals(restored.get("id:1").iconKey);
        assert "".equals(restored.get("id:2").customName);
        assert "kids".equals(restored.get("id:2").iconKey);

        Map<String, Profile> escaped = new LinkedHashMap<>();
        escaped.put("name:a\tb", new Profile("Uno\nDos", "star"));
        Map<String, Profile> round = AccountProfiles.parse(AccountProfiles.serialize(escaped));
        assert "Uno\nDos".equals(round.get("name:a\tb").customName);
        assert AccountProfiles.parse(null).isEmpty();
        assert AccountProfiles.parse("").isEmpty();
        System.out.println("PASS: custom name and icon persistence");
    }

    static void sidebarMapping() {
        assert AccountProfiles.sidebarRows(null, null, "●").isEmpty();
        assert AccountProfiles.sidebarRows(Collections.<AccountRef>emptyList(), null, "●").isEmpty();

        Map<String, Profile> profiles = new LinkedHashMap<>();
        profiles.put("id:1", new Profile("Mamá", "family"));
        List<AccountRef> accounts = Arrays.asList(
                new AccountRef(1, "Ana", "ana@example.com", true),
                new AccountRef(2, "Luis", "luis@example.com", false)
        );
        List<SidebarRow> rows = AccountProfiles.sidebarRows(accounts, profiles, "●");
        assert rows.size() == 2;
        assert rows.get(0).sectionId == AccountProfiles.sectionId(0);
        assert rows.get(1).sectionId == AccountProfiles.sectionId(1);
        assert AccountProfiles.isAccountSection(rows.get(0).sectionId);
        assert AccountProfiles.isAccountSection(rows.get(1).sectionId);
        assert !AccountProfiles.isAccountSection(12);
        assert "● Mamá".equals(rows.get(0).title);
        assert "family".equals(rows.get(0).iconKey);
        assert rows.get(0).selected;
        assert "Luis".equals(rows.get(1).title);
        assert AccountProfiles.ICON_DEFAULT.equals(rows.get(1).iconKey);
        assert !rows.get(1).selected;
        System.out.println("PASS: sidebar lists one row per account with custom labels");
    }

    static void sidebarClicks() {
        assert AccountProfiles.sidebarClick(null) == AccountProfiles.CLICK_IGNORE;
        assert AccountProfiles.sidebarClick(false, false) == AccountProfiles.CLICK_IGNORE;
        assert AccountProfiles.sidebarClick(true, true) == AccountProfiles.CLICK_IGNORE;
        assert AccountProfiles.sidebarClick(true, false) == AccountProfiles.CLICK_SWITCH;

        AccountRef active = new AccountRef(1, "Ana", "ana@example.com", true);
        AccountRef other = new AccountRef(2, "Luis", "luis@example.com", false);
        SidebarRow activeRow = new SidebarRow(AccountProfiles.sectionId(0), "id:1", "● Ana", "default", true, active);
        SidebarRow otherRow = new SidebarRow(AccountProfiles.sectionId(1), "id:2", "Luis", "tv", false, other);
        SidebarRow missing = new SidebarRow(AccountProfiles.sectionId(2), "id:3", "Sin cuenta", "default", false, null);

        assert AccountProfiles.sidebarClick(activeRow) == AccountProfiles.CLICK_IGNORE;
        assert AccountProfiles.sidebarClick(otherRow) == AccountProfiles.CLICK_SWITCH;
        assert AccountProfiles.sidebarClick(missing) == AccountProfiles.CLICK_IGNORE;
        assert AccountProfiles.isAccountSection(activeRow.sectionId);
        assert AccountProfiles.isSpacerSection(AccountProfiles.SPACER_SECTION_ID);
        assert AccountProfiles.isAccountChromeSection(AccountProfiles.SPACER_SECTION_ID);
        assert !AccountProfiles.isAccountSection(AccountProfiles.SPACER_SECTION_ID);
        System.out.println("PASS: clicking the active sidebar account is ignored and another account switches");
    }

    static void bottomPin() {
        assert AccountProfiles.bottomPinSpacerPx(800, 400, 16) == 384;
        assert AccountProfiles.bottomPinSpacerPx(800, 800, 16) == 0;
        assert AccountProfiles.bottomPinSpacerPx(800, 900, 16) == 0;
        assert AccountProfiles.bottomPinSpacerPx(0, 100, 16) == 0;
        assert AccountProfiles.bottomPinSpacerPx(500, 0, 24) == 476;
        System.out.println("PASS: account rows receive a bottom spacer only when the sidebar has free space");
    }
}
