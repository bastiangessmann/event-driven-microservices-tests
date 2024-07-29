package de.sidion.jfs.workshop.consumerservice.bdd;

import static io.restassured.RestAssured.given;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import de.sidion.jfs.workshop.consumerservice.Person;
import de.sidion.jfs.workshop.consumerservice.PersonBean;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.smallrye.reactive.messaging.kafka.api.OutgoingKafkaRecordMetadata;
import io.smallrye.reactive.messaging.memory.InMemoryConnector;

import jakarta.inject.Inject;

import org.apache.kafka.common.header.internals.RecordHeaders;
import org.eclipse.microprofile.reactive.messaging.Message;
import org.eclipse.microprofile.reactive.messaging.spi.Connector;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

public class GreetingSteps {
    private static final Path EVENTS_PATH = Paths.get("src", "test", "resources", "events");
    private JsonNode header;
    private Person person;

    @Inject
    @Connector("smallrye-in-memory")
    InMemoryConnector connector;

    @Inject PersonBean personBean;

    private ObjectMapper getObjectMapper() {
        var objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        return objectMapper;
    }

    @Given("Event {word} mit Provider State {word} ist im Topic veröffentlicht")
    public void eventMitProviderStateIstImTopicVeroeffentlicht(String event, String providerState)
            throws IOException {
        var eventPath = EVENTS_PATH.resolve(event).resolve(providerState + ".json");
        var mapper = getObjectMapper();
        var eventJson = mapper.readTree(eventPath.toFile());

        var payload = eventJson.get("payload");
        // birthday hack
        if (payload.has("birthday")) {
            ((ObjectNode) payload)
                    .put("birthday", LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE));
        }
        person = mapper.readValue(payload.toString(), Person.class);
        header = eventJson.get("header");

        var messageMetadata = OutgoingKafkaRecordMetadata.builder().withKey(person.id());
        var recordHeaders = new RecordHeaders();
        Arrays.asList("contentType", "event", "service")
                .forEach(
                        key ->
                                recordHeaders.add(
                                        key,
                                        header.get(key).asText().getBytes(StandardCharsets.UTF_8)));
        messageMetadata.withHeaders(recordHeaders);
        var message = Message.of(person).addMetadata(messageMetadata.build());

        connector.source("person").send(message);
    }

    @When("Person wird empfangen und gespeichert")
    public void personWirdEmpfangen() {
        await().until(() -> personBean.get(person.id()).isPresent());
    }

    @When("Person wird per E-Mail-Adresse {word} gesucht")
    public void personIstGruessbar(String email) {
        assertThat(personBean.get(email)).isPresent();
    }

    @Then("{string} wird gegrüßt")
    public void personWirdGegruesst(String name) {
        await().until(() -> personBean.get(person.id()).isPresent());
        var response = given().when().get("/greeting?email=" + person.email()).body().prettyPrint();
        assertThat(response).isEqualTo("Hallo " + name + "!");
    }

    @Then("{string} wird zum Geburtstag gratuliert")
    public void personWirdZumGeburtstagGratuliert(String name) {
        await().until(() -> personBean.get(person.id()).isPresent());
        var response = given().when().get("/greeting?email=" + person.email()).body().prettyPrint();
        assertThat(response).isEqualTo("Alles Gute zum Geburtstag " + name + "!");
    }
}
