package ua.kpi.lab3.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Накопичувальна картка. Лише звичайного типу, без терміну дії.
 * Поповнюється на суму, з якої за кожну поїздку знімається вартість проїзду.
 */
public class StoredValueCard extends TravelCard {
    private final BigDecimal fare;
    private BigDecimal balance = BigDecimal.ZERO;

    public StoredValueCard(long id, BigDecimal fare) {
        super(id, PassengerCategory.REGULAR); // учнівською чи студентською бути не може
        if (fare.signum() <= 0) {
            throw new IllegalArgumentException("Вартість проїзду має бути додатною");
        }
        this.fare = fare;
    }

    public void topUp(BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Сума поповнення має бути додатною");
        }
        balance = balance.add(amount);
    }

    public BigDecimal getBalance() {
        return balance;
    }

    @Override
    public String checkAccess(LocalDate today) {
        return balance.compareTo(fare) >= 0
                ? null
                : "недостатньо коштів (баланс " + balance + ", проїзд " + fare + ")";
    }

    @Override
    public void chargeTrip() {
        balance = balance.subtract(fare);
    }

    @Override
    protected String getKindName() {
        return "накопичувальна";
    }

    @Override
    public String toString() {
        return super.toString() + " баланс: " + balance + " грн";
    }
}
