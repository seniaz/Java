package ua.kpi.lab2;

import ua.kpi.lab2.journal.JournalConsole;
import ua.kpi.lab2.journal.model.CuratorJournal;
import ua.kpi.lab2.person.PersonJsonDemo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Лабораторна робота №2 (Hard Task). Клеценко Оксана, ІМ-42, №40.
 *
 * Запуск без аргументів — інтерактивне меню.
 * Аргумент "demo" — неінтерактивний прогін завдання 2.1 і Hard Task.
 */
public final class Main {

    private Main() {
    }

    /**
     * Кодування консолі: у терміналі Windows це може бути cp866 або UTF-8 (після chcp 65001),
     * в IntelliJ — UTF-8. Якщо жорстко задати UTF-8, кирилиця, введена з клавіатури
     * в cp866-консолі, зіпсується і не пройде перевірку.
     */
    static Charset consoleCharset() {
        String enc = System.getProperty("stdout.encoding");          // Java 19+
        if (enc != null && Charset.isSupported(enc)) {
            return Charset.forName(enc);
        }
        if (System.console() != null) {                             // Java 17-18
            return System.console().charset();
        }
        return StandardCharsets.UTF_8;
    }

    public static void main(String[] args) throws IOException {
        Charset cs = consoleCharset();
        PrintStream out = new PrintStream(System.out, true, cs);
        System.setOut(out);

        if (args.length > 0 && args[0].equalsIgnoreCase("demo")) {
            PersonJsonDemo.run();
            HardTaskDemo.run();
            return;
        }

        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, cs));
        CuratorJournal journal = new CuratorJournal();

        while (true) {
            out.println();
            out.println("===== Лабораторна робота №2 =====");
            out.println("1 - Завдання 2.1: Person, equals, JSON");
            out.println("2 - Завдання 2.2: Журнал куратора");
            out.println("3 - Hard Task: MyArrayList, MyLinkedList, MyLinkedHashSet, Cache");
            out.println("0 - Вихід");
            out.print("Ваш вибір: ");
            String line = in.readLine();
            if (line == null) {
                return;
            }
            switch (line.trim()) {
                case "1" -> PersonJsonDemo.run();
                case "2" -> new JournalConsole(journal, in, out).run();
                case "3" -> HardTaskDemo.run();
                case "0" -> {
                    return;
                }
                default -> out.println("Невідомий пункт меню.");
            }
        }
    }
}
