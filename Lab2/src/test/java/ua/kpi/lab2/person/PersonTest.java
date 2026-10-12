package ua.kpi.lab2.person;

import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.Warning;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PersonTest {

    @Test
    void equalsAndHashCodeContract() {
        // Поля не final через Gson, тому NONFINAL_FIELDS свідомо приглушуємо.
        EqualsVerifier.forClass(Person.class)
                .suppress(Warning.NONFINAL_FIELDS)
                .verify();
    }

    @Test
    void jsonRoundTripKeepsEquality() {
        Person original = new Person("Клеценко", "Оксана", 19);
        String json = PersonJsonDemo.toJson(original);
        Person restored = PersonJsonDemo.fromJson(json);

        assertNotSame(original, restored);
        assertEquals(original, restored);
        assertEquals(original.hashCode(), restored.hashCode());
        assertTrue(json.contains("\"lastName\": \"Клеценко\""));
    }

    @Test
    void differentFieldsAreNotEqual() {
        Person p = new Person("Клеценко", "Оксана", 19);
        assertNotEquals(p, new Person("Клеценко", "Оксана", 20));
        assertNotEquals(p, new Person("Іваненко", "Оксана", 19));
        assertNotEquals(p, new Person("Клеценко", "Ольга", 19));
        assertNotEquals(p, null);
        assertNotEquals(p, "Клеценко");
    }

    @Test
    void negativeAgeRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Person("A", "B", -1));
    }
}
