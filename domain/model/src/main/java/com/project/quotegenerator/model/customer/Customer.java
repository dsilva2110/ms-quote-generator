package com.project.quotegenerator.model.customer;

import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;

public record Customer(String documentNumber, String name, LocalDate birthDate) {

    public Customer {
        Objects.requireNonNull(documentNumber, "El documento es obligatorio");
        Objects.requireNonNull(name, "El nombre es obligatorio");
        Objects.requireNonNull(birthDate, "La fecha de nacimiento es obligatoria");

        documentNumber = documentNumber.strip();
        name = name.strip();

        if (documentNumber.isEmpty()) {
            throw new IllegalArgumentException("El documento no puede estar vacío");
        }
        if (name.isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
    }

    public int ageAt(LocalDate date) {
        return Period.between(birthDate, date).getYears();
    }
}
