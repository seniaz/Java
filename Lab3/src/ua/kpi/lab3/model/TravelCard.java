package ua.kpi.lab3.model;

import java.time.LocalDate;

/**
 * Базовий клас проїзної картки.
 * Дані зберігаються "на самій картці": ідентифікатор, категорія, стан читабельності.
 */
public abstract class TravelCard {
    private final long id;
    private final PassengerCategory category;
    private boolean readable = true;   // імітація пошкодженого чипа

    protected TravelCard(long id, PassengerCategory category) {
        this.id = id;
        this.category = category;
    }

    public long getId() {
        return id;
    }

    public PassengerCategory getCategory() {
        return category;
    }

    public boolean isReadable() {
        return readable;
    }

    /** Пошкодити картку: турнікет більше не зможе зчитати дані. */
    public void damage() {
        this.readable = false;
    }

    /** Перевіряє, чи можна пройти. Повертає null, якщо можна, або причину відмови. */
    public abstract String checkAccess(LocalDate today);

    /** Знімає з картки одну поїздку (або її вартість). Викликається лише після успішної перевірки. */
    public abstract void chargeTrip();

    /** Вид картки без категорії, напр. "на місяць". */
    protected abstract String getKindName();

    /** Повна назва типу для статистики, напр. "Студентська / на місяць". */
    public String getTypeName() {
        return category.getTitle() + " / " + getKindName();
    }

    @Override
    public String toString() {
        return String.format("#%d [%s]", id, getTypeName());
    }
}
