package com.liskovsoft.smartyoutubetv2.common.series;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class EpisodeTitle {
    private static final String NUM = "([\\p{Nd}]{1,4})(?!\\p{Nd})";
    private static final Pattern CODE = Pattern.compile(
            "(?iu)\\bS" + NUM + "[ ._-]*E" + NUM);
    private static final Pattern SEASON = Pattern.compile(
            "(?iu)\\b(?:season|saison|temporada|sezon|الموسم)\\s*[:#.-]?\\s*" + NUM);
    private static final Pattern EPISODE = Pattern.compile(
            "(?iu)\\b(?:episode|episodio|épisode|capítulo|capitulo|bölüm|الحلقة)\\s*[:#.-]?\\s*" + NUM);

    public final String series;
    public final int season;
    public final int episode;

    private EpisodeTitle(String series, int season, int episode) {
        this.series = series;
        this.season = season;
        this.episode = episode;
    }

    public static EpisodeTitle suggest(String title) {
        if (title == null) return null;
        Matcher code = CODE.matcher(title);
        if (code.find()) return result(title, code.start(), code.group(1), code.group(2));
        Matcher episode = EPISODE.matcher(title);
        if (!episode.find()) return null;
        Matcher season = SEASON.matcher(title);
        boolean hasSeason = season.find();
        int end = hasSeason ? Math.min(season.start(), episode.start()) : episode.start();
        return result(title, end, hasSeason ? season.group(1) : "1", episode.group(1));
    }

    private static EpisodeTitle result(String title, int end, String season, String episode) {
        String series = title.substring(0, end).replaceAll("[\\s\\p{Punct}–—·]+$", "").trim();
        if (series.isEmpty()) return null;
        return new EpisodeTitle(series, Integer.parseInt(season), Integer.parseInt(episode));
    }
}
