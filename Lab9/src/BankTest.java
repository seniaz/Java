import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Task 1: тестування Bank.transfer() у кількох тисячах потоків.
 */
public class BankTest {
    private static final int ACCOUNTS = 200;
    private static final int THREADS = 5000;
    private static final int TRANSFERS_PER_THREAD = 10;
    private static final int MAX_START_BALANCE = 10_000;
    private static final int MAX_TRANSFER = 3_000;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Lab 9, Task 1: parallel money transfer ===");

        Random random = new Random();
        List<Account> accounts = new ArrayList<>();
        for (int i = 0; i < ACCOUNTS; i++) {
            accounts.add(new Account(i, random.nextInt(MAX_START_BALANCE + 1)));
        }
        Bank bank = new Bank(accounts);

        long before = bank.totalMoney();
        System.out.printf("Accounts: %d, threads: %d, transfers per thread: %d%n",
                ACCOUNTS, THREADS, TRANSFERS_PER_THREAD);
        System.out.println("Total money BEFORE: " + before);

        runRandomTransfers(bank);
        long after = bank.totalMoney();

        System.out.println("Total money AFTER:  " + after);
        System.out.printf("Successful transfers: %d, rejected (not enough money): %d%n",
                bank.getSuccessful(), bank.getRejected());
        System.out.println("Accounts with negative balance: " + bank.negativeAccounts());
        System.out.println(before == after ? "RESULT: OK, sums are equal" : "RESULT: ERROR, sums differ");

        deadlockTest();
    }

    private static void runRandomTransfers(Bank bank) throws InterruptedException {
        List<Account> accounts = bank.getAccounts();
        CountDownLatch start = new CountDownLatch(1); // усі потоки стартують одночасно
        List<Thread> threads = new ArrayList<>();

        for (int t = 0; t < THREADS; t++) {
            Thread thread = new Thread(() -> {
                ThreadLocalRandom rnd = ThreadLocalRandom.current();
                try {
                    start.await();
                } catch (InterruptedException e) {
                    return;
                }
                for (int i = 0; i < TRANSFERS_PER_THREAD; i++) {
                    Account from = accounts.get(rnd.nextInt(accounts.size()));
                    Account to = accounts.get(rnd.nextInt(accounts.size()));
                    bank.transfer(from, to, rnd.nextInt(1, MAX_TRANSFER + 1));
                }
            });
            threads.add(thread);
            thread.start();
        }

        long t0 = System.currentTimeMillis();
        start.countDown();
        for (Thread thread : threads) {
            thread.join(); // чекаємо завершення всіх переказів
        }
        System.out.printf("All %d threads finished in %d ms%n", THREADS, System.currentTimeMillis() - t0);
    }

    /** Зустрічні перекази між двома рахунками: без упорядкованого блокування тут виник би deadlock. */
    private static void deadlockTest() throws InterruptedException {
        System.out.println();
        System.out.println("--- Deadlock test: opposite transfers A -> B and B -> A ---");
        Account a = new Account(0, 1_000_000);
        Account b = new Account(1, 1_000_000);
        Bank bank = new Bank(List.of(a, b));
        long before = bank.totalMoney();

        int pairs = 1000;
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < pairs; i++) {
            threads.add(new Thread(() -> { for (int k = 0; k < 100; k++) bank.transfer(a, b, 7); }));
            threads.add(new Thread(() -> { for (int k = 0; k < 100; k++) bank.transfer(b, a, 5); }));
        }
        threads.forEach(Thread::start);
        for (Thread thread : threads) {
            thread.join(10_000);
            if (thread.isAlive()) {
                System.out.println("DEADLOCK: a thread did not finish in 10 s");
                return;
            }
        }
        System.out.printf("%d threads finished, transfers: %d, sum before = %d, after = %d -> %s%n",
                threads.size(), bank.getSuccessful(), before, bank.totalMoney(),
                before == bank.totalMoney() ? "no deadlock, OK" : "ERROR");
    }
}
