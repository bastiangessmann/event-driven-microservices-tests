package de.sidion.jfs.workshop.consumerservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.mockito.InjectSpy;
import io.smallrye.reactive.messaging.memory.InMemoryConnector;

import jakarta.inject.Inject;

import org.eclipse.microprofile.reactive.messaging.spi.Connector;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;

@QuarkusTest
@QuarkusTestResource(KafkaTestResourceLifecycleManager.class)
class PersonConsumerTest {
    @Inject
    @Connector("smallrye-in-memory")
    InMemoryConnector connector;

    @InjectSpy PersonConsumer personConsumer;
    @Inject PersonBean personBean;

    @Test
    void testConsumePerson() {
        // given
        Person person =
                new Person(
                        11L,
                        "Max",
                        "Mustermann",
                        "mail",
                        "+491234",
                        LocalDate.of(2000, 1, 1),
                        "Java");

        // when
        connector.source("person").send(person);

        // then
        await().until(() -> personBean.get(11L).isPresent());

        assertThat(personBean.get(11L).get()).isEqualTo(person);
        Mockito.verify(personConsumer).consumePersonEvent(person);
    }
}
