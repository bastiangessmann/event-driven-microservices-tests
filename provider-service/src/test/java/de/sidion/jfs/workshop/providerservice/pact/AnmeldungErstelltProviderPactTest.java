package de.sidion.jfs.workshop.providerservice.pact;

import au.com.dius.pact.provider.MessageAndMetadata;
import au.com.dius.pact.provider.PactVerifyProvider;
import au.com.dius.pact.provider.junit5.MessageTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactBroker;
import de.sidion.jfs.workshop.providerservice.Anmeldung;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Collections;

@Provider("AnmeldungService")
@PactBroker(url = "http://localhost:9292")
@QuarkusTest
class AnmeldungErstelltProviderPactTest {

    private ProviderVerifier<Anmeldung> providerVerifier;

    @BeforeEach
    void setUp(PactVerificationContext context) {
        context.setTarget(
                new MessageTestTarget(
                        Collections.singletonList(
                                AnmeldungErstelltProviderPactTest.class.getPackageName())));
    }

    @State("Anmeldung")
    public void createAnmeldungProviderState() {
        providerVerifier = new ProviderVerifier<>("AnmeldungErstellt", "Anmeldung");
    }

    @PactVerifyProvider("AnmeldungErstellt")
    public MessageAndMetadata anmeldungErstelltEvent() {
        return providerVerifier.toMessageAndMetadata();
    }

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void testTemplate(PactVerificationContext context) {
        context.verifyInteraction();
    }
}
