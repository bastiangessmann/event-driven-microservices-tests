package de.sidion.jfs.workshop.providerservice;

import io.quarkus.logging.Log;
import io.smallrye.reactive.messaging.kafka.api.OutgoingKafkaRecordMetadata;

import jakarta.inject.Singleton;

import org.apache.kafka.common.header.internals.RecordHeaders;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Message;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Singleton
public class PersonBean {

    @Channel("person")
    Emitter<Person> personEmitter;

    private final Map<Long, Person> persons = new HashMap<>();

    public PersonBean() {
        init();
    }

    public void add(Person person) {
        persons.put(person.id(), person);
    }

    public void remove(Long id) {
        persons.remove(id);
    }

    public Person get(Long id) {
        return persons.get(id);
    }

    public List<Person> getPersons() {
        return persons.values().stream().toList();
    }

    public void sendPersonChanged(Person person) {
        Log.info("Submitting Person with id: " + person.id());
        sendEvent(person, "PersonChanged");
    }

    private void sendEvent(Person person, String event) {

        var message =
                Message.of(person)
                        .addMetadata(
                                OutgoingKafkaRecordMetadata.<String>builder()
                                        .withKey("person")
                                        .withHeaders(
                                                new RecordHeaders()
                                                        .add(
                                                                "service",
                                                                "provider-service"
                                                                        .getBytes(
                                                                                StandardCharsets
                                                                                        .UTF_8))
                                                        .add(
                                                                "event",
                                                                event.getBytes(
                                                                        StandardCharsets.UTF_8)))
                                        .build());
        message.ack().toCompletableFuture().orTimeout(10, TimeUnit.SECONDS).join();
        personEmitter.send(message);
    }

    private void init() {
        add(
                new Person(
                        1L,
                        "Voss",
                        "Michael",
                        "michael.voss@sidion.de",
                        "0176 333222",
                        LocalDate.of(1983, 2, 15),
                        "Java"));
        add(
                new Person(
                        2L,
                        "Bittner",
                        "Winfried",
                        "winfried.bittner@sidion.de",
                        "0176 555444",
                        LocalDate.now().minusYears(41),
                        "Python"));
        add(
                new Person(
                        3L,
                        "Drakulic",
                        "Aleksandar",
                        "aleksandar" + ".drakulic@sidion.de",
                        "0176 333222",
                        LocalDate.of(1985, 12, 24),
                        "C#"));
    }
}
