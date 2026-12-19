package edu.course.lab08;

public final class DatasetPartAnalyzer {

    private DatasetPartAnalyzer() {
    }

    public static DatasetStatistics analyze(double[] values) {

        if (values == null || values.length == 0) {
            throw new IllegalArgumentException(
                    "Dataset part cannot be null or empty");
        }

        double sum = 0.0;

        for (double value : values) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException(
                        "Dataset contains an invalid number");
            }

            sum += value;

            if (!Double.isFinite(sum)) {
                throw new IllegalArgumentException(
                        "Dataset sum is outside the valid range");
            }
        }

        double average = sum / values.length;

        return new DatasetStatistics(sum, average);
    }
}
