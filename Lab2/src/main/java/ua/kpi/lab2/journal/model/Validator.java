package ua.kpi.lab2.journal.model;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.regex.Pattern;

/**
 * Перевірка і нормалізація полів запису журналу.
 * Кожен метод або повертає нормалізоване значення, або кидає ValidationException
 * з повідомленням, що саме не так.
 */
public final class Validator {

    /** Велика літера + літери / дефіс / апостроф. Підходить для "Клеценко", "Ім'я", "Нечуй-Левицький". */
    private static final Pattern NAME = Pattern.compile("^\\p{Lu}[\\p{L}'’ʼ-]{1,49}$");

    /** Назва вулиці: літери, цифри, пробіли, крапка, дефіс, апостроф. Має містити хоч одну літеру. */
    private static final Pattern STREET = Pattern.compile("^(?=.*\\p{L})[\\p{L}\\d .'’ʼ-]{2,100}$");

    /** Номер будинку: 12, 12А, 12/3, 12А/3. */
    private static final Pattern HOUSE = Pattern.compile("^[1-9]\\d{0,3}\\p{L}?(/[1-9]\\d{0,2})?$");

    /** Номер квартири: 1–9999. */
    private static final Pattern APARTMENT = Pattern.compile("^[1-9]\\d{0,3}$");

    /** Український мобільний/стаціонарний номер після очищення від пробілів, дужок, дефісів. */
    private static final Pattern PHONE_INTL = Pattern.compile("^\\+380\\d{9}$");
    private static final Pattern PHONE_LOCAL = Pattern.compile("^0\\d{9}$");

    public static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static final int MIN_AGE = 14;
    public static final int MAX_AGE = 100;

    private Validator() {
    }

    public static String lastName(String raw) {
        return name(raw, "Прізвище");
    }

    public static String firstName(String raw) {
        return name(raw, "Ім'я");
    }

    private static String name(String raw, String field) {
        String s = trimmed(raw, field);
        if (!NAME.matcher(s).matches()) {
            throw new ValidationException(field + " має починатися з великої літери і містити лише літери, "
                    + "дефіс або апостроф (2–50 символів). Наприклад: Клеценко");
        }
        return s;
    }

    /** Формат дд.мм.рррр, дата реальна (31.02 — помилка), вік від MIN_AGE до MAX_AGE. */
    public static LocalDate birthDate(String raw) {
        String s = trimmed(raw, "Дата народження");
        LocalDate date;
        try {
            date = LocalDate.parse(s, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new ValidationException("Дата має бути у форматі дд.мм.рррр і існувати в календарі. Наприклад: 05.03.2006");
        }
        return birthDate(date);
    }

    public static LocalDate birthDate(LocalDate date) {
        return birthDate(date, LocalDate.now());
    }

    /** Окремий варіант з "сьогодні" як параметром — для детермінованих тестів. */
    static LocalDate birthDate(LocalDate date, LocalDate today) {
        if (date == null) {
            throw new ValidationException("Дата народження не може бути порожньою");
        }
        if (date.isAfter(today)) {
            throw new ValidationException("Дата народження не може бути в майбутньому");
        }
        int age = Period.between(date, today).getYears();
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new ValidationException("Вік студента має бути від " + MIN_AGE + " до " + MAX_AGE
                    + " років (зараз виходить " + age + ")");
        }
        return date;
    }

    /**
     * Приймає +380 67 123 45 67, (067) 123-45-67, 0671234567 тощо.
     * @return номер у форматі +380XXXXXXXXX
     */
    public static String phone(String raw) {
        String s = trimmed(raw, "Телефон").replaceAll("[\\s()\\-]", "");
        if (PHONE_LOCAL.matcher(s).matches()) {
            s = "+38" + s;
        } else if (s.startsWith("380") && s.length() == 12) {
            s = "+" + s;
        }
        if (!PHONE_INTL.matcher(s).matches()) {
            throw new ValidationException("Телефон має бути українським номером: +380XXXXXXXXX або 0XXXXXXXXX. "
                    + "Наприклад: +380671234567");
        }
        return s;
    }

    public static String street(String raw) {
        String s = trimmed(raw, "Вулиця").replaceAll("\\s+", " ");
        if (!STREET.matcher(s).matches()) {
            throw new ValidationException("Назва вулиці: 2–100 символів, літери, цифри, пробіл, крапка, дефіс. "
                    + "Наприклад: вул. Політехнічна");
        }
        return s;
    }

    public static String house(String raw) {
        String s = trimmed(raw, "Будинок").toUpperCase();
        if (!HOUSE.matcher(s).matches()) {
            throw new ValidationException("Номер будинку: число, можливо з літерою і корпусом. Наприклад: 12, 12А, 12/3");
        }
        return s;
    }

    /** Квартира необов'язкова (приватний будинок): порожній рядок -> null. */
    public static String apartment(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        String s = raw.trim();
        if (!APARTMENT.matcher(s).matches()) {
            throw new ValidationException("Номер квартири: ціле число від 1 до 9999 (або порожньо для приватного будинку)");
        }
        return s;
    }

    private static String trimmed(String raw, String field) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new ValidationException(field + " не може бути порожнім");
        }
        return raw.trim();
    }
}
