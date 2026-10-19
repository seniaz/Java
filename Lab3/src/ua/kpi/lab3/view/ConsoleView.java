package ua.kpi.lab3.view;

import ua.kpi.lab3.model.TravelCard;
import ua.kpi.lab3.system.Turnstile;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Map;

/** Вивід у консоль. */
public class ConsoleView {

    public void printCards(Collection<TravelCard> cards) {
        System.out.println("=== Видані картки ===");
        cards.forEach(c -> System.out.println("  " + c));
        System.out.println();
    }

    public void printDay(LocalDate day) {
        System.out.println("--- " + day + " ---");
    }

    public void printPass(TravelCard card, Turnstile.PassResult result) {
        String who = (card == null) ? "(картку не піднесено)" : card.toString();
        System.out.printf("  %-4s %-58s | %s%n", result.allowed() ? "OK" : "STOP", who, result.message());
    }

    public void printTotal(Turnstile.Counter total) {
        System.out.println("\n=== Сумарні дані ===");
        System.out.printf("  Дозволів: %d, відмов: %d, усього спроб: %d%n",
                total.getAllowed(), total.getDenied(), total.getTotal());
    }

    public void printByType(Map<String, Turnstile.Counter> stats) {
        System.out.println("\n=== Дані за типами проїзних ===");
        System.out.printf("  %-36s %9s %7s%n", "Тип", "Дозволів", "Відмов");
        stats.forEach((type, c) ->
                System.out.printf("  %-36s %9d %7d%n", type, c.getAllowed(), c.getDenied()));
    }
}
