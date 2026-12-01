package com.project.quotegenerator.model.quote;

import java.util.List;
import java.util.function.Function;

public final class SurchargeEngine {

    private SurchargeEngine() {
    }

    public static Function<Quote, Quote> combine(List<Function<Quote, Quote>> rules) {
        return rules.stream()
                .reduce(Function.identity(),
                        (accumulated, next) -> accumulated.andThen(next));
    }
}
