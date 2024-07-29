package de.sidion.jfs.workshop.consumerservice.pact;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;

import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.messaging.MessagePact;
import au.com.dius.pact.core.support.Result;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class ConsumerVerifier<T> {

    private static final Path EVENTS_PATH = Paths.get("src", "test", "resources", "events");

    private final String eventName;
    private final String providerState;
    private final Map<String, Object> header;
    private final T payload;
    private final TypeReference<T> tr = new TypeReference<>() {};
    private final ObjectMapper mapper;

    public ConsumerVerifier(final String eventName, final String providerState) {

        this.eventName = eventName;
        this.providerState = providerState;
        mapper = new ObjectMapper();
        final Path eventPath = EVENTS_PATH.resolve(eventName).resolve(providerState + ".json");

        final JsonNode event;
        try {
            event = mapper.readTree(eventPath.toFile());
        } catch (final IOException e) {
            header = null;
            payload = null;
            fail("Event " + eventName + " could not be read for provider State: " + providerState);
            return;
        }

        header = new HashMap<>();

        final JsonNode eventHeader = event.get("header");
        eventHeader
                .fieldNames()
                .forEachRemaining(name -> header.put(name, eventHeader.get(name).textValue()));

        payload = getPayload(event);
    }

    private T getPayload(JsonNode event) {
        try {
            return mapper.readValue(event.get("payload").toString(), tr);
        } catch (final IOException e) {
            fail(
                    "Event "
                            + eventName
                            + " with provider state could not be reade to value: "
                            + tr.getType());
            return null;
        }
    }

    public void verify(final V4Pact pact) {
        Result<MessagePact, String> messagePact = pact.asMessagePact();
        MessagePact unwrap = messagePact.unwrap();
        verify(unwrap);
    }

    public void verify(final MessagePact messagePact) {
        final byte[] pactMessage = messagePact.getMessages().getFirst().contentsAsBytes();
        final Map<String, Object> pactMetadata = messagePact.getMessages().getFirst().getMetadata();
        try {
            assertThat(mapper.readValue(pactMessage, tr)).isEqualTo(payload);
        } catch (IOException e) {
            fail("Not parsable json event " + eventName + " for provider State: " + providerState);
        }
        assertThat(pactMetadata).isEqualTo(header);
    }
}
