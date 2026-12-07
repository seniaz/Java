package reflection;

import java.lang.reflect.InaccessibleObjectException;
import java.util.Scanner;

/**
 * Завдання 10.1. Зміна значення рядка через рефлексію.
 * Рядок створюється двома способами: як літерал і введенням з клавіатури.
 * Значення для заміни вводиться з клавіатури або (порожній ввід) задається програмно.
 * Запуск: java --add-opens java.base/java.lang=ALL-UNNAMED ...
 */
public class StringReflection {
    private static final String DEFAULT_REPLACEMENT = "Changed by reflection!";

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        System.out.println("=== Lab 10.1: changing a String via reflection ===");
        System.out.println("Java version: " + System.getProperty("java.version"));

        try {
            // 1) рядок-літерал (потрапляє в пул рядків)
            String literal = "Hello, Java!";
            System.out.println();
            System.out.println("--- 1. String literal ---");
            String replacement = askReplacement(in);
            modify(literal, replacement);

            String sameLiteral = "Hello, Java!"; // той самий об'єкт з пулу рядків
            System.out.println("Another literal \"Hello, Java!\" in code now prints: " + sameLiteral);
            System.out.println("literal == sameLiteral: " + (literal == sameLiteral));

            // 2) рядок, введений з клавіатури (новий об'єкт у купі)
            System.out.println();
            System.out.println("--- 2. String from keyboard ---");
            System.out.print("Enter a string: ");
            String typed = in.nextLine();
            replacement = askReplacement(in);
            modify(typed, replacement);
        } catch (InaccessibleObjectException e) {
            System.out.println("Access denied: " + e.getMessage());
            System.out.println("Run with VM option: --add-opens java.base/java.lang=ALL-UNNAMED");
        } catch (ReflectiveOperationException e) {
            System.out.println("Reflection error: " + e);
        }
    }

    private static String askReplacement(Scanner in) {
        System.out.print("Enter new value (Enter = \"" + DEFAULT_REPLACEMENT + "\"): ");
        String line = in.nextLine();
        return line.isEmpty() ? DEFAULT_REPLACEMENT : line;
    }

    private static void modify(String s, String replacement) throws ReflectiveOperationException {
        int idBefore = System.identityHashCode(s);
        System.out.println("Before: \"" + s + "\"  length=" + s.length());
        System.out.println("  value: " + StringModifier.describe(s));

        StringModifier.replaceValue(s, replacement);

        System.out.println("After:  \"" + s + "\"  length=" + s.length());
        System.out.println("  value: " + StringModifier.describe(s));
        System.out.println("Same object (identityHashCode " + Integer.toHexString(idBefore) + "): "
                + (idBefore == System.identityHashCode(s)));
    }
}
