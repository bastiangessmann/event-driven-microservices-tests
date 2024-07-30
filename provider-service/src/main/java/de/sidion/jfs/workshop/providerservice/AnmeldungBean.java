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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Singleton
public class AnmeldungBean {

    @Channel("anmeldung")
    Emitter<Anmeldung> anmeldungEmitter;

    private final Map<String, Anmeldung> anmeldungen = new HashMap<>();

    public AnmeldungBean() {
        init();
    }

    public void add(Anmeldung anmeldung) {
        anmeldungen.put(anmeldung.person(), anmeldung);
    }

    public void remove(String person) {
        anmeldungen.remove(person);
    }

    public Anmeldung get(String person) {
        return anmeldungen.get(person);
    }

    public List<Anmeldung> getAnmeldungen() {
        return anmeldungen.values().stream().toList();
    }

    public void sendAnmeldungErstellt(Anmeldung anmeldung) {
        Log.info("Submitting Anmeldung with person: " + anmeldung.person());
        sendEvent(anmeldung, "AnmeldungErstellt");
    }

    private void sendEvent(Anmeldung anmeldung, String event) {

        var message =
                Message.of(anmeldung)
                        .addMetadata(
                                OutgoingKafkaRecordMetadata.<String>builder()
                                        .withKey("anmeldung")
                                        .withHeaders(
                                                new RecordHeaders()
                                                        .add(
                                                                "service",
                                                                "AnmeldungService"
                                                                        .getBytes(
                                                                                StandardCharsets
                                                                                        .UTF_8))
                                                        .add(
                                                                "event",
                                                                event.getBytes(
                                                                        StandardCharsets.UTF_8)))
                                        .build());
        message.ack().toCompletableFuture().orTimeout(10, TimeUnit.SECONDS).join();
        anmeldungEmitter.send(message);
    }

    private void init() {
        add(
                new Anmeldung(
                        "Jakob",
                        "TDD BDD",
                        "Stuttgart",
                        "2024.07.30",
                        "Wini"));
        add(
                new Anmeldung(
                        "Basti",
                        "TDD BDD",
                        "Stuttgart",
                        "2024.07.30",
                        "Wini"));
    }
}
