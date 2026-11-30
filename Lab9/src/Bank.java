import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Банк із потокобезпечним переказом коштів.
 * Обидва рахунки блокуються в порядку зростання id, тому два зустрічні
 * перекази (A -> B і B -> A) не можуть чекати один на одного: deadlock неможливий.
 */
public class Bank {
    private final List<Account> accounts;
    private final AtomicInteger successful = new AtomicInteger();
    private final AtomicInteger rejected = new AtomicInteger();

    public Bank(List<Account> accounts) {
        this.accounts = accounts;
    }

    /** @return true, якщо переказ виконано; false, якщо на рахунку бракує коштів */
    public boolean transfer(Account from, Account to, long amount) {
        if (from == to || amount <= 0) {
            rejected.incrementAndGet();
            return false;
        }
        Account first = from.getId() < to.getId() ? from : to;
        Account second = first == from ? to : from;

        synchronized (first) {
            synchronized (second) {
                if (from.getBalance() < amount) { // сума на рахунку не може стати від'ємною
                    rejected.incrementAndGet();
                    return false;
                }
                from.withdraw(amount);
                to.deposit(amount);
                successful.incrementAndGet();
                return true;
            }
        }
    }

    /** Загальна сума; рахунки блокуються по одному, тому викликати після завершення переказів. */
    public long totalMoney() {
        long sum = 0;
        for (Account a : accounts) {
            synchronized (a) {
                sum += a.getBalance();
            }
        }
        return sum;
    }

    public long negativeAccounts() {
        return accounts.stream().filter(a -> a.getBalance() < 0).count();
    }

    public List<Account> getAccounts() {
        return accounts;
    }

    public int getSuccessful() {
        return successful.get();
    }

    public int getRejected() {
        return rejected.get();
    }
}
