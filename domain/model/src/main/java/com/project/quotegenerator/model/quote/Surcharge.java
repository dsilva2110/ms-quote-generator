package com.project.quotegenerator.model.quote;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Surcharge(String concept, BigDecimal amount) {

    public Surcharge {
        Objects.requireNonNull(concept, "El concepto es obligatorio");
        Objects.requireNonNull(amount, "El valor es obligatorio");

        concept = concept.strip();
        amount = amount.setScale(2, RoundingMode.HALF_UP);

        if (concept.isEmpty()) {
            throw new IllegalArgumentException("El concepto no puede estar vacío");
        }
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("El valor no puede ser negativo");
        }
    }
}
