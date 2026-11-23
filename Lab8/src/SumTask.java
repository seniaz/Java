import java.util.concurrent.RecursiveTask;

/**
 * Рекурсивна задача ForkJoin для обчислення суми елементів масиву.
 * Підмасив ділиться навпіл, доки в ньому не залишиться менше THRESHOLD елементів,
 * після чого сума рахується звичайним циклом.
 */
public class SumTask extends RecursiveTask<Long> {
    static final int THRESHOLD = 20;

    private final int[] array;
    private final int start; // включно
    private final int end;   // не включно

    public SumTask(int[] array, int start, int end) {
        this.array = array;
        this.start = start;
        this.end = end;
    }

    @Override
    protected Long compute() {
        int length = end - start;
        if (length < THRESHOLD) {
            long sum = 0;
            for (int i = start; i < end; i++) {
                sum += array[i];
            }
            return sum;
        }
        int middle = start + length / 2;
        SumTask left = new SumTask(array, start, middle);
        SumTask right = new SumTask(array, middle, end);

        left.fork();                       // ліва частина - асинхронно в пулі
        long rightSum = right.compute();   // права частина - у поточному потоці
        long leftSum = left.join();        // чекаємо результат лівої частини
        return leftSum + rightSum;
    }
}
