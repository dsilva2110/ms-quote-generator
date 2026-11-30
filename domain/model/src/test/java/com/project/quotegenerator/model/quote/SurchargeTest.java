package com.project.quotegenerator.model.quote;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SurchargeTest {

    @Test
    void normalizesConceptAndAmount() {
        assertEquals(new Surcharge("Joven", new BigDecimal("10")),
                new Surcharge(" Joven ", new BigDecimal("10.00")));
    }

    @Test
    void acceptsZeroAndRejectsNegatives() {
        assertEquals(0, new Surcharge("Joven", BigDecimal.ZERO).amount().signum());
        BigDecimal negative = new BigDecimal("-0.01");
        assertThrows(IllegalArgumentException.class, () -> new Surcharge("Joven", negative));
    }

    @Test
    void rejectsBlankConceptAndNulls() {
        assertThrows(IllegalArgumentException.class, () -> new Surcharge(" ", BigDecimal.ONE));
        assertThrows(NullPointerException.class, () -> new Surcharge(null, BigDecimal.ONE));
        assertThrows(NullPointerException.class, () -> new Surcharge("Joven", null));
    }
}
