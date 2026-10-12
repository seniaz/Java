package ua.kpi.lab2.person;

import java.util.Objects;

/**
 * Завдання 2.1, крок 1: клас Person з коректно визначеними equals / hashCode.
 *
 * Клас final, щоб equals був симетричним (нащадок не зможе порушити контракт).
 * Поля не final, бо Gson при десеріалізації заповнює їх через рефлексію,
 * але сеттерів немає — об'єкт фактично незмінний.
 */
public final class Person {

    private String lastName;
    private String firstName;
    private int age;

    public Person(String lastName, String firstName, int age) {
        if (age < 0) {
            throw new IllegalArgumentException("Вік не може бути від'ємним: " + age);
        }
        this.lastName = lastName;
        this.firstName = firstName;
        this.age = age;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public int getAge() {
        return age;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {                       // рефлексивність + швидкий шлях
            return true;
        }
        if (!(o instanceof Person)) {          // покриває і null
            return false;
        }
        Person other = (Person) o;
        return age == other.age
                && Objects.equals(lastName, other.lastName)
                && Objects.equals(firstName, other.firstName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lastName, firstName, age);
    }

    @Override
    public String toString() {
        return "Person{lastName='" + lastName + "', firstName='" + firstName + "', age=" + age + '}';
    }
}
