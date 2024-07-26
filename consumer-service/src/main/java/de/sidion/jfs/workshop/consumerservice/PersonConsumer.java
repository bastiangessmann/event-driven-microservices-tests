package de.sidion.jfs.workshop.consumerservice;

import io.quarkus.logging.Log;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import org.eclipse.microprofile.reactive.messaging.Incoming;

import java.util.Objects;

@ApplicationScoped
public class PersonConsumer {

    @Inject PersonBean personBean;

    @Incoming("person")
    @Transactional
    public void consumePersonEvent(Person person) {
        if (Objects.nonNull(person)) {
            Log.infov(
                    "consumePersonEvent: {0} {1} - {2}",
                    person.forename(), person.surname(), person.birthday());
            personBean.add(person);
        } else {
            Log.info("Person is null");
        }
    }
}
