package de.sidion.jfs.workshop.providerservice.bdd;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import de.sidion.jfs.workshop.providerservice.Anmeldung;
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

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

public class AnmeldungSteps {

    private static final Path EVENTS_PATH = Paths.get("src", "test", "resources", "events");
    private static final Path PAYLOAD_PATH = Paths.get("src", "test", "resources", "payload");

    @Inject
    @Connector("smallrye-in-memory")
    InMemoryConnector connector;

    private ObjectMapper objectMapper;

    private Anmeldung anmeldungPayload;
    private Optional<? extends Message<Anmeldung>> receivedEvent;

    private ObjectMapper getObjectMapper() {
        if (objectMapper == null) {
            objectMapper = new ObjectMapper();
            objectMapper.registerModule(new JavaTimeModule());
        }
        return objectMapper;
    }

    @Then("Anmeldung wird veröffentlicht")
    public void anmeldungWirdVeroeffentlicht() {
        InMemorySink<Anmeldung> anmeldungOut = connector.sink("anmeldung");
        receivedEvent =
                anmeldungOut.received().stream()
                        .filter(e -> anmeldungPayload.equals(e.getPayload()))
                        .findFirst();
        assertThat(receivedEvent).isPresent();
    }

    @Then("Event {word} mit Provider State {word} entspricht dem gültigen Format.")
    public void eventEntsprichtDemGueltigenFormat(String event, String providerState)
            throws IOException {
        var eventPath = EVENTS_PATH.resolve(event).resolve(providerState + ".json");
        var mapper = getObjectMapper();
        var eventJson = mapper.readTree(eventPath.toFile());
        assertThat(receivedEvent).isPresent();

        // payload
        var payload = eventJson.get("payload");
        var anmeldung = mapper.readValue(payload.toString(), Person.class);
        var receivedEventPayload = receivedEvent.get().getPayload();
        assertThat(anmeldung).isEqualTo(receivedEventPayload);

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

    @Given("Workshop {word} ist geladen")
    public void personIstGeladen(String payload) throws IOException {
        anmeldungPayload =
                getObjectMapper()
                        .readValue(PAYLOAD_PATH.resolve(payload + ".json").toFile(), Anmeldung.class);
    }

    @When("Anmeldung wird erfasst")
    public void anmeldungWirdErfasst() throws IOException {
        JsonNode jsonNode = getObjectMapper().valueToTree(anmeldungPayload);
        String response =
                given().accept(ContentType.JSON)
                        .contentType(ContentType.JSON)
                        .body(jsonNode)
                        .when()
                        .post("/anmeldung")
                        .body()
                        .prettyPrint();
        Anmeldung anmeldungErstellt =
                getObjectMapper()
                        .readValue(response.getBytes(StandardCharsets.UTF_8), Anmeldung.class);
        assertThat(anmeldungErstellt.person()).isEqualTo(anmeldungPayload.person());
    }
}
