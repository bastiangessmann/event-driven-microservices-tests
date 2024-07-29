package de.sidion.jfs.workshop.consumerservice.bdd;

import de.sidion.jfs.workshop.consumerservice.KafkaTestResourceLifecycleManager;

import io.quarkiverse.cucumber.CucumberQuarkusTest;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
@QuarkusTestResource(KafkaTestResourceLifecycleManager.class)
public class CucumberTest extends CucumberQuarkusTest {
    public static void main(String[] args) {
        runMain(CucumberTest.class, args);
    }
}
