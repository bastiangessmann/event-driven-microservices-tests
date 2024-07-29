package de.sidion.jfs.workshop.providerservice.pact;

import static org.junit.jupiter.api.Assertions.fail;

import au.com.dius.pact.provider.MessageAndMetadata;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class ProviderVerifier<T> {

    private static final Path EVENTS_PATH = Paths.get("src", "test", "resources", "events");

    private final String eventName;
    private final String providerState;
    private final Map<String, Object> header;
    private final T payload;
    private final ObjectMapper mapper;
    private final TypeReference<T> tr = new TypeReference<>() {};

    public ProviderVerifier(final String eventName, final String providerState) {

        this.eventName = eventName;
        this.providerState = providerState;
        mapper = getStrictedObjectMapper();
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

    public MessageAndMetadata toMessageAndMetadata() {
        try {
            return new MessageAndMetadata(mapper.writeValueAsBytes(payload), header);
        } catch (JsonProcessingException e) {
            fail(
                    "MessageAndMetadata could not be created for Event "
                            + eventName
                            + " and provider State: "
                            + providerState);
            return null;
        }
    }

    private ObjectMapper getStrictedObjectMapper() {

        final ObjectMapper strictedMapper = new ObjectMapper();
        strictedMapper.configure(DeserializationFeature.FAIL_ON_IGNORED_PROPERTIES, true);
        strictedMapper.configure(DeserializationFeature.FAIL_ON_INVALID_SUBTYPE, true);
        strictedMapper.configure(DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY, true);
        strictedMapper.configure(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES, true);
        strictedMapper.configure(DeserializationFeature.FAIL_ON_NULL_CREATOR_PROPERTIES, true);
        strictedMapper.configure(DeserializationFeature.FAIL_ON_TRAILING_TOKENS, true);
        return strictedMapper;
    }
}
