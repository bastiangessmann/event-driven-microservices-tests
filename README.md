# Workshop - Event-Driven Microservices Tests

## Vortragsfolien

[sidion_JFS2024_Event-driven Microservices-Tests.pdf](sidion_JFS2024_Event-driven Microservices-Tests.pdf)

## Technik

### Docker Compose

Benötigte Services hochfahren

```shell
cd docker
docker-compose up
```

Kafka-GUI (AKHQ): http://localhost:8081/ui/kafka/topic \
Pact-Broker: http://localhost:9292/

### Consumer Service

```shell
cd consumer-service
mvn quarkus:dev
```

Swagger-UI: http://localhost:8086/q/dev-ui/io.quarkus.quarkus-smallrye-openapi/swagger-ui

#### Tests ausführen und Pacts veröffentlichen

```shell
cd consumer-service
mvn test 
mvn pact:publish
```

### Provider Service

```shell
cd provider-service
mvn quarkus:dev
```

Swagger-UI: http://localhost:8085/q/dev-ui/io.quarkus.quarkus-smallrye-openapi/swagger-ui

#### Tests ausführen und Pacts verifizieren

```shell
cd provider-service
mvn test
```

## Aufgaben

> **1. Use-Case entwickeln** \
> Wir denken uns einen Use-Case aus, der in einem Event-driven Microservice-Szenario umgesetzt werden soll.

> **2. Daten / Schema abstimmen und Dokumentieren** \
> Wir legen fest, welche Daten in welchem Format übertragen werden sollen. \
> Ergebnis:
> ![Event: AnmeldungErstellt](DiaEventAnmeldungErstellt.png)


> **3. Logik implementieren** \
> Wir implementieren die Logik in den Consumer- und Provider-Service.

> **4. BDD-Tests** \
> Wir implementieren die BDD-Tests für den Consumer- und Provider-Service.

> **5. PACT-Tests implementieren** \
> Wir implementieren die PACT-Tests für den Consumer- und Provider-Service und überprüfen diese auf dem Pact-Broker.

> **6. Optional - Weiterer Provider State** \
> Wenn noch Zeit ist, implementieren wir einen weiteren Provider State und überprüfen die PACT-Tests auf dem
> Pact-Broker.