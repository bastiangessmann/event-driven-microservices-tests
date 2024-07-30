# Workshop - Event-Driven Microservices Tests

## Get started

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

### Provider Service

```shell
cd provider-service
mvn quarkus:dev
```

Swagger-UI: http://localhost:8085/q/dev-ui/io.quarkus.quarkus-smallrye-openapi/swagger-ui
