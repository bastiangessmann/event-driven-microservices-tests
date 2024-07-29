package de.sidion.jfs.workshop.providerservice.pact;

import au.com.dius.pact.provider.MessageAndMetadata;
import au.com.dius.pact.provider.PactVerifyProvider;
import au.com.dius.pact.provider.junit5.MessageTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactBroker;

import de.sidion.jfs.workshop.providerservice.Person;

import io.quarkus.test.junit.QuarkusTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Collections;

@Provider("provider-service")
@PactBroker(url = "http://localhost:9292")
@QuarkusTest
class PersonChangedProviderPactTest {

    private ProviderVerifier<Person> providerVerifier;

    @BeforeEach
    void setUp(PactVerificationContext context) {
        context.setTarget(
                new MessageTestTarget(
                        Collections.singletonList(
                                PersonChangedProviderPactTest.class.getPackageName())));
    }

    @State("Person")
    public void createPersonProviderState() {
        providerVerifier = new ProviderVerifier<>("PersonChanged", "Person");
    }

    @State("PersonWithBirthday")
    public void createPersonWithBirthdayProviderState() {
        providerVerifier = new ProviderVerifier<>("PersonChanged", "PersonWithBirthday");
    }

    @PactVerifyProvider("PersonChanged")
    public MessageAndMetadata personChangedEvent() {
        return providerVerifier.toMessageAndMetadata();
    }

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void testTemplate(PactVerificationContext context) {
        context.verifyInteraction();
    }
}
