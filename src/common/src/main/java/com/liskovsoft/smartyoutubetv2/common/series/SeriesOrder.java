package com.liskovsoft.smartyoutubetv2.common.series;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public final class SeriesOrder {
    private SeriesOrder() {}

    public static <T> String next(List<T> ordered, String completed, Function<T, String> id,
                                  Predicate<T> watched) {
        boolean found = false;
        for (T item : ordered) {
            String candidate = id.apply(item);
            if (found && !watched.test(item)) return candidate;
            if (completed.equals(candidate)) found = true;
        }
        return "";
    }
}
