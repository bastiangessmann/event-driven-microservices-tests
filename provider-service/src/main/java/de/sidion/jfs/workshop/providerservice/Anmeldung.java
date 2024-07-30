package de.sidion.jfs.workshop.providerservice;

public record Anmeldung(
        String person,
        String workshop,
        String ort,
        String datum,
        String referent
) {
}