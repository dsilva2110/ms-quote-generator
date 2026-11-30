package com.project.quotegenerator.model.customer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CustomerTest {

    private static final LocalDate BIRTH_DATE = LocalDate.of(2000, 6, 15);

    @Test
    void stripsTextFields() {
        assertEquals(new Customer("123", "Ana", BIRTH_DATE), new Customer(" 123 ", " Ana ", BIRTH_DATE));
    }

    @ParameterizedTest
    @CsvSource({"2026-06-14,25", "2026-06-15,26", "2026-06-16,26"})
    void calculatesAgeAroundBirthday(LocalDate date, int expected) {
        assertEquals(expected, new Customer("123", "Ana", BIRTH_DATE).ageAt(date));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void rejectsBlankTexts(String blank) {
        assertThrows(IllegalArgumentException.class, () -> new Customer(blank, "Ana", BIRTH_DATE));
        assertThrows(IllegalArgumentException.class, () -> new Customer("123", blank, BIRTH_DATE));
    }

    @Test
    void rejectsNulls() {
        assertThrows(NullPointerException.class, () -> new Customer(null, "Ana", BIRTH_DATE));
        assertThrows(NullPointerException.class, () -> new Customer("123", null, BIRTH_DATE));
        assertThrows(NullPointerException.class, () -> new Customer("123", "Ana", null));
    }
}
