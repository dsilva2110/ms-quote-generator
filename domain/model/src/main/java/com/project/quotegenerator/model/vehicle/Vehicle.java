package com.project.quotegenerator.model.vehicle;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public record Vehicle(String plate, int modelYear, BigDecimal commercialValue) {

    private static final Pattern PLATE_FORMAT = Pattern.compile("[A-Z]{3}[0-9]{3}");
    private static final int MIN_MODEL_YEAR = 1900;

    public Vehicle {
        Objects.requireNonNull(plate, "La placa es obligatoria");
        Objects.requireNonNull(commercialValue, "El valor comercial es obligatorio");

        plate = plate.strip().toUpperCase(Locale.ROOT);
        commercialValue = commercialValue.setScale(2, RoundingMode.HALF_UP);

        if (!PLATE_FORMAT.matcher(plate).matches()) {
            throw new IllegalArgumentException("La placa debe tener 3 letras y 3 números");
        }
        if (modelYear < MIN_MODEL_YEAR) {
            throw new IllegalArgumentException("El modelo no puede ser anterior a " + MIN_MODEL_YEAR);
        }
        if (commercialValue.signum() <= 0) {
            throw new IllegalArgumentException("El valor comercial debe ser mayor que cero");
        }
    }

    public int ageInYear(int year) {
        return Math.max(0, year - modelYear);
    }
}
