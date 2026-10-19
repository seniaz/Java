package ua.kpi.lab3.model;

/** Категорія власника проїзної картки. */
public enum PassengerCategory {
    PUPIL("Учнівська"),
    STUDENT("Студентська"),
    REGULAR("Звичайна");

    private final String title;

    PassengerCategory(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
