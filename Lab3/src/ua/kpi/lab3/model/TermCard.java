package ua.kpi.lab3.model;

import java.time.LocalDate;

/** Картка з обмеженням за терміном дії: на місяць або на 10 днів. */
public class TermCard extends TravelCard {

    public enum Term {
        MONTH("на місяць"),
        TEN_DAYS("на 10 днів");

        private final String title;

        Term(String title) {
            this.title = title;
        }
    }

    private final Term term;
    private final LocalDate validFrom;
    private final LocalDate validUntil;

    public TermCard(long id, PassengerCategory category, Term term, LocalDate validFrom) {
        super(id, category);
        this.term = term;
        this.validFrom = validFrom;
        this.validUntil = (term == Term.MONTH)
                ? validFrom.plusMonths(1).minusDays(1)
                : validFrom.plusDays(9);
    }

    public LocalDate getValidUntil() {
        return validUntil;
    }

    @Override
    public String checkAccess(LocalDate today) {
        if (today.isBefore(validFrom)) {
            return "термін дії ще не почався";
        }
        if (today.isAfter(validUntil)) {
            return "термін дії минув " + validUntil;
        }
        return null;
    }

    @Override
    public void chargeTrip() {
        // поїздки не рахуються, лише термін
    }

    @Override
    protected String getKindName() {
        return term.title;
    }

    @Override
    public String toString() {
        return super.toString() + " діє " + validFrom + " — " + validUntil;
    }
}
