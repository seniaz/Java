package ua.kpi.lab2.journal.model;

import java.util.Objects;

/** Домашня адреса: вулиця, будинок, квартира (квартира може бути відсутня). */
public final class Address {

    private final String street;
    private final String house;
    private final String apartment;   // null — приватний будинок

    public Address(String street, String house, String apartment) {
        this.street = Validator.street(street);
        this.house = Validator.house(house);
        this.apartment = Validator.apartment(apartment);
    }

    public String getStreet() {
        return street;
    }

    public String getHouse() {
        return house;
    }

    public String getApartment() {
        return apartment;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Address)) {
            return false;
        }
        Address a = (Address) o;
        return street.equals(a.street) && house.equals(a.house) && Objects.equals(apartment, a.apartment);
    }

    @Override
    public int hashCode() {
        return Objects.hash(street, house, apartment);
    }

    @Override
    public String toString() {
        return street + ", буд. " + house + (apartment == null ? "" : ", кв. " + apartment);
    }
}
