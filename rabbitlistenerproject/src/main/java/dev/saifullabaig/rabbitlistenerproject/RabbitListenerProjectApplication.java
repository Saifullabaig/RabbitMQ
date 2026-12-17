package dev.saifullabaig.rabbitlistenerproject;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Consumer side of the RabbitMQ demo.
 *
 * <p>Declares a durable queue ({@code MyQueue}) bound to the {@code MyTopicExchange} topic
 * exchange with routing key {@code topic} (see {@link RabbitMQConfig}), consumes the JSON
 * messages published by rabbitmqDemo in {@link RabbitMQMessageListener}, and declares a set
 * of extra exchanges/queues that illustrate the different declaration options.
 */
@SpringBootApplication
public class RabbitListenerProjectApplication {

	public static void main(String[] args) {
		SpringApplication.run(RabbitListenerProjectApplication.class, args);
	}
}
