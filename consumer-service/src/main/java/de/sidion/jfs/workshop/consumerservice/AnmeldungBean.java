package de.sidion.jfs.workshop.consumerservice;

import jakarta.inject.Singleton;

import java.util.*;

@Singleton
public class AnmeldungBean {

    private final Map<String, Anmeldung> anmeldungen = new HashMap<>();

    public Optional<Anmeldung> get(String person) {
        return anmeldungen.values().stream().filter(a -> a.person().equals(person)).findFirst();
    }

    public void add(Anmeldung anmeldung) {
        anmeldungen.put(anmeldung.person(), anmeldung);
    }

    public void remove(String person) {
        anmeldungen.remove(person);
    }

    public List<Anmeldung> getAnmeldungen() {
        return anmeldungen.values().stream().toList();
    }
}
