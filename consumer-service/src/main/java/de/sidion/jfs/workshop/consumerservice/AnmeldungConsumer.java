package de.sidion.jfs.workshop.consumerservice;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.reactive.messaging.Incoming;

import java.util.Objects;

@ApplicationScoped
public class AnmeldungConsumer {

    @Inject AnmeldungBean anmeldungBean;

    @Incoming("anmeldung")
    @Transactional
    public void consumeAnmeldungEvent(Anmeldung anmeldung) {
        if (Objects.nonNull(anmeldung)) {
            Log.infov(
                    "consumeAnmeldungErstelltEvent: {0} {1} - {2}",
                    anmeldung.person(), anmeldung.workshop(), anmeldung.referent());
            anmeldungBean.add(anmeldung);
        } else {
            Log.info("Anmeldung is null");
        }
    }
}
