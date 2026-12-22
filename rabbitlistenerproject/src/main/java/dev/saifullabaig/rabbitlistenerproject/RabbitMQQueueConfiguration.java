package dev.saifullabaig.rabbitlistenerproject;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Showcase of queue declaration options (not consumed by the demo).
 */
@Configuration
public class RabbitMQQueueConfiguration {

	/**
	 * Non-durable: the queue definition does not survive a broker restart. It is also exclusive,
	 * because RabbitMQ 4.3 and later refuse non-durable queues that are not.
	 */
	@Bean
	Queue exampleQueue() {
		return QueueBuilder.nonDurable("ExampleQueue")
				.exclusive()
				.build();
	}

	/**
	 * Exclusive queues belong to the declaring connection and are deleted when it closes, so
	 * "durable" has little practical effect here; autoDelete removes it after the last consumer.
	 */
	@Bean
	Queue example2ndQueue() {
		return QueueBuilder.durable("Example2ndQueue")
				.autoDelete()
				.exclusive()
				.build();
	}
}
