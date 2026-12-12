package edu.course.lab07;

/**
 * Минимальная профильная модель: наблюдение в датасете.
 */
public record Observation(Status status, String source, String label, int featureCount) {
}