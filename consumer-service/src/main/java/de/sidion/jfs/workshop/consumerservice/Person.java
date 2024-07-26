package de.sidion.jfs.workshop.consumerservice;

import java.time.LocalDate;

public record Person(
        Long id,
        String surname,
        String forename,
        String email,
        String phone,
        LocalDate birthday,
        String programmingLanguage) {}
