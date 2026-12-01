package com.project.quotegenerator.model.quote;

import com.project.quotegenerator.model.customer.Customer;
import com.project.quotegenerator.model.vehicle.Vehicle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class SurchargeRulesTest {

    private static Quote quote(String birthDate, int modelYear, String commercialValue) {
        return Quote.withoutSurcharges(
                new Customer("123", "Ana", LocalDate.parse(birthDate)),
                new Vehicle("ABC123", modelYear, new BigDecimal(commercialValue)),
                LocalDate.of(2026, 12, 1), new BigDecimal("1000000"));
    }

    private static Surcharge surcharge(String concept, String amount) {
        return new Surcharge(concept, new BigDecimal(amount));
    }

    @Test
    void youngCustomerAddsSurchargeWithoutChangingOriginal() {
        Quote original = quote("2001-12-02", 2024, "50000000");

        assertEquals(List.of(surcharge("Cliente joven", "150000")),
                SurchargeRules.youngCustomer().apply(original).surcharges());
        assertEquals(List.of(), original.surcharges());
    }

    @Test
    void youngCustomerDoesNotApplyAtExactLimit() {
        Quote original = quote("2001-12-01", 2024, "50000000");
        assertSame(original, SurchargeRules.youngCustomer().apply(original));
    }

    @Test
    void oldVehicleAddsSurcharge() {
        assertEquals(List.of(surcharge("Vehículo antiguo", "100000")),
                SurchargeRules.oldVehicle().apply(quote("1990-01-01", 2015, "50000000")).surcharges());
    }

    @Test
    void oldVehicleDoesNotApplyAtExactLimit() {
        Quote original = quote("1990-01-01", 2016, "50000000");
        assertSame(original, SurchargeRules.oldVehicle().apply(original));
    }

    @Test
    void highValueAddsSurcharge() {
        assertEquals(List.of(surcharge("Alto valor comercial", "50000")),
                SurchargeRules.highValue().apply(quote("1990-01-01", 2024, "100000000.01")).surcharges());
    }

    @Test
    void highValueDoesNotApplyAtExactLimit() {
        Quote original = quote("1990-01-01", 2024, "100000000");
        assertSame(original, SurchargeRules.highValue().apply(original));
    }

    @ParameterizedTest
    @CsvSource({
            "1990-01-01, 2024, 50000000, 1000000.00",
            "2005-01-01, 2024, 50000000, 1150000.00",
            "2005-01-01, 2010, 50000000, 1250000.00",
            "2005-01-01, 2010, 150000000, 1300000.00"})
    void allRulesCalculateTotal(String birthDate, int modelYear, String value, BigDecimal expected) {
        Quote result = SurchargeEngine.combine(SurchargeRules.all())
                .apply(quote(birthDate, modelYear, value));
        assertEquals(expected, result.totalPremium());
    }
}
