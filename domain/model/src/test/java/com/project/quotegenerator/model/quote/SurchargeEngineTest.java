package com.project.quotegenerator.model.quote;

import com.project.quotegenerator.model.customer.Customer;
import com.project.quotegenerator.model.vehicle.Vehicle;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class SurchargeEngineTest {

    private static final Quote QUOTE = Quote.withoutSurcharges(
            new Customer("123", "Ana", LocalDate.of(1990, 1, 1)),
            new Vehicle("ABC123", 2024, new BigDecimal("50000000")),
            LocalDate.of(2026, 12, 1), new BigDecimal("1000000"));
    private static final Surcharge FIRST = new Surcharge("Primero", new BigDecimal("10"));
    private static final Surcharge SECOND = new Surcharge("Segundo", new BigDecimal("20"));

    private final Function<Quote, Quote> addFirst = quote -> quote.withSurcharge(FIRST);
    private final Function<Quote, Quote> addSecond = quote -> quote.withSurcharge(SECOND);

    @Test
    void emptyListReturnsSameQuote() {
        assertSame(QUOTE, SurchargeEngine.combine(List.of()).apply(QUOTE));
    }

    @Test
    void appliesRulesInListOrder() {
        assertEquals(List.of(FIRST, SECOND),
                SurchargeEngine.combine(List.of(addFirst, addSecond)).apply(QUOTE).surcharges());
    }

    @Test
    void andThenAndComposeApplyInOppositeOrder() {
        assertEquals(List.of(FIRST, SECOND), addFirst.andThen(addSecond).apply(QUOTE).surcharges());
        assertEquals(List.of(SECOND, FIRST), addFirst.compose(addSecond).apply(QUOTE).surcharges());
    }
}
