import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Task 2: 5 потоків-генераторів -> буфер 1 -> 2 потоки-перекладачі -> буфер 2 -> main.
 * Генератори й перекладачі є демонами, тому після 100 прочитаних повідомлень
 * main завершується, а з ним і JVM.
 */
public class ProducerConsumer {
    private static final int PRODUCERS = 5;
    private static final int TRANSLATORS = 2;
    private static final int MESSAGES_TO_PRINT = 100;
    private static final int BUFFER_CAPACITY = 10;

    public static void main(String[] args) throws InterruptedException {
        // кирилиця в консолі: вивід завжди в UTF-8
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));

        RingBuffer<String> first = new RingBuffer<>(BUFFER_CAPACITY);
        RingBuffer<String> second = new RingBuffer<>(BUFFER_CAPACITY);

        for (int i = 1; i <= PRODUCERS; i++) {
            int number = i;
            startDaemon("producer-" + i, () -> {
                int message = 1;
                while (true) {
                    first.put("Потік № " + number + " згенерував повідомлення " + message++);
                }
            });
        }

        for (int i = 1; i <= TRANSLATORS; i++) {
            int number = PRODUCERS + i; // потоки 6 і 7
            startDaemon("translator-" + i, () -> {
                while (true) {
                    String original = first.take();
                    second.put("Потік № " + number + " переклав повідомлення [" + original + "]");
                }
            });
        }

        System.out.println("=== Lab 9, Task 2: producer-consumer with ring buffers ===");
        for (int i = 1; i <= MESSAGES_TO_PRINT; i++) {
            System.out.printf("%3d. %s%n", i, second.take());
        }

        System.out.println("-------------------------------------------------");
        System.out.printf("Buffer 1: capacity %d, producers waited on full buffer %d time(s)%n",
                first.capacity(), first.getPutWaits());
        System.out.printf("Buffer 2: capacity %d, translators waited on full buffer %d time(s)%n",
                second.capacity(), second.getPutWaits());
        System.out.println("Main thread read " + MESSAGES_TO_PRINT
                + " messages and ends; daemon threads stop together with the JVM.");
    }

    private static void startDaemon(String name, InterruptibleTask task) {
        Thread thread = new Thread(() -> {
            try {
                task.run();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, name);
        thread.setDaemon(true); // без цього програма не завершилася б
        thread.start();
    }

    @FunctionalInterface
    private interface InterruptibleTask {
        void run() throws InterruptedException;
    }
}
