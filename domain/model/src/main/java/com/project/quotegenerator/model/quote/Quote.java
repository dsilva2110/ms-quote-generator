package com.project.quotegenerator.model.quote;

import com.project.quotegenerator.model.customer.Customer;
import com.project.quotegenerator.model.vehicle.Vehicle;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public record Quote(Customer customer, Vehicle vehicle, LocalDate date,
                    BigDecimal basePremium, List<Surcharge> surcharges) {

    public Quote {
        Objects.requireNonNull(customer, "El cliente es obligatorio");
        Objects.requireNonNull(vehicle, "El vehículo es obligatorio");
        Objects.requireNonNull(date, "La fecha es obligatoria");
        Objects.requireNonNull(basePremium, "La prima base es obligatoria");
        Objects.requireNonNull(surcharges, "Los recargos son obligatorios; usa una lista vacía");

        basePremium = basePremium.setScale(2, RoundingMode.HALF_UP);
        //si quien llama cambia la lista, esta cotización no cambia.
        surcharges = List.copyOf(surcharges);

        if (basePremium.signum() <= 0) {
            throw new IllegalArgumentException("La prima base debe ser mayor que cero");
        }
        if (customer.birthDate().isAfter(date)) {
            throw new IllegalArgumentException("El cliente no puede nacer después de la cotización");
        }
    }

    public static Quote withoutSurcharges(Customer customer, Vehicle vehicle, LocalDate date,
                                          BigDecimal basePremium) {
        return new Quote(customer, vehicle, date, basePremium, List.of());
    }


    public Quote withSurcharge(Surcharge surcharge) {
        Objects.requireNonNull(surcharge, "El recargo es obligatorio");
        // no se modifica mas se crea una nueva
        return new Quote(customer, vehicle, date, basePremium,
                Stream.concat(surcharges.stream(), Stream.of(surcharge)).toList());
    }

    public BigDecimal totalPremium() {
        return surcharges.stream()
                .map(Surcharge::amount)
                .reduce(basePremium, BigDecimal::add);
    }
}
