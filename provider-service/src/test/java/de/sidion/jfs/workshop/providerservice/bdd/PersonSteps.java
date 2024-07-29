package de.sidion.jfs.workshop.providerservice.bdd;

import static io.restassured.RestAssured.given;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import de.sidion.jfs.workshop.providerservice.Person;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.ContentType;
import io.smallrye.reactive.messaging.kafka.api.OutgoingKafkaRecordMetadata;
import io.smallrye.reactive.messaging.memory.InMemoryConnector;
import io.smallrye.reactive.messaging.memory.InMemorySink;

import jakarta.inject.Inject;

import org.eclipse.microprofile.reactive.messaging.Message;
import org.eclipse.microprofile.reactive.messaging.spi.Connector;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Optional;

public class PersonSteps {

    private static final Path EVENTS_PATH = Paths.get("src", "test", "resources", "events");
    private static final Path PAYLOAD_PATH = Paths.get("src", "test", "resources", "payload");

    @Inject
    @Connector("smallrye-in-memory")
    InMemoryConnector connector;

    private ObjectMapper objectMapper;

    private Person personPayload;
    private Optional<? extends Message<Person>> receivedEvent;

    private ObjectMapper getObjectMapper() {
        if (objectMapper == null) {
            objectMapper = new ObjectMapper();
            objectMapper.registerModule(new JavaTimeModule());
        }
        return objectMapper;
    }

    @Given("{word} ist geladen")
    public void personIstGeladen(String payload) throws IOException {
        personPayload =
                getObjectMapper()
                        .readValue(PAYLOAD_PATH.resolve(payload + ".json").toFile(), Person.class);
    }

    @When("Person wird gespeichert")
    public void personWirdGespeichert() throws IOException {
        JsonNode jsonNode = getObjectMapper().valueToTree(personPayload);
        String response =
                given().accept(ContentType.JSON)
                        .contentType(ContentType.JSON)
                        .body(jsonNode)
                        .when()
                        .post("/person")
                        .body()
                        .prettyPrint();
        Person personSaved =
                getObjectMapper()
                        .readValue(response.getBytes(StandardCharsets.UTF_8), Person.class);
        assertThat(personSaved.forename()).isEqualTo(personPayload.forename());
    }

    @Then("Person wird veröffentlicht")
    public void personWirdVeroeffentlicht() {
        InMemorySink<Person> personOut = connector.sink("person");
        receivedEvent =
                personOut.received().stream()
                        .filter(e -> personPayload.equals(e.getPayload()))
                        .findFirst();
        assertThat(receivedEvent).isPresent();
    }

    @Then("Event {word} mit Provider State {word} entspricht dem gültigen Format")
    public void eventEntsprichtDemGueltigenFormat(String event, String providerState)
            throws IOException {
        var eventPath = EVENTS_PATH.resolve(event).resolve(providerState + ".json");
        var mapper = new ObjectMapper();
        var eventJson = mapper.readTree(eventPath.toFile());
        assertThat(receivedEvent).isPresent();

        // payload
        var payload = eventJson.get("payload");
        var person = mapper.readValue(payload.toString(), Person.class);
        var receivedEventPayload = receivedEvent.get().getPayload();
        assertThat(person).isEqualTo(receivedEventPayload);

        // header
        var header = eventJson.get("header");
        var receivedEventHeader =
                receivedEvent.get().getMetadata(OutgoingKafkaRecordMetadata.class);
        assertThat(receivedEventHeader).isPresent();
        assertThat(Arrays.asList("event", "service"))
                .allMatch(
                        e ->
                                header.get(e)
                                        .asText()
                                        .equals(
                                                new String(
                                                        receivedEventHeader
                                                                .get()
                                                                .getHeaders()
                                                                .lastHeader(e)
                                                                .value(),
                                                        StandardCharsets.UTF_8)));
    }
}
