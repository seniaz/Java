package ua.kpi.lab3.system;

import ua.kpi.lab3.model.TravelCard;

import java.time.LocalDate;
import java.util.Map;
import java.util.TreeMap;

/** Вбудований процесор турнікету: перевіряє картку, пропускає або відмовляє, веде облік. */
public class Turnstile {
    public static final String UNREADABLE = "Не зчитано";

    /** Результат однієї спроби проходу. */
    public record PassResult(boolean allowed, String message) { }

    /** Лічильники для одного типу карток. */
    public static class Counter {
        private int allowed;
        private int denied;

        public int getAllowed() { return allowed; }
        public int getDenied()  { return denied; }
        public int getTotal()   { return allowed + denied; }
    }

    private final CardRegistry registry;
    private final Counter total = new Counter();
    private final Map<String, Counter> byType = new TreeMap<>();

    public Turnstile(CardRegistry registry) {
        this.registry = registry;
    }

    public PassResult process(TravelCard card, LocalDate today) {
        // 1. Зчитування
        if (card == null || !card.isReadable()) {
            return record(UNREADABLE, false, "Не вдалося зчитати дані з картки");
        }
        String type = card.getTypeName();
        if (!registry.isRegistered(card)) {
            return record(type, false, "Картку не знайдено в реєстрі");
        }
        // 2. Перевірка терміну / кредитів
        String reason = card.checkAccess(today);
        if (reason != null) {
            return record(type, false, "Відмова: " + reason);
        }
        // 3. Списання поїздки та пропуск
        card.chargeTrip();
        return record(type, true, "Прохід дозволено");
    }

    private PassResult record(String type, boolean allowed, String message) {
        Counter c = byType.computeIfAbsent(type, k -> new Counter());
        if (allowed) {
            total.allowed++;
            c.allowed++;
        } else {
            total.denied++;
            c.denied++;
        }
        return new PassResult(allowed, message);
    }

    /** Сумарні дані. */
    public Counter getTotalStats() {
        return total;
    }

    /** Дані, розбиті за типами проїзних. */
    public Map<String, Counter> getStatsByType() {
        return byType;
    }
}
