/**
 * Банківський рахунок. Баланс змінюється тільки під блокуванням,
 * яке бере Bank.transfer(), тому самі методи не синхронізовані.
 */
public class Account {
    private final int id;
    private long balance;

    public Account(int id, long balance) {
        this.id = id;
        this.balance = balance;
    }

    public int getId() {
        return id;
    }

    public long getBalance() {
        return balance;
    }

    public void withdraw(long amount) {
        if (amount > balance) {
            throw new IllegalStateException("Insufficient funds on account " + id);
        }
        balance -= amount;
    }

    public void deposit(long amount) {
        balance += amount;
    }
}
