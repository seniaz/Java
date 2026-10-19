package ua.kpi.lab3;

import ua.kpi.lab3.model.*;
import ua.kpi.lab3.system.CardRegistry;
import ua.kpi.lab3.system.Turnstile;
import ua.kpi.lab3.view.ConsoleView;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Lab 3, Middle Task 3.4: турнікет швидкісного трамваю.
 * Контролер (MVC): створює систему, видає картки, моделює проходи і показує статистику.
 */
public class Main {
    public static void main(String[] args) {
        BigDecimal fare = new BigDecimal("8.00");
        CardRegistry registry = new CardRegistry(fare);
        Turnstile turnstile = new Turnstile(registry);
        ConsoleView view = new ConsoleView();

        LocalDate start = LocalDate.of(2026, 12, 1);

        // Випуск карток
        TermCard pupilMonth   = registry.issueTermCard(PassengerCategory.PUPIL, TermCard.Term.MONTH, start);
        TermCard student10d   = registry.issueTermCard(PassengerCategory.STUDENT, TermCard.Term.TEN_DAYS, start);
        TripsCard regular5    = registry.issueTripsCard(PassengerCategory.REGULAR, TripsCard.Trips.FIVE);
        TripsCard student10   = registry.issueTripsCard(PassengerCategory.STUDENT, TripsCard.Trips.TEN);
        StoredValueCard wallet = registry.issueStoredValueCard(new BigDecimal("20.00"));
        TripsCard damaged     = registry.issueTripsCard(PassengerCategory.PUPIL, TripsCard.Trips.TEN);
        damaged.damage();

        // Картка, якої немає в реєстрі (підробка)
        TravelCard fake = new TripsCard(999, PassengerCategory.REGULAR, TripsCard.Trips.TEN);

        view.printCards(registry.getIssuedCards());

        List<TravelCard> everyone = new ArrayList<>(List.of(
                pupilMonth, student10d, regular5, student10, wallet));

        // Моделювання: 4 дні з інтервалом у 4 дні (1, 5, 9, 13 грудня)
        for (int d = 0; d < 4; d++) {
            LocalDate day = start.plusDays(d * 4L);
            view.printDay(day);
            for (TravelCard card : everyone) {
                // два проходи на день (туди й назад)
                for (int i = 0; i < 2; i++) {
                    view.printPass(card, turnstile.process(card, day));
                }
            }
            if (d == 1) {
                wallet.topUp(new BigDecimal("16.00"));
                System.out.println("  * Накопичувальну картку поповнено на 16.00 грн");
            }
        }

        // Особливі випадки
        view.printDay(start.plusDays(13));
        view.printPass(damaged, turnstile.process(damaged, start.plusDays(13)));
        view.printPass(null, turnstile.process(null, start.plusDays(13)));
        view.printPass(fake, turnstile.process(fake, start.plusDays(13)));

        view.printTotal(turnstile.getTotalStats());
        view.printByType(turnstile.getStatsByType());
    }
}
