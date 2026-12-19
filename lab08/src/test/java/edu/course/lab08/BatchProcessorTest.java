package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class BatchProcessorTest {

    private final BatchProcessor<Integer, Integer> processor =
            new BatchProcessor<>();

    // Проверка последовательной обработки.
    @Test
    void processesSequentially() {

        List<Integer> inputs = List.of(1, 2, 3);

        List<TaskResult<Integer>> results =
                processor.processSequentially(inputs, value -> value * 10);

        assertEquals(3, results.size());

        assertEquals(10, results.get(0).value());
        assertEquals(20, results.get(1).value());
        assertEquals(30, results.get(2).value());

        assertEquals(0, results.get(0).index());
        assertEquals(1, results.get(1).index());
        assertEquals(2, results.get(2).index());
    }

    // Проверка пустого набора.
    @Test
    void handlesEmptyInput() throws InterruptedException {

        assertTrue(
                processor.processSequentially(
                        List.of(), value -> value
                ).isEmpty()
        );

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            assertTrue(
                    processor.processConcurrently(
                            List.of(), value -> value, executor
                    ).isEmpty()
            );
        } finally {
            executor.shutdown();
        }
    }

    // Ошибка одной задачи не уничтожает остальные результаты.
    @Test
    void preservesSuccessfulResultsAfterFailure() {

        List<Integer> inputs = List.of(10, 0, 20);

        List<TaskResult<Integer>> results =
                processor.processSequentially(inputs, value -> {
                    if (value == 0) {
                        throw new IllegalArgumentException("Invalid value");
                    }

                    return 100 / value;
                });

        assertTrue(results.get(0).isSuccess());
        assertFalse(results.get(1).isSuccess());
        assertTrue(results.get(2).isSuccess());

        assertEquals(10, results.get(0).value());
        assertInstanceOf(
                IllegalArgumentException.class,
                results.get(1).error()
        );
        assertEquals(5, results.get(2).value());
    }

    // Проверка, что входной список не изменяется.
    @Test
    void doesNotModifyInput() {

        List<Integer> inputs = new ArrayList<>(List.of(1, 2, 3));
        List<Integer> original = new ArrayList<>(inputs);

        processor.processSequentially(inputs, value -> value * 2);

        assertEquals(original, inputs);
    }

    // Проверка сохранения порядка при разном времени завершения.
    @Test
    void preservesOrderWhenTasksFinishAtDifferentTimes()
            throws InterruptedException {

        CountDownLatch anotherTaskFinished = new CountDownLatch(1);

        ExecutorService executor = new ThreadPoolExecutor(
                2, 2,
                0L,
                TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>()
        ) {
            @Override
            protected void afterExecute(Runnable task, Throwable error) {
                super.afterExecute(task, error);
                anotherTaskFinished.countDown();
            }
        };

        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(
                            List.of(1, 2),
                            value -> {
                                if (value == 1 &&
                                        !anotherTaskFinished.await(
                                                3, TimeUnit.SECONDS)) {
                                    throw new IllegalStateException(
                                            "Second task did not finish");
                                }

                                return value * 10;
                            },
                            executor
                    );

            assertEquals(10, results.get(0).value());
            assertEquals(20, results.get(1).value());

            assertEquals(0, results.get(0).index());
            assertEquals(1, results.get(1).index());

        } finally {
            executor.shutdown();
        }
    }

    // BatchProcessor не должен самостоятельно завершать executor.
    @Test
    void doesNotShutdownExecutor() throws InterruptedException {

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            processor.processConcurrently(
                    List.of(1, 2, 3),
                    value -> value * 2,
                    executor
            );

            assertFalse(executor.isShutdown());

        } finally {
            executor.shutdown();
        }

        assertTrue(executor.isShutdown());
    }

    // Подготовительная часть: Callable, Future и фиксированный executor.
    @Test
    void preparationCallableTasksReturnExpectedValues() throws Exception {

        ExecutorService executor = Executors.newFixedThreadPool(2);

        List<Integer> results = new ArrayList<>();
        List<Future<Integer>> futures = new ArrayList<>();

        try {
            List<Callable<Integer>> tasks = List.of(
                    () -> 10,
                    () -> 20,
                    () -> 30
            );

            for (Callable<Integer> task : tasks) {
                futures.add(executor.submit(task));
            }

            for (Future<Integer> future : futures) {
                results.add(future.get());
            }

        } finally {
            executor.shutdown();
        }

        assertEquals(List.of(10, 20, 30), results);
        assertTrue(executor.isShutdown());
    }

    // Проверка обработки частей числового набора данных.
    @Test
    void analyzesDatasetPartsConcurrently() throws InterruptedException {

        List<double[]> dataset = List.of(
                new double[]{1.0, 2.0, 3.0},
                new double[]{4.0, 6.0},
                new double[]{}
        );

        BatchProcessor<double[], DatasetStatistics> datasetProcessor =
                new BatchProcessor<>();

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            List<TaskResult<DatasetStatistics>> results =
                    datasetProcessor.processConcurrently(
                            dataset,
                            DatasetPartAnalyzer::analyze,
                            executor
                    );

            assertEquals(3, results.size());

            assertTrue(results.get(0).isSuccess());
            assertEquals(6.0, results.get(0).value().sum());
            assertEquals(2.0, results.get(0).value().average());

            assertTrue(results.get(1).isSuccess());
            assertEquals(10.0, results.get(1).value().sum());
            assertEquals(5.0, results.get(1).value().average());

            assertFalse(results.get(2).isSuccess());
            assertEquals(2, results.get(2).index());

        } finally {
            executor.shutdown();
        }
    }
}
