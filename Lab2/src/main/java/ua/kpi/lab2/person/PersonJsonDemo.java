package ua.kpi.lab2.person;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Завдання 2.1, крок 2: Person -> JSON -> Person і перевірка equals.
 */
public final class PersonJsonDemo {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private PersonJsonDemo() {
    }

    public static String toJson(Person person) {
        return GSON.toJson(person);
    }

    public static Person fromJson(String json) {
        return GSON.fromJson(json, Person.class);
    }

    public static void run() {
        System.out.println("=== Завдання 2.1: equals + JSON ===");

        Person original = new Person("Клеценко", "Оксана", 19);       // a
        System.out.println("Початковий об'єкт: " + original);

        String json = toJson(original);                                // b
        System.out.println("JSON:\n" + json);

        Person restored = fromJson(json);                              // c
        System.out.println("Відновлений об'єкт: " + restored);

        System.out.println("original == restored      : " + (original == restored));      // d
        System.out.println("original.equals(restored) : " + original.equals(restored));
        System.out.println("hashCode збігається       : " + (original.hashCode() == restored.hashCode()));
        System.out.println();
    }
}
