import com.liskovsoft.smartyoutubetv2.common.series.EpisodeTitle;

public final class TestEpisodeTitle {
    private static void expect(String title, String series, int season, int episode) {
        EpisodeTitle hint = EpisodeTitle.suggest(title);
        if (hint == null || !series.equals(hint.series) || hint.season != season || hint.episode != episode) {
            throw new AssertionError(title);
        }
    }

    public static void main(String[] args) {
        expect("Serie Azul S02E10", "Serie Azul", 2, 10);
        expect("Serie Azul — Temporada 3, Capítulo 12", "Serie Azul", 3, 12);
        expect("La série · Saison 2 Épisode 7", "La série", 2, 7);
        expect("Show Episode 10", "Show", 1, 10);
        expect("Bir dizi: Bölüm 5", "Bir dizi", 1, 5);
        expect("مسلسل البحر الموسم ٢ الحلقة ١٠", "مسلسل البحر", 2, 10);
        assert EpisodeTitle.suggest("A playlist with 25 videos") == null;
        assert EpisodeTitle.suggest("Episode 3") == null;
        assert EpisodeTitle.suggest("Show Episode 12345") == null;
        System.out.println("PASS: episode patterns in five languages and rejection of ambiguous titles");
    }
}
