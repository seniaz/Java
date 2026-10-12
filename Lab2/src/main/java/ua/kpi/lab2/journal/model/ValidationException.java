package ua.kpi.lab2.journal.model;

/** Дані не відповідають формату. Повідомлення призначене для показу користувачу. */
public class ValidationException extends IllegalArgumentException {
    public ValidationException(String message) {
        super(message);
    }
}
