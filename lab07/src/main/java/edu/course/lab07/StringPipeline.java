package edu.course.lab07;

import java.util.Comparator;
import java.util.List;

/**
 * Подготовительная часть: непустые строки в верхнем регистре,
 * сортировка по длине, затем по алфавиту.
 */
public final class StringPipeline {

    private StringPipeline() {
    }

    public static List<String> normalize(List<String> input) {
        return input.stream()
                .filter(s -> !s.isEmpty())
                .map(String::toUpperCase)
                .sorted(Comparator.comparingInt(String::length)
                        .thenComparing(Comparator.naturalOrder()))
                .toList();
    }
}