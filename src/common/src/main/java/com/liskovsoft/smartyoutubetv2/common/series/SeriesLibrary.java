package com.liskovsoft.smartyoutubetv2.common.series;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.liskovsoft.smartyoutubetv2.common.R;
import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.PlaybackPresenter;

import com.liskovsoft.smartyoutubetv2.common.misc.IntroSkip;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SeriesLibrary {
    private static final String STORE = "mundi_series_v1";
    private static final String EPISODE = "episode:";
    private static final String HIDE_WATCHED = "hide_watched";
    private static final Comparator<Episode> ORDER = Comparator
            .comparingInt((Episode episode) -> episode.season)
            .thenComparingInt(episode -> episode.number)
            .thenComparing(episode -> episode.title)
            .thenComparing(episode -> episode.id);

    private final Activity host;
    private final SharedPreferences store;

    private SeriesLibrary(Activity host) {
        this.host = host;
        store = host.getSharedPreferences(STORE, Context.MODE_PRIVATE);
    }

    private static String introKey(String series) {
        return "intro:" + series.trim().toLowerCase(Locale.ROOT);
    }

    private static String resumeKey(String series) {
        return "resume:" + series.trim().toLowerCase(Locale.ROOT);
    }

    /** Remembers the episode the user opened last, so "Continue" returns to it at its saved position. */
    public static void remember(Context context, String videoId) {
        if (context == null || videoId == null) return;
        SharedPreferences store = context.getSharedPreferences(STORE, Context.MODE_PRIVATE);
        try {
            String series = new JSONObject(store.getString(EPISODE + videoId, "")).getString("series");
            store.edit().putString(resumeKey(series), videoId).apply();
        } catch (JSONException ignored) {
            // Not a series episode
        }
    }

    private static String outroKey(String series) {
        return "outro:" + series.trim().toLowerCase(Locale.ROOT);
    }

    public static int outroSeconds(Context context, String videoId) {
        if (context == null || videoId == null) return 0;
        SharedPreferences store = context.getSharedPreferences(STORE, Context.MODE_PRIVATE);
        try {
            String series = new JSONObject(store.getString(EPISODE + videoId, "")).getString("series");
            return Math.max(0, store.getInt(outroKey(series), 0));
        } catch (JSONException ignored) {
            return 0;
        }
    }

    public static int introSeconds(Context context, String videoId) {
        int fallback = IntroSkip.configuredSeconds(context);
        if (context == null || videoId == null) return fallback;
        SharedPreferences store = context.getSharedPreferences(STORE, Context.MODE_PRIVATE);
        try {
            String series = new JSONObject(store.getString(EPISODE + videoId, "")).getString("series");
            int override = store.getInt(introKey(series), -1);
            return override >= 0 ? override : fallback;
        } catch (JSONException ignored) {
            return fallback;
        }
    }

    private void configureIntro(String series) {
        String key = introKey(series);
        IntroSkip.choose(host, host.getString(R.string.mundi_intro_auto) + " · " + series,
                store.getInt(key, -1), true, seconds -> {
                    SharedPreferences.Editor edit = store.edit();
                    if (seconds < 0) edit.remove(key);
                    else edit.putInt(key, seconds);
                    edit.apply();
                    showEpisodes(series);
                });
    }

    private void configureOutro(String series) {
        String key = outroKey(series);
        IntroSkip.choose(host, host.getString(R.string.mundi_skip_end) + " · " + series,
                store.getInt(key, 0), false, true, seconds -> {
                    SharedPreferences.Editor edit = store.edit();
                    if (seconds <= 0) edit.remove(key);
                    else edit.putInt(key, seconds);
                    edit.apply();
                    showEpisodes(series);
                });
    }

    private static Activity activity(Context context) {
        while (context instanceof ContextWrapper && !(context instanceof Activity)) {
            context = ((ContextWrapper) context).getBaseContext();
        }
        if (!(context instanceof Activity)) return null;
        Activity host = (Activity) context;
        return host.isFinishing() || host.isDestroyed() ? null : host;
    }

    public static void open(Context context) {
        Activity host = activity(context);
        if (host != null) new SeriesLibrary(host).showSeries();
    }

    public static List<String> names(Context context) {
        Activity host = activity(context);
        return host == null ? new ArrayList<>() : new ArrayList<>(new SeriesLibrary(host).groups().keySet());
    }

    /** One card per series, using the thumbnail of its first episode. */
    public static List<Video> cards(Context context) {
        List<Video> cards = new ArrayList<>();
        Activity host = activity(context);
        if (host == null) return cards;
        for (Map.Entry<String, List<Episode>> entry : new SeriesLibrary(host).groups().entrySet()) {
            List<Episode> episodes = entry.getValue();
            if (episodes.isEmpty()) continue;
            Episode first = episodes.get(0);
            Video card = new Video();
            card.title = entry.getKey();
            card.description = host.getString(R.string.mundi_series_count, episodes.size());
            card.videoId = first.id;
            card.cardImageUrl = "https://i.ytimg.com/vi/" + first.id + "/hqdefault.jpg";
            card.mundiSeries = entry.getKey();
            cards.add(card);
        }
        return cards;
    }

    /** Long press on a series card: continue it or remove the whole series. */
    public static void showSeriesMenu(Context context, String series, Runnable changed) {
        Activity host = activity(context);
        if (host != null) new SeriesLibrary(host).seriesActions(series, changed);
    }

    private void seriesActions(String series, Runnable changed) {
        List<Episode> episodes = groups().get(series);
        if (episodes == null || episodes.isEmpty()) return;
        final Episode target = pickEpisode(episodes, store.getString(resumeKey(series), null));
        String[] actions = {host.getString(R.string.mundi_series_continue), host.getString(R.string.mundi_series_delete_all)};
        new AlertDialog.Builder(host).setTitle(series).setItems(actions, (dialog, choice) -> {
            if (choice == 0) {
                play(target);
            } else {
                new AlertDialog.Builder(host).setMessage(R.string.mundi_series_delete_confirm)
                        .setPositiveButton(android.R.string.ok, (confirmation, which) -> {
                            deleteSeries(series);
                            if (changed != null) changed.run();
                        }).setNegativeButton(android.R.string.cancel, null).show();
            }
        }).setNegativeButton(android.R.string.cancel, null).show();
    }

    /** The episode last opened if it is still unwatched, else the first unwatched one, else the first. */
    private static Episode pickEpisode(List<Episode> episodes, String resumeId) {
        for (Episode item : episodes) {
            if (item.id.equals(resumeId) && !item.watched) return item;
        }
        for (Episode item : episodes) {
            if (!item.watched) return item;
        }
        return episodes.get(0);
    }

    private void deleteSeries(String series) {
        SharedPreferences.Editor edit = store.edit();
        for (Map.Entry<String, ?> entry : store.getAll().entrySet()) {
            if (!entry.getKey().startsWith(EPISODE) || !(entry.getValue() instanceof String)) continue;
            Episode item = read(entry.getKey().substring(EPISODE.length()), (String) entry.getValue());
            if (item != null && series.equals(item.series)) edit.remove(entry.getKey());
        }
        edit.remove(introKey(series));
        edit.remove(outroKey(series));
        edit.remove(resumeKey(series));
        edit.apply();
    }

    public static void openSeries(Context context, String series) {
        Activity host = activity(context);
        if (host != null) new SeriesLibrary(host).showEpisodes(series);
    }

    public static void add(Context context, Video video) {
        Activity host = activity(context);
        if (host != null && video != null && video.videoId != null) {
            new SeriesLibrary(host).edit(video.videoId, video.getTitle());
        }
    }

    private void edit(String id, String title) {
        Episode existing = read(id, store.getString(EPISODE + id, ""));
        EpisodeTitle hint = EpisodeTitle.suggest(title);
        LinearLayout form = new LinearLayout(host);
        form.setOrientation(LinearLayout.VERTICAL);
        int inset = Math.round(24 * host.getResources().getDisplayMetrics().density);
        form.setPadding(inset, 0, inset, 0);
        EditText name = field(form, R.string.mundi_series_name, false,
                existing != null ? existing.series : hint != null ? hint.series : "");
        EditText season = field(form, R.string.mundi_series_season, true,
                String.valueOf(existing != null ? existing.season : hint != null ? hint.season : 1));
        EditText number = field(form, R.string.mundi_series_episode, true,
                existing != null ? String.valueOf(existing.number) : hint != null ? String.valueOf(hint.episode) : "");
        AlertDialog dialog = new AlertDialog.Builder(host).setTitle(R.string.mundi_series_save)
                .setView(form).setPositiveButton(android.R.string.ok, null)
                .setNegativeButton(android.R.string.cancel, null).create();
        dialog.show();
        android.widget.Button accept = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        number.setId(android.view.View.generateViewId());
        accept.setId(android.view.View.generateViewId());
        number.setNextFocusDownId(accept.getId());
        accept.setNextFocusUpId(number.getId());
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setNextFocusUpId(number.getId());
        accept.setFocusableInTouchMode(true);
        accept.requestFocus();
        accept.setOnClickListener(view -> {
            String series = name.getText().toString().trim();
            int s = parseNumber(season.getText().toString());
            int n = parseNumber(number.getText().toString());
            if (series.isEmpty() || s < 0 || n < 0) {
                Toast.makeText(host, R.string.mundi_series_invalid, Toast.LENGTH_SHORT).show();
                return;
            }
            write(new Episode(id, title == null ? id : title, series, s, n, existing != null && existing.watched));
            dialog.dismiss();
        });
    }

    /** Saves every playable item of a playlist as one series. Numbers follow the playlist order unless the title has them. */
    public static void addPlaylist(Context context, String suggestedName, List<String[]> items) {
        Activity host = activity(context);
        if (host == null || items == null || items.isEmpty()) return;
        LinearLayout form = new LinearLayout(host);
        form.setOrientation(LinearLayout.VERTICAL);
        int inset = Math.round(24 * host.getResources().getDisplayMetrics().density);
        form.setPadding(inset, 0, inset, 0);
        EditText name = new SeriesLibrary(host).field(form, R.string.mundi_series_name, false,
                suggestedName == null ? "" : suggestedName);
        AlertDialog dialog = new AlertDialog.Builder(host).setTitle(R.string.mundi_series_save)
                .setView(form).setPositiveButton(android.R.string.ok, null)
                .setNegativeButton(android.R.string.cancel, null).create();
        dialog.show();
        android.widget.Button accept = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        accept.setFocusableInTouchMode(true);
        accept.requestFocus();
        accept.setOnClickListener(view -> {
            String series = name.getText().toString().trim();
            if (series.isEmpty()) {
                Toast.makeText(host, R.string.mundi_series_invalid, Toast.LENGTH_SHORT).show();
                return;
            }
            SeriesLibrary library = new SeriesLibrary(host);
            List<String[]> ordered = orderPlaylist(items);
            for (int index = 0; index < ordered.size(); index++) {
                String[] item = ordered.get(index);
                EpisodeTitle hint = EpisodeTitle.suggest(item[1]);
                int season = hint != null ? hint.season : 1;
                int episode = hint != null ? hint.episode : index + 1;
                library.write(new Episode(item[0], item[1], series, season, episode, false));
            }
            Toast.makeText(host, String.valueOf(items.size()), Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
    }

    private static final Pattern TITLE_NUMBER = Pattern.compile("(\\p{Nd}{1,4})(?!\\p{Nd})");

    /**
     * Keeps the playlist order unless every title carries a number; then the titles decide.
     * Season and episode come from EpisodeTitle when it recognises them, otherwise the first number in the title.
     */
    static List<String[]> orderPlaylist(List<String[]> items) {
        List<String[]> result = new ArrayList<>(items);
        List<Integer> keys = new ArrayList<>();
        for (String[] item : items) {
            EpisodeTitle hint = EpisodeTitle.suggest(item[1]);
            if (hint != null) {
                keys.add(hint.season * 100000 + hint.episode);
                continue;
            }
            Matcher number = TITLE_NUMBER.matcher(item[1] == null ? "" : item[1]);
            if (!number.find()) return result; // one title without a number: keep the playlist order
            keys.add(Integer.parseInt(number.group(1)));
        }
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) order.add(i);
        order.sort((a, b) -> {
            int byKey = Integer.compare(keys.get(a), keys.get(b));
            return byKey != 0 ? byKey : Integer.compare(a, b);
        });
        result.clear();
        for (int index : order) result.add(items.get(index));
        return result;
    }

    private EditText field(LinearLayout form, int hint, boolean numeric, String value) {
        EditText field = new EditText(host);
        field.setSingleLine(true);
        field.setHint(hint);
        field.setInputType(numeric ? InputType.TYPE_CLASS_NUMBER : InputType.TYPE_CLASS_TEXT);
        field.setText(value);
        form.addView(field);
        return field;
    }

    private static int parseNumber(String text) {
        try {
            int value = Integer.parseInt(text.trim());
            return value >= 0 && value <= 9999 ? value : -1;
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    private Map<String, List<Episode>> groups() {
        Map<String, List<Episode>> groups = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Map.Entry<String, ?> entry : store.getAll().entrySet()) {
            if (!entry.getKey().startsWith(EPISODE) || !(entry.getValue() instanceof String)) continue;
            Episode episode = read(entry.getKey().substring(EPISODE.length()), (String) entry.getValue());
            if (episode != null) groups.computeIfAbsent(episode.series, key -> new ArrayList<>()).add(episode);
        }
        groups.values().forEach(items -> items.sort(ORDER));
        return groups;
    }

    private void showSeries() {
        Map<String, List<Episode>> groups = groups();
        AlertDialog.Builder dialog = new AlertDialog.Builder(host).setTitle(R.string.mundi_series_title)
                .setNegativeButton(android.R.string.cancel, null);
        if (groups.isEmpty()) {
            dialog.setMessage(R.string.mundi_series_empty).show();
            return;
        }
        String[] names = groups.keySet().toArray(new String[0]);
        dialog.setItems(names, (view, item) -> showEpisodes(names[item])).show();
    }

    private void showEpisodes(String series) {
        List<Episode> episodes = groups().get(series);
        if (episodes == null) { showSeries(); return; }
        boolean hide = store.getBoolean(HIDE_WATCHED, false);
        List<Episode> shown = new ArrayList<>();
        Episode next = null;
        for (Episode item : episodes) {
            if (!item.watched && next == null) next = item;
            if (!hide || !item.watched) shown.add(item);
        }
        Episode nextEpisode = next;
        String[] rows = new String[shown.size() + 2];
        rows[0] = host.getString(R.string.mundi_intro_auto);
        rows[1] = host.getString(R.string.mundi_skip_end);
        for (int i = 0; i < shown.size(); i++) {
            Episode item = shown.get(i);
            rows[i + 2] = String.format(Locale.ROOT, "%sS%02d E%02d · %s",
                    item.watched ? "✓ " : "", item.season, item.number, item.title);
        }
        AlertDialog.Builder dialog = new AlertDialog.Builder(host).setTitle(series)
                .setItems(rows, (view, item) -> {
                    if (item == 0) configureIntro(series);
                    else if (item == 1) configureOutro(series);
                    else showEpisode(shown.get(item - 2));
                })
                .setNeutralButton(hide ? R.string.mundi_series_show : R.string.mundi_series_hide, (view, which) -> {
                    store.edit().putBoolean(HIDE_WATCHED, !hide).apply();
                    showEpisodes(series);
                })
                .setNegativeButton(android.R.string.cancel, (view, which) -> showSeries());
        if (nextEpisode != null) {
            dialog.setPositiveButton(R.string.mundi_series_continue, (view, which) -> play(nextEpisode));
        }
        dialog.show();
    }

    /** Swaps an episode with its neighbour in the series order by exchanging their season and number slots. */
    private void move(Episode item, int offset) {
        List<Episode> ordered = new ArrayList<>(groups().get(item.series));
        int from = -1;
        for (int index = 0; index < ordered.size(); index++) {
            if (ordered.get(index).id.equals(item.id)) from = index;
        }
        int to = from + offset;
        if (from < 0 || to < 0 || to >= ordered.size()) return;
        int count = ordered.size();
        int[] season = new int[count];
        int[] number = new int[count];
        for (int index = 0; index < count; index++) {
            season[index] = ordered.get(index).season;
            number[index] = ordered.get(index).number;
            // Equal slots would make the order fall back to the title, so push them apart first.
            if (index > 0 && season[index] == season[index - 1] && number[index] <= number[index - 1]) {
                number[index] = number[index - 1] + 1;
            }
        }
        Episode moved = ordered.remove(from);
        ordered.add(to, moved);
        for (int index = 0; index < count; index++) {
            Episode episode = ordered.get(index);
            write(new Episode(episode.id, episode.title, episode.series, season[index], number[index], episode.watched));
        }
        showEpisodes(item.series);
    }

    private void showEpisode(Episode item) {
        String[] actions = {
                host.getString(R.string.play_video),
                host.getString(item.watched ? R.string.mundi_series_unwatched : R.string.mundi_series_watched),
                host.getString(R.string.mundi_series_edit),
                host.getString(R.string.mundi_series_up),
                host.getString(R.string.mundi_series_down),
                host.getString(R.string.mundi_series_remove)
        };
        new AlertDialog.Builder(host).setTitle(item.title).setItems(actions, (view, choice) -> {
            if (choice == 0) play(item);
            else if (choice == 1) {
                item.watched = !item.watched;
                write(item);
                showEpisodes(item.series);
            } else if (choice == 2) edit(item.id, item.title);
            else if (choice == 3) move(item, -1);
            else if (choice == 4) move(item, 1);
            else new AlertDialog.Builder(host).setMessage(R.string.mundi_series_remove)
                    .setPositiveButton(android.R.string.ok, (confirmation, which) -> {
                        store.edit().remove(EPISODE + item.id).apply();
                        showEpisodes(item.series);
                    }).setNegativeButton(android.R.string.cancel, null).show();
        }).setNegativeButton(android.R.string.cancel, (view, choice) -> showEpisodes(item.series)).show();
    }

    private static String seriesPlaybackId;
    private static boolean naturalEnd;

    public static void onVideoOpened(String id) {
        if (!java.util.Objects.equals(seriesPlaybackId, id)) seriesPlaybackId = null;
    }

    public static void withNaturalEnd(Runnable event) {
        boolean previous = naturalEnd;
        naturalEnd = true;
        try {
            event.run();
        } finally {
            naturalEnd = previous;
        }
    }

    /** Null leaves ordinary playback alone. Empty means this series is finished. */
    public static String finishPlayback(Context context, String id) {
        if (!naturalEnd || context == null || id == null || !id.equals(seriesPlaybackId)) return null;
        Activity host = activity(context);
        if (host == null) return null;
        SeriesLibrary library = new SeriesLibrary(host);
        SeriesLibrary.Episode current = library.read(id, library.store.getString(EPISODE + id, ""));
        if (current == null) {
            seriesPlaybackId = null;
            return null;
        }
        current.watched = true;
        library.write(current);
        List<Episode> ordered = library.groups().get(current.series);
        String next = ordered == null ? "" : SeriesOrder.next(ordered, id, item -> item.id, item -> item.watched);
        seriesPlaybackId = next.isEmpty() ? null : next;
        return next;
    }

    private void play(Episode item) {
        seriesPlaybackId = item.id;
        PlaybackPresenter.instance(host).openVideo(item.id);
    }

    private Episode read(String id, String payload) {
        try {
            JSONObject data = new JSONObject(payload);
            return new Episode(id, data.getString("title"), data.getString("series"),
                    data.getInt("season"), data.getInt("number"), data.optBoolean("watched"));
        } catch (JSONException ignored) {
            return null;
        }
    }

    private void write(Episode item) {
        try {
            JSONObject data = new JSONObject().put("title", item.title).put("series", item.series)
                    .put("season", item.season).put("number", item.number).put("watched", item.watched);
            store.edit().putString(EPISODE + item.id, data.toString()).apply();
        } catch (JSONException failure) {
            Toast.makeText(host, R.string.mundi_series_invalid, Toast.LENGTH_SHORT).show();
        }
    }

    private static final class Episode {
        final String id, title, series;
        final int season, number;
        boolean watched;

        Episode(String id, String title, String series, int season, int number, boolean watched) {
            this.id = id;
            this.title = title;
            this.series = series;
            this.season = season;
            this.number = number;
            this.watched = watched;
        }
    }
}
