package ua.kpi.lab3.system;

import ua.kpi.lab3.model.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/** Система, у якій ведеться реєстр виданих карток і яка їх випускає. */
public class CardRegistry {
    private final Map<Long, TravelCard> issued = new LinkedHashMap<>();
    private final BigDecimal fare;
    private long nextId = 1;

    public CardRegistry(BigDecimal fare) {
        this.fare = fare;
    }

    public TermCard issueTermCard(PassengerCategory category, TermCard.Term term, LocalDate from) {
        return register(new TermCard(nextId++, category, term, from));
    }

    public TripsCard issueTripsCard(PassengerCategory category, TripsCard.Trips trips) {
        return register(new TripsCard(nextId++, category, trips));
    }

    public StoredValueCard issueStoredValueCard(BigDecimal initialAmount) {
        StoredValueCard card = new StoredValueCard(nextId++, fare);
        if (initialAmount.signum() > 0) {
            card.topUp(initialAmount);
        }
        return register(card);
    }

    public boolean isRegistered(TravelCard card) {
        return issued.get(card.getId()) == card;
    }

    public Collection<TravelCard> getIssuedCards() {
        return Collections.unmodifiableCollection(issued.values());
    }

    private <T extends TravelCard> T register(T card) {
        issued.put(card.getId(), card);
        return card;
    }
}
