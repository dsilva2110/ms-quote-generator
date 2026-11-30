package com.project.quotegenerator.model.vehicle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VehicleTest {

    private static final BigDecimal VALUE = new BigDecimal("50000000");

    @Test
    void normalizesPlateAndValue() {
        assertEquals(new Vehicle("ABC123", 2020, VALUE),
                new Vehicle(" abc123 ", 2020, new BigDecimal("50000000.00")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "AB123", "ABC12", "123ABC", "ABC1234"})
    void rejectsPlatesWithInvalidFormat(String plate) {
        assertThrows(IllegalArgumentException.class, () -> new Vehicle(plate, 2020, VALUE));
    }

    @Test
    void validatesModelYearLimit() {
        assertThrows(IllegalArgumentException.class, () -> new Vehicle("ABC123", 1899, VALUE));
        assertEquals(1900, new Vehicle("ABC123", 1900, VALUE).modelYear());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "0.004"})
    void rejectsNonPositiveValue(String amount) {
        BigDecimal invalid = new BigDecimal(amount);
        assertThrows(IllegalArgumentException.class, () -> new Vehicle("ABC123", 2020, invalid));
    }

    @Test
    void rejectsNulls() {
        assertThrows(NullPointerException.class, () -> new Vehicle(null, 2020, VALUE));
        assertThrows(NullPointerException.class, () -> new Vehicle("ABC123", 2020, null));
    }

    @ParameterizedTest
    @CsvSource({"2026,6", "2020,0", "2019,0"})
    void calculatesAgeNeverBelowZero(int year, int expected) {
        assertEquals(expected, new Vehicle("ABC123", 2020, VALUE).ageInYear(year));
    }
}
