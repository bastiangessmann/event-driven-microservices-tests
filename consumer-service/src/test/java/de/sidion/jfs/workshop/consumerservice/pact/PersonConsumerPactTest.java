package de.sidion.jfs.workshop.consumerservice.pact;

import static au.com.dius.pact.consumer.dsl.LambdaDsl.newJsonBody;

import au.com.dius.pact.consumer.MessagePactBuilder;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.consumer.junit5.ProviderType;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.time.LocalDate;
import java.util.Map;

@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(pactVersion = PactSpecVersion.V4, providerType = ProviderType.ASYNCH)
public class PersonConsumerPactTest {
    private static final String PROVIDER_NAME = "provider-service";
    private static final String CONSUMER_NAME = "consumer-service";

    @Pact(provider = PROVIDER_NAME, consumer = CONSUMER_NAME)
    public V4Pact createPersonPact(MessagePactBuilder builder) {
        var payload =
                newJsonBody(
                                root ->
                                        root.integerType("id", 1)
                                                .stringType("surname", "Adam")
                                                .stringType("forename", "Helena")
                                                .stringType("email", "helena.adam@sidion.de")
                                                .stringType("phone", "+49 1234 56789")
                                                .stringType("programmingLanguage", "Java"))
                        .build();
        var header = Map.of("event", "PersonChanged", "service", "provider-service");
        return builder.given("Person")
                .expectsToReceive("PersonChanged")
                .withMetadata(header)
                .withContent(payload)
                .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(pactMethod = "createPersonPact")
    public void testConsumptionPerson(V4Pact pact) {
        new ConsumerVerifier<>("PersonChanged", "Person").verify(pact);
    }

    @Pact(provider = PROVIDER_NAME, consumer = CONSUMER_NAME)
    public V4Pact createPersonWithBirthdayPact(MessagePactBuilder builder) {
        var payload =
                newJsonBody(
                                root ->
                                        root.integerType("id", 1)
                                                .stringType("surname", "Adam")
                                                .stringType("forename", "Helena")
                                                .stringType("email", "helena.adam@sidion.de")
                                                .stringType("phone", "+49 1234 56789")
                                                .date(
                                                        "birthday",
                                                        "yyyy-MM-dd",
                                                        LocalDate.of(1984, 8, 6))
                                                .stringType("programmingLanguage", "Java"))
                        .build();
        var header = Map.of("event", "PersonChanged", "service", "provider-service");
        return builder.given("PersonWithBirthday")
                .expectsToReceive("PersonChanged")
                .withMetadata(header)
                .withContent(payload)
                .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(pactMethod = "createPersonWithBirthdayPact")
    public void testConsumptionPersonWithBirthday(V4Pact pact) {
        new ConsumerVerifier<>("PersonChanged", "PersonWithBirthday").verify(pact);
    }
}
