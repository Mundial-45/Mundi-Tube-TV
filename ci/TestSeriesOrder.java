import com.liskovsoft.smartyoutubetv2.common.series.SeriesOrder;
import java.util.Arrays;
import java.util.List;

public final class TestSeriesOrder {
    public static void main(String[] args) {
        List<String> sorted = Arrays.asList("past", "current", "watched", "next");
        assert SeriesOrder.next(sorted, "current", x -> x, "watched"::equals).equals("next");
        assert SeriesOrder.next(sorted, "next", x -> x, x -> false).isEmpty();
        assert SeriesOrder.next(sorted, "missing", x -> x, x -> false).isEmpty();
        assert SeriesOrder.next(sorted, "current", x -> x, x -> true).isEmpty();
        System.out.println("PASS: series advances only to an unwatched later episode");
    }
}
