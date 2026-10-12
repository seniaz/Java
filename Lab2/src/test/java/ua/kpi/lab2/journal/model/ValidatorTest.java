package ua.kpi.lab2.journal.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorTest {

    @ParameterizedTest
    @ValueSource(strings = {"Клеценко", "Нечуй-Левицький", "Д'Артаньян", "Smith", "Їжакевич"})
    void validNames(String name) {
        assertEquals(name, Validator.lastName("  " + name + " "));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "клеценко", "К", "Клеценко1", "Клец енко", "-Ольга"})
    void invalidNames(String name) {
        assertThrows(ValidationException.class, () -> Validator.firstName(name));
    }

    @Test
    void birthDateParsingIsStrict() {
        LocalDate today = LocalDate.of(2026, 12, 17);
        assertEquals(LocalDate.of(2006, 3, 5), Validator.birthDate(LocalDate.of(2006, 3, 5), today));
        assertThrows(ValidationException.class, () -> Validator.birthDate("31.02.2006"));
        assertThrows(ValidationException.class, () -> Validator.birthDate("2006-03-05"));
        assertThrows(ValidationException.class, () -> Validator.birthDate("5.3.2006"));
        assertThrows(ValidationException.class, () -> Validator.birthDate(LocalDate.of(2027, 1, 1), today));
        assertThrows(ValidationException.class, () -> Validator.birthDate(LocalDate.of(2015, 1, 1), today));
        assertThrows(ValidationException.class, () -> Validator.birthDate(LocalDate.of(1900, 1, 1), today));
    }

    @Test
    void phoneIsNormalized() {
        assertEquals("+380671234567", Validator.phone("+380671234567"));
        assertEquals("+380671234567", Validator.phone("067 123 45 67"));
        assertEquals("+380671234567", Validator.phone("(067) 123-45-67"));
        assertEquals("+380671234567", Validator.phone("380671234567"));
        assertThrows(ValidationException.class, () -> Validator.phone("12345"));
        assertThrows(ValidationException.class, () -> Validator.phone("+1 555 123 4567"));
        assertThrows(ValidationException.class, () -> Validator.phone("067123456a"));
    }

    @Test
    void addressParts() {
        assertEquals("вул. Політехнічна", Validator.street("  вул.   Політехнічна "));
        assertThrows(ValidationException.class, () -> Validator.street("123"));
        assertEquals("12А/3", Validator.house("12а/3"));
        assertThrows(ValidationException.class, () -> Validator.house("0"));
        assertThrows(ValidationException.class, () -> Validator.house("abc"));
        assertNull(Validator.apartment(""));
        assertEquals("15", Validator.apartment("15"));
        assertThrows(ValidationException.class, () -> Validator.apartment("-3"));
    }
}
