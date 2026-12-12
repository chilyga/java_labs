package edu.course.lab07;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class DataAnalyticsTest {

    private static final Observation A = new Observation(Status.RAW, "camera", " Cat ", 10);
    private static final Observation B = new Observation(Status.LABELED, "camera", "dog", 30);
    private static final Observation C = new Observation(Status.LABELED, "sensor", "cat", 20);
    private static final Observation D = new Observation(Status.VALIDATED, "api", "bird", 20);
    private static final Observation E = new Observation(Status.REJECTED, "sensor", "  ", 5);

    private static List<Observation> sample() {
        return new ArrayList<>(List.of(A, B, C, D, E));
    }

    // ---- пустой список ----
    @Test
    void emptyList() {
        List<Observation> empty = List.of();
        assertTrue(DataAnalytics.filterByStatus(empty, Status.RAW).isEmpty());
        assertTrue(DataAnalytics.normalizedLabels(empty).isEmpty());
        assertTrue(DataAnalytics.countBySource(empty).isEmpty());
        assertTrue(DataAnalytics.sortedBySourceThenFeatures(empty).isEmpty());
        assertTrue(DataAnalytics.averageFeaturesBySource(empty).isEmpty());
    }

    // ---- один элемент ----
    @Test
    void singleElement() {
        List<Observation> one = List.of(A);
        assertEquals(List.of(A), DataAnalytics.filterByStatus(one, Status.RAW));
        assertEquals(List.of("cat"), DataAnalytics.normalizedLabels(one));
        assertEquals(Map.of("camera", 1L), DataAnalytics.countBySource(one));
        assertEquals(Optional.of(A), DataAnalytics.findMaxByFeatureCount(one));
        assertEquals(List.of(A), DataAnalytics.sortedBySourceThenFeatures(one));
    }

    // ---- несколько статусов и групп ----
    @Test
    void filterByStatusReturnsOnlyMatching() {
        assertEquals(List.of(B, C), DataAnalytics.filterByStatus(sample(), Status.LABELED));
    }

    @Test
    void filterByStatusNoMatchesGivesEmptyList() {
        assertTrue(DataAnalytics.filterByStatus(List.of(A, B), Status.VALIDATED).isEmpty());
    }

    @Test
    void normalizedLabelsAreSortedDistinctAndNonBlank() {
        assertEquals(List.of("bird", "cat", "dog"), DataAnalytics.normalizedLabels(sample()));
    }

    @Test
    void countBySourceHasSeveralGroups() {
        Map<String, Long> result = DataAnalytics.countBySource(sample());
        assertEquals(Map.of("api", 1L, "camera", 2L, "sensor", 2L), result);
        assertEquals(List.of("api", "camera", "sensor"), List.copyOf(result.keySet()));
    }

    @Test
    void averageFeaturesBySource() {
        Map<String, Double> result = DataAnalytics.averageFeaturesBySource(sample());
        assertEquals(20.0, result.get("camera"));
        assertEquals(12.5, result.get("sensor"));
        assertEquals(20.0, result.get("api"));
    }

    // ---- Optional: оба случая ----
    @Test
    void maxPresent() {
        Optional<Observation> max = DataAnalytics.findMaxByFeatureCount(sample());
        assertTrue(max.isPresent());
        assertEquals(B, max.orElseThrow());
    }

    @Test
    void maxAbsentForEmptyList() {
        assertTrue(DataAnalytics.findMaxByFeatureCount(List.of()).isEmpty());
    }

    // ---- сортировка по двум ключам, в т.ч. равный основной ключ ----
    @Test
    void sortedBySourceThenFeaturesDesc() {
        // api; camera (30, 10); sensor (20, 5)
        assertEquals(List.of(D, B, A, C, E), DataAnalytics.sortedBySourceThenFeatures(sample()));
    }

    @Test
    void equalPrimaryKeyIsOrderedBySecondary() {
        Observation low = new Observation(Status.RAW, "x", "a", 1);
        Observation high = new Observation(Status.RAW, "x", "b", 9);
        assertEquals(List.of(high, low), DataAnalytics.sortedBySourceThenFeatures(List.of(low, high)));
    }

    // ---- входной список не изменяется ----
    @Test
    void inputListIsNotModified() {
        List<Observation> input = sample();
        List<Observation> copy = new ArrayList<>(input);

        DataAnalytics.filterByStatus(input, Status.RAW);
        DataAnalytics.normalizedLabels(input);
        DataAnalytics.countBySource(input);
        DataAnalytics.findMaxByFeatureCount(input);
        DataAnalytics.sortedBySourceThenFeatures(input);
        DataAnalytics.averageFeaturesBySource(input);

        assertEquals(copy, input);
    }
}