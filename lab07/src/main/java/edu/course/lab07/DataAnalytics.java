package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class DataAnalytics {

    private DataAnalytics() {
    }

    /** 1. Фильтр по статусу. */
    public static List<Observation> filterByStatus(List<Observation> data, Status status) {
        return data.stream()
                .filter(o -> o.status() == status)
                .toList();
    }

    /** 2. Отсортированные нормализованные метки (trim + lower case, без пустых и повторов). */
    public static List<String> normalizedLabels(List<Observation> data) {
        return data.stream()
                .map(Observation::label)
                .filter(l -> l != null && !l.isBlank())
                .map(l -> l.trim().toLowerCase())
                .distinct()
                .sorted()
                .toList();
    }

    /** 3. Количество наблюдений по источнику (TreeMap — детерминированный порядок). */
    public static Map<String, Long> countBySource(List<Observation> data) {
        return data.stream()
                .collect(Collectors.groupingBy(
                        Observation::source,
                        TreeMap::new,
                        Collectors.counting()));
    }

    /** 4. Наблюдение с максимальным числом признаков. */
    public static Optional<Observation> findMaxByFeatureCount(List<Observation> data) {
        return data.stream()
                .max(Comparator.comparingInt(Observation::featureCount));
    }

    /** 5. Новый список: сначала по источнику (А-Я), затем по числу признаков (по убыванию). */
    public static List<Observation> sortedBySourceThenFeatures(List<Observation> data) {
        return data.stream()
                .sorted(Comparator.comparing(Observation::source)
                        .thenComparing(Observation::featureCount, Comparator.reverseOrder()))
                .toList();
    }

    /** Дополнительно: среднее число признаков по источникам. */
    public static Map<String, Double> averageFeaturesBySource(List<Observation> data) {
        return data.stream()
                .collect(Collectors.groupingBy(
                        Observation::source,
                        TreeMap::new,
                        Collectors.averagingInt(Observation::featureCount)));
    }
}