package com.project.quotegenerator.model.quote;

import com.project.quotegenerator.model.customer.Customer;
import com.project.quotegenerator.model.vehicle.Vehicle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QuoteTest {

    private static final LocalDate DATE = LocalDate.of(2026, 11, 30);
    private static final Customer CUSTOMER = new Customer("123", "Ana", LocalDate.of(2000, 6, 15));
    private static final Vehicle VEHICLE = new Vehicle("ABC123", 2020, new BigDecimal("50000000"));
    private static final BigDecimal PREMIUM = new BigDecimal("1000000");
    private static final Surcharge YOUNG = new Surcharge("Joven", new BigDecimal("150000"));
    private static final Surcharge OLD = new Surcharge("Antiguo", new BigDecimal("50000.50"));

    private static Quote base() {
        return Quote.withoutSurcharges(CUSTOMER, VEHICLE, DATE, PREMIUM);
    }

    @Test
    void totalPremiumIsBaseWithoutSurcharges() {
        assertEquals(List.of(), base().surcharges());
        assertEquals(new BigDecimal("1000000.00"), base().totalPremium());
    }

    @Test
    void addsSurchargesToBasePremium() {
        assertEquals(new BigDecimal("1200000.50"),
                base().withSurcharge(YOUNG).withSurcharge(OLD).totalPremium());
    }

    @Test
    void withSurchargeKeepsOriginalAndOrder() {
        Quote original = base();
        Quote updated = original.withSurcharge(YOUNG).withSurcharge(OLD);

        assertEquals(base(), original);
        assertEquals(new Quote(CUSTOMER, VEHICLE, DATE, PREMIUM, List.of(YOUNG, OLD)), updated);
    }

    @Test
    void changingInputListDoesNotAffectQuote() {
        List<Surcharge> input = new ArrayList<>(List.of(YOUNG));
        Quote quote = new Quote(CUSTOMER, VEHICLE, DATE, PREMIUM, input);

        input.add(OLD);

        assertEquals(List.of(YOUNG), quote.surcharges());
    }

    @Test
    void exposedListIsUnmodifiable() {
        List<Surcharge> surcharges = base().surcharges();
        assertThrows(UnsupportedOperationException.class, () -> surcharges.add(YOUNG));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1"})
    void rejectsNonPositiveBasePremium(String amount) {
        BigDecimal premium = new BigDecimal(amount);
        assertThrows(IllegalArgumentException.class,
                () -> Quote.withoutSurcharges(CUSTOMER, VEHICLE, DATE, premium));
    }

    @Test
    void validatesBirthDateAgainstQuoteDate() {
        Customer bornAfter = new Customer("1", "Luz", DATE.plusDays(1));
        assertThrows(IllegalArgumentException.class,
                () -> Quote.withoutSurcharges(bornAfter, VEHICLE, DATE, PREMIUM));
        Customer bornSameDay = new Customer("1", "Luz", DATE);
        assertEquals(bornSameDay, Quote.withoutSurcharges(bornSameDay, VEHICLE, DATE, PREMIUM).customer());
    }

    @Test
    void rejectsNulls() {
        List<Surcharge> empty = List.of();
        List<Surcharge> withNull = Collections.singletonList(null);
        Quote quote = base();
        assertThrows(NullPointerException.class, () -> new Quote(null, VEHICLE, DATE, PREMIUM, empty));
        assertThrows(NullPointerException.class, () -> new Quote(CUSTOMER, null, DATE, PREMIUM, empty));
        assertThrows(NullPointerException.class, () -> new Quote(CUSTOMER, VEHICLE, null, PREMIUM, empty));
        assertThrows(NullPointerException.class, () -> new Quote(CUSTOMER, VEHICLE, DATE, null, empty));
        assertThrows(NullPointerException.class, () -> new Quote(CUSTOMER, VEHICLE, DATE, PREMIUM, null));
        assertThrows(NullPointerException.class, () -> new Quote(CUSTOMER, VEHICLE, DATE, PREMIUM, withNull));
        assertThrows(NullPointerException.class, () -> quote.withSurcharge(null));
    }
}
