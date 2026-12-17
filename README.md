# RabbitMQ

Two small Spring Boot applications that talk to each other through RabbitMQ.
Each module is a standalone Maven project built on **Spring Boot 4.2 / Spring AMQP 4.2 / Java 21**.

| Module | Demonstrates |
|---|---|
| `rabbitmqDemo` | Producer: publishes a `SimpleMessage` as JSON with the auto-configured `RabbitTemplate` |
| `rabbitlistenerproject` | Consumer: declares exchanges, queues and a binding with `RabbitAdmin`, consumes JSON with `@RabbitListener`, and showcases exchange/queue declaration flags (durable, autoDelete, internal, exclusive) |

## Architecture / flow

```
rabbitmqDemo                                   rabbitlistenerproject
MessagePublisher                               RabbitMQConfig (declares topology on connect)
  └─ RabbitTemplate.convertAndSend(            RabbitMQMessageListener
       "MyTopicExchange", "topic", msg)          └─ @RabbitListener(queues = "MyQueue")
            │  JSON (application/json)                      ▲
            ▼                                               │
   [MyTopicExchange: topic] ──binding "topic"──> [MyQueue (durable)]
```

- Payloads are JSON (`JacksonJsonMessageConverter`), never Java serialisation.
- The consumer infers the payload type from the listener method parameter and only trusts
  `__TypeId__` headers for its own package, so producer and consumer may use different classes.
- Start the consumer first (it declares the queue and binding), then the producer.
  Messages published before the queue exists are dropped by the exchange.

## Prerequisites

- JDK 21 or newer
- Maven 3.9+
- Docker with Compose v2 (for the broker)

## Running

```bash
cp .env.example .env          # then edit .env and set real values
docker compose up -d          # RabbitMQ on 127.0.0.1:5672, UI on http://127.0.0.1:15672
set -a; source .env; set +a   # export the variables for the Spring Boot apps

(cd rabbitlistenerproject && mvn spring-boot:run)   # terminal 1
(cd rabbitmqDemo && mvn spring-boot:run)            # terminal 2, sends one message

docker compose down           # add -v to delete the broker data volume
```

Tests need no broker (listener auto-startup is disabled and connections are lazy):

```bash
for m in rabbitmqDemo rabbitlistenerproject; do (cd $m && mvn -q verify); done
```

## Environment variables

| Variable | Used by | Default | Description |
|---|---|---|---|
| `RABBITMQ_HOST` | both apps | `localhost` | Broker host |
| `RABBITMQ_PORT` | both apps, compose | `5672` | AMQP port (compose publishes it on 127.0.0.1 only) |
| `RABBITMQ_VHOST` | both apps, compose | `/` | Virtual host |
| `RABBITMQ_USERNAME` | both apps, compose | *none - required* | Broker user (created by compose as the default user) |
| `RABBITMQ_PASSWORD` | both apps, compose | *none - required* | Broker password |
| `RABBITMQ_MANAGEMENT_PORT` | compose | `15672` | Management UI port (127.0.0.1 only) |

`APP_PUBLISHER_SEND_ON_STARTUP=false` stops `rabbitmqDemo` from publishing at startup.

## Security notes

- No credentials are stored in the repository; `.env` is git-ignored.
- Message payloads are logged only at DEBUG.
- Credentials that were committed in earlier history should be considered compromised and rotated.
