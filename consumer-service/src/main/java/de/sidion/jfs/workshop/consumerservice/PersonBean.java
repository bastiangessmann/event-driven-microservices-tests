package de.sidion.jfs.workshop.consumerservice;

import jakarta.inject.Singleton;

import java.util.*;

@Singleton
public class PersonBean {

    private final Map<Long, Person> persons = new HashMap<>();

    public Optional<Person> get(Long id) {
        return Optional.ofNullable(Objects.nonNull(id) ? persons.get(id) : null);
    }

    public Optional<Person> get(String email) {
        return persons.values().stream().filter(p -> p.email().equals(email)).findFirst();
    }

    public void add(Person person) {
        persons.put(person.id(), person);
    }

    public void remove(Long id) {
        persons.remove(id);
    }

    public List<Person> getPersons() {
        return persons.values().stream().toList();
    }
}
