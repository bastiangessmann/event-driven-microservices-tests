package de.sidion.jfs.workshop.providerservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.smallrye.reactive.messaging.memory.InMemoryConnector;
import io.smallrye.reactive.messaging.memory.InMemorySink;

import jakarta.inject.Inject;

import org.eclipse.microprofile.reactive.messaging.spi.Connector;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

@QuarkusTest
@QuarkusTestResource(KafkaTestResourceLifecycleManager.class)
class PersonBeanTest {

    @Inject
    @Connector("smallrye-in-memory")
    InMemoryConnector connector;

    @Inject PersonBean personBean;

    @Test
    void testSendPersonChanged() {
        // given
        Person person =
                new Person(
                        1L,
                        "Max",
                        "Mustermann",
                        "mail",
                        "+491234",
                        LocalDate.of(2000, 1, 1),
                        "Java");
        InMemorySink<Person> personOut = connector.sink("person");

        // when
        personBean.sendPersonChanged(person);

        // then
        await().until(personOut::received, t -> t.size() == 1);
        var result = personOut.received().getFirst();
        assertThat(result.getPayload()).isEqualTo(person);
    }
}
