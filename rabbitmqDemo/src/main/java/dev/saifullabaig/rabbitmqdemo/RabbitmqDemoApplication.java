package dev.saifullabaig.rabbitmqdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Producer side of the RabbitMQ demo.
 *
 * <p>On startup {@link MessagePublisher} sends one {@link SimpleMessage} as JSON to the
 * {@code MyTopicExchange} topic exchange with routing key {@code topic}; the
 * rabbitlistenerproject module has the queue bound to that key and consumes it.
 * Broker connection settings come from {@code spring.rabbitmq.*}, i.e. environment variables.
 */
@SpringBootApplication
public class RabbitmqDemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(RabbitmqDemoApplication.class, args);
	}
}
