# RabbitMQ

A producer and a consumer, two small Spring Boot apps, passing a JSON message through a RabbitMQ topic exchange.

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2-6DB33F?logo=springboot)
![Spring AMQP](https://img.shields.io/badge/Spring_AMQP-4.2-6DB33F?logo=spring)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-4-FF6600?logo=rabbitmq&logoColor=white)
![Status](https://img.shields.io/badge/status-learning_project-blue)

I built this to learn the basics of messaging with Spring AMQP: how a message gets from a `RabbitTemplate` to a `@RabbitListener`, and what exchanges, queues and bindings actually are on the broker. It's a hands-on learning project with one concept per module. I recently moved both apps to Spring Boot 4.2 and Java 21, switched the payloads from Java serialisation to JSON, and took the broker credentials out of the code.

## What's inside

| Module | Concept it teaches |
|---|---|
| [`rabbitmqDemo`](rabbitmqDemo) | **Publishing.** On startup it sends one `SimpleMessage` to `MyTopicExchange` with routing key `topic`, using Boot's auto-configured `RabbitTemplate` and a JSON message converter. |
| [`rabbitlistenerproject`](rabbitlistenerproject) | **Declaring topology and consuming.** Exchange, queue and binding are plain `@Bean`s that Boot's `RabbitAdmin` declares on the broker. `@RabbitListener` consumes the JSON into its own record type. It also declares a few extra exchanges and queues to show what the declaration flags (durable, autoDelete, internal, exclusive) do. |

## How it works

```mermaid
graph LR
    P["rabbitmqDemo<br/>MessagePublisher"] -->|"routing key: topic<br/>application/json"| X{{"MyTopicExchange (topic)"}}
    X -->|"binding: topic"| Q[("MyQueue (durable)")]
    Q --> L["rabbitlistenerproject<br/>@RabbitListener"]
```

- Payloads are JSON (`JacksonJsonMessageConverter`), never Java serialisation, which is a well-known remote code execution risk with untrusted producers.
- The consumer works out the payload type from the listener method's parameter and only trusts `__TypeId__` headers for classes in its own package. That's why the producer and consumer can each have their own `SimpleMessage` class.
- **Start the consumer first.** It declares the exchange, the queue and the binding. If the producer publishes before they exist, the message is lost.

<details>
<summary>The extra exchanges and queues the consumer declares</summary>

None of these are used for routing. They're there so you can open the management UI and see what each flag does.

| Name | Type | Flags |
|---|---|---|
| `ExampleExchange` | topic exchange | defaults (durable) |
| `Example2ndExchange` | direct exchange | autoDelete, internal |
| `TopicExchange` | topic exchange | autoDelete, durable, internal |
| `FanoutTestExchange` | fanout exchange | autoDelete, not durable, internal |
| `HeadersTestExchange` | headers exchange | internal, durable, ignoreDeclarationExceptions |
| `ExampleQueue` | queue | not durable, exclusive |
| `Example2ndQueue` | queue | durable, autoDelete, exclusive |

</details>

## Tech stack

| Layer | Tech |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.2.0, Spring AMQP 4.2 (`spring-boot-starter-rabbitmq`) |
| Serialisation | Jackson 3 via `JacksonJsonMessageConverter` |
| Broker | RabbitMQ 4 with the management plugin, run with Docker Compose |
| Build and tests | Maven, JUnit |

## Getting started

### Prerequisites

- Java 21 or newer
- Maven 3.9 or newer
- Docker with Compose v2, for the broker

> I haven't run the Compose file on my machine yet, so treat the Docker part as "should work". The tests don't need a broker.

### Run it

1. Create your `.env` and replace both `change-me` values:

   ```bash
   cp .env.example .env
   ```

2. Start RabbitMQ. AMQP is on `127.0.0.1:5672` and the management UI on http://127.0.0.1:15672 (log in with the credentials from `.env`):

   ```bash
   docker compose up -d
   ```

3. Export the variables in every terminal you run an app from:

   ```bash
   set -a; source .env; set +a
   ```

4. Start the consumer in one terminal:

   ```bash
   (cd rabbitlistenerproject && mvn spring-boot:run)
   ```

5. Start the producer in a second terminal. It sends one message on startup, and the consumer logs `Received message from MyQueue`:

   ```bash
   (cd rabbitmqDemo && mvn spring-boot:run)
   ```

6. Stop the broker when you're done (add `-v` to delete its data volume):

   ```bash
   docker compose down
   ```

To see the payload itself in the consumer log, run it with `LOGGING_LEVEL_DEV_SAIFULLABAIG=DEBUG`.

### Environment variables

Both apps and the Compose file read the same names. See [`.env.example`](.env.example).

| Variable | Required | What it's for | Example |
|---|---|---|---|
| `RABBITMQ_USERNAME` | yes | Broker user. Compose creates it as the default user, and the apps fail fast without it. | `demo` |
| `RABBITMQ_PASSWORD` | yes | Password for that user | `change-me` |
| `RABBITMQ_HOST` | no, defaults to `localhost` | Broker host for both apps | `127.0.0.1` |
| `RABBITMQ_PORT` | no, defaults to `5672` | AMQP port. Compose publishes it on 127.0.0.1 only. | `5672` |
| `RABBITMQ_VHOST` | no, defaults to `/` | Virtual host | `/` |
| `RABBITMQ_MANAGEMENT_PORT` | no, defaults to `15672` | Compose only. Host port for the management UI (127.0.0.1 only). | `15672` |
| `APP_PUBLISHER_SEND_ON_STARTUP` | no, defaults to `true` | `rabbitmqDemo`: set `false` to start without publishing | `false` |

### Run the tests

The tests need no broker: listener containers don't auto-start, the publisher is switched off and connections are lazy.

The producer and consumer are separate builds, so a test on each side pins the same message (JSON body and `__TypeId__` header). The producer's test checks that it writes that message, and the consumer's test passes it through the real listener wiring. That covers the message format. Delivery through a running broker is not tested.

```bash
for m in rabbitmqDemo rabbitlistenerproject; do (cd "$m" && mvn -q verify); done
```

## Project structure

```text
RabbitMQ/
├── docker-compose.yml         # RabbitMQ 4 with the management UI, loopback only
├── .env.example               # broker variables, no real values
├── rabbitmqDemo/              # producer: RabbitTemplate + JSON converter
└── rabbitlistenerproject/     # consumer: topology beans, @RabbitListener, declaration-flag examples
```

## Security notes

- No credentials are committed, and `.env` is git-ignored. Credentials that were committed in earlier history should be treated as compromised and never reused.
- The broker and its management UI are published on 127.0.0.1 only.
- Message payloads are only logged at DEBUG.

## Known limitations

- The producer sends one hard-coded message per start. There's no endpoint or loop for sending more.
- There's no retry or dead-letter queue, so a message the consumer can't convert is simply rejected.

## License

[MIT](LICENSE)
