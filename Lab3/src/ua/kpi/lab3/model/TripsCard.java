package ua.kpi.lab3.model;

import java.time.LocalDate;

/** Картка з обмеженням за кількістю поїздок: на 5 або на 10. */
public class TripsCard extends TravelCard {

    public enum Trips {
        FIVE(5),
        TEN(10);

        private final int count;

        Trips(int count) {
            this.count = count;
        }
    }

    private final Trips trips;
    private int tripsLeft;

    public TripsCard(long id, PassengerCategory category, Trips trips) {
        super(id, category);
        this.trips = trips;
        this.tripsLeft = trips.count;
    }

    public int getTripsLeft() {
        return tripsLeft;
    }

    @Override
    public String checkAccess(LocalDate today) {
        return tripsLeft > 0 ? null : "не залишилося поїздок";
    }

    @Override
    public void chargeTrip() {
        tripsLeft--;
    }

    @Override
    protected String getKindName() {
        return "на " + trips.count + " поїздок";
    }

    @Override
    public String toString() {
        return super.toString() + " залишилось поїздок: " + tripsLeft;
    }
}
