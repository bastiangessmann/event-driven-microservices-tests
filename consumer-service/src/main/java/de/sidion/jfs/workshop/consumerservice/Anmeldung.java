package de.sidion.jfs.workshop.consumerservice;

import java.time.LocalDate;

public record Anmeldung(
        String person,
        String workshop,
        String ort,
        LocalDate datum,
        String referent
) {
}