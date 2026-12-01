package com.project.quotegenerator.model.quote;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public final class SurchargeRules {

    private static final int YOUNG_CUSTOMER_AGE_LIMIT = 25;
    private static final int OLD_VEHICLE_AGE_LIMIT = 10;
    private static final BigDecimal HIGH_VALUE_LIMIT = new BigDecimal("100000000");

    private static final BigDecimal YOUNG_CUSTOMER_RATE = new BigDecimal("0.15");
    private static final BigDecimal OLD_VEHICLE_RATE = new BigDecimal("0.10");
    private static final BigDecimal HIGH_VALUE_RATE = new BigDecimal("0.05");

    private static final Function<BigDecimal, Function<Quote, BigDecimal>> PERCENTAGE_OF_BASE =
            rate -> quote -> quote.basePremium().multiply(rate);

    private SurchargeRules() {
    }

    public static List<Function<Quote, Quote>> all() {
        return List.of(youngCustomer(), oldVehicle(), highValue());
    }

    public static Function<Quote, Quote> youngCustomer() {
        return addSurchargeWhen(SurchargeRules::isYoungCustomer,
                "Cliente joven", PERCENTAGE_OF_BASE.apply(YOUNG_CUSTOMER_RATE));
    }

    public static Function<Quote, Quote> oldVehicle() {
        return addSurchargeWhen(SurchargeRules::isOldVehicle,
                "Vehículo antiguo", PERCENTAGE_OF_BASE.apply(OLD_VEHICLE_RATE));
    }

    public static Function<Quote, Quote> highValue() {
        return addSurchargeWhen(SurchargeRules::isHighValue,
                "Alto valor comercial", PERCENTAGE_OF_BASE.apply(HIGH_VALUE_RATE));
    }

    private static boolean isYoungCustomer(Quote quote) {
        return quote.customer().ageAt(quote.date()) < YOUNG_CUSTOMER_AGE_LIMIT;
    }

    private static boolean isOldVehicle(Quote quote) {
        return quote.vehicle().ageInYear(quote.date().getYear()) > OLD_VEHICLE_AGE_LIMIT;
    }

    private static boolean isHighValue(Quote quote) {
        return quote.vehicle().commercialValue().compareTo(HIGH_VALUE_LIMIT) > 0;
    }

    private static Function<Quote, Quote> addSurchargeWhen(Predicate<Quote> condition, String concept,
                                                           Function<Quote, BigDecimal> calculateAmount) {
        return quote -> {
            if (!condition.test(quote)) {
                return quote;
            }
            BigDecimal amount = calculateAmount.apply(quote);
            return quote.withSurcharge(new Surcharge(concept, amount));
        };
    }
}
