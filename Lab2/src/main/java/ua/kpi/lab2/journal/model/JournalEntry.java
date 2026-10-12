package ua.kpi.lab2.journal.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Сутність "Запис в журналі куратора".
 * Конструктор сам перевіряє всі поля, тож некоректний запис створити неможливо
 * навіть в обхід консольного введення.
 */
public final class JournalEntry {

    private final String lastName;
    private final String firstName;
    private final LocalDate birthDate;
    private final String phone;
    private final Address address;

    public JournalEntry(String lastName, String firstName, LocalDate birthDate, String phone, Address address) {
        this.lastName = Validator.lastName(lastName);
        this.firstName = Validator.firstName(firstName);
        this.birthDate = Validator.birthDate(birthDate);
        this.phone = Validator.phone(phone);
        this.address = Objects.requireNonNull(address, "Адреса не може бути null");
    }

    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public String getPhone() {
        return phone;
    }

    public Address getAddress() {
        return address;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof JournalEntry)) {
            return false;
        }
        JournalEntry e = (JournalEntry) o;
        return lastName.equals(e.lastName) && firstName.equals(e.firstName)
                && birthDate.equals(e.birthDate) && phone.equals(e.phone) && address.equals(e.address);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lastName, firstName, birthDate, phone, address);
    }

    @Override
    public String toString() {
        return lastName + " " + firstName + ", " + birthDate.format(Validator.DATE_FORMAT)
                + ", " + phone + ", " + address;
    }
}
