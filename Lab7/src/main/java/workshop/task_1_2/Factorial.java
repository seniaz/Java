package workshop.task_1_2;

import java.util.stream.LongStream;

/**
 * Task 1.2: факторіал без рекурсії, двома способами з умови.
 */
public class Factorial {

    /** Option 2: LongStream.rangeClosed + reduce. */
    public static long factorial(long i) {
        checkArgument(i);
        return LongStream.rangeClosed(1, i)
                .reduce(1, (acc, x) -> acc * x);
    }

    /** Option 1: LongStream.iterate + limit + reduce. */
    public static long factorialIterate(long i) {
        checkArgument(i);
        return LongStream.iterate(1, x -> x + 1)
                .limit(i)
                .reduce(1, (acc, x) -> acc * x);
    }

    private static void checkArgument(long i) {
        if (i < 0 || i > 20) {
            // 21! вже не вміщується в long
            throw new IllegalArgumentException("n must be in range 0..20, got " + i);
        }
    }
}
