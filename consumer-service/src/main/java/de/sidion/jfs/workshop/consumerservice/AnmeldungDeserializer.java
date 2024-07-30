package de.sidion.jfs.workshop.consumerservice;

import io.quarkus.kafka.client.serialization.ObjectMapperDeserializer;

public class AnmeldungDeserializer extends ObjectMapperDeserializer<Anmeldung> {
    public AnmeldungDeserializer() {
        super(Anmeldung.class);
    }
}
