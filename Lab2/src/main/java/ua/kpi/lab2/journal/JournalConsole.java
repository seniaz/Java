package ua.kpi.lab2.journal;

import ua.kpi.lab2.journal.model.Address;
import ua.kpi.lab2.journal.model.CuratorJournal;
import ua.kpi.lab2.journal.model.JournalEntry;
import ua.kpi.lab2.journal.model.ValidationException;
import ua.kpi.lab2.journal.model.Validator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.function.Function;

/**
 * Завдання 2.2: консольний інтерфейс журналу куратора.
 *
 * Кожне поле вводиться в окремому циклі: якщо значення неправильне, показується
 * причина і пропонується ввести лише ЦЕ поле ще раз — правильно введені раніше
 * поля зберігаються. Коли всі поля коректні, дані передаються в модель.
 */
public class JournalConsole {

    /** Користувач закрив введення (Ctrl+D / кінець файлу). */
    public static final class InputClosedException extends RuntimeException {
        InputClosedException() {
            super("Введення завершено");
        }
    }

    private final CuratorJournal journal;
    private final BufferedReader in;
    private final PrintStream out;

    public JournalConsole(CuratorJournal journal, BufferedReader in, PrintStream out) {
        this.journal = journal;
        this.in = in;
        this.out = out;
    }

    public void run() {
        while (true) {
            out.println();
            out.println("--- Журнал куратора ---");
            out.println("1 - Додати запис");
            out.println("2 - Показати всі записи");
            out.println("0 - Назад");
            String choice;
            try {
                choice = readLine("Ваш вибір: ").trim();
            } catch (InputClosedException e) {
                return;
            }
            switch (choice) {
                case "1":
                    try {
                        addEntry();
                    } catch (InputClosedException e) {
                        out.println("\nВведення перервано, запис не збережено.");
                        return;
                    }
                    break;
                case "2":
                    printAll();
                    break;
                case "0":
                    return;
                default:
                    out.println("Невідомий пункт меню: " + choice);
            }
        }
    }

    void addEntry() {
        out.println("Новий запис (дата у форматі дд.мм.рррр, телефон +380XXXXXXXXX):");
        String lastName  = ask("Прізвище студента", Validator::lastName);
        String firstName = ask("Ім'я студента", Validator::firstName);
        LocalDate birth  = ask("Дата народження", Validator::birthDate);
        String phone     = ask("Телефон", Validator::phone);
        out.println("Домашня адреса:");
        String street    = ask("  Вулиця", Validator::street);
        String house     = ask("  Будинок", Validator::house);
        String apartment = ask("  Квартира (Enter — немає)", Validator::apartment);

        // Усі поля вже коректні — передаємо в модель.
        JournalEntry entry = new JournalEntry(lastName, firstName, birth, phone,
                new Address(street, house, apartment));
        if (journal.add(entry)) {
            out.println("Запис додано: " + entry);
        } else {
            out.println("Такий запис уже є в журналі — не додано.");
        }
    }

    /** Запитує поле, поки parser не прийме значення. */
    private <T> T ask(String prompt, Function<String, T> parser) {
        while (true) {
            String line = readLine(prompt + ": ");
            try {
                return parser.apply(line);
            } catch (ValidationException e) {
                out.println("  ! " + e.getMessage());
                out.println("  Спробуйте ще раз.");
            }
        }
    }

    void printAll() {
        JournalEntry[] all = journal.getAll();
        if (all.length == 0) {
            out.println("Журнал порожній.");
            return;
        }
        String fmt = "%-3s %-16s %-12s %-10s %-13s %s%n";
        out.printf(fmt, "№", "Прізвище", "Ім'я", "Нар.", "Телефон", "Адреса");
        out.println("-".repeat(90));
        for (int i = 0; i < all.length; i++) {
            JournalEntry e = all[i];
            out.printf(fmt, i + 1, e.getLastName(), e.getFirstName(),
                    e.getBirthDate().format(Validator.DATE_FORMAT), e.getPhone(), e.getAddress());
        }
        out.println("Всього записів: " + all.length);
    }

    private String readLine(String prompt) {
        out.print(prompt);
        out.flush();
        try {
            String line = in.readLine();
            if (line == null) {
                throw new InputClosedException();
            }
            return line;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
