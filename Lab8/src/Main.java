import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.ForkJoinPool;

/**
 * Lab 8, Middle Task (варіант 1): сума елементів масиву через ForkJoin.
 * Необов'язковий аргумент - зерно генератора (seed) для відтворюваного масиву.
 */
public class Main {
    static final int SIZE = 1_000_000;
    static final int MAX_VALUE = 100;

    public static void main(String[] args) {
        Random random = args.length > 0 ? new Random(Long.parseLong(args[0])) : new Random();

        // 1. Створення та ініціалізація масиву значеннями 0..100
        int[] array = new int[SIZE];
        for (int i = 0; i < SIZE; i++) {
            array[i] = random.nextInt(MAX_VALUE + 1);
        }

        System.out.println("=== Lab 8 (Middle, task 1): ForkJoin array sum ===");
        System.out.printf("Array size:   %,d%n", SIZE);
        System.out.printf("Values range: 0..%d%n", MAX_VALUE);
        System.out.printf("Seed:         %s%n", args.length > 0 ? args[0] : "random");
        System.out.printf("Threshold:    < %d elements%n", SumTask.THRESHOLD);
        System.out.println("First 10:     " + Arrays.toString(Arrays.copyOf(array, 10)));

        // 2. Обчислення суми через ForkJoin
        long forkJoinSum;
        long forkJoinTime;
        int parallelism;
        try (ForkJoinPool pool = new ForkJoinPool()) { // потоків = кількість ядер
            parallelism = pool.getParallelism();
            long t0 = System.nanoTime();
            forkJoinSum = pool.invoke(new SumTask(array, 0, array.length));
            forkJoinTime = System.nanoTime() - t0;
        }

        // 3. Перевірка звичайним послідовним циклом
        long t0 = System.nanoTime();
        long sequentialSum = 0;
        for (int value : array) {
            sequentialSum += value;
        }
        long sequentialTime = System.nanoTime() - t0;

        System.out.printf("Parallelism:  %d%n", parallelism);
        System.out.printf("ForkJoin sum:   %,d (%.2f ms)%n", forkJoinSum, forkJoinTime / 1e6);
        System.out.printf("Sequential sum: %,d (%.2f ms)%n", sequentialSum, sequentialTime / 1e6);
        System.out.println("Results match: " + (forkJoinSum == sequentialSum));
        System.out.printf("Average value:  %.4f%n", (double) forkJoinSum / SIZE);
    }
}
