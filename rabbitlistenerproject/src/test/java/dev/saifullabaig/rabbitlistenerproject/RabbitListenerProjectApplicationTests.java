package dev.saifullabaig.rabbitlistenerproject;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Loads the context with listener auto-startup disabled, so no broker is needed.
 */
@SpringBootTest
@ActiveProfiles("test")
class RabbitListenerProjectApplicationTests {

	@Autowired
	private RabbitListenerEndpointRegistry registry;

	@Autowired
	private Binding binding;

	@Autowired
	private List<Queue> queues;

	@Test
	void listenerIsRegisteredButNotStarted() {
		assertThat(registry.getListenerContainers()).hasSize(1);
		assertThat(registry.getListenerContainers()).allSatisfy(c -> assertThat(c.isRunning()).isFalse());
	}

	@Test
	void noQueueIsBothNonDurableAndNonExclusive() {
		// RabbitMQ 4.3 and later refuse such queues by default and close the connection.
		assertThat(queues).isNotEmpty().allMatch(queue -> queue.isDurable() || queue.isExclusive());
	}

	@Test
	void queueIsBoundToTopicExchange() {
		assertThat(binding.getDestination()).isEqualTo("MyQueue");
		assertThat(binding.getExchange()).isEqualTo("MyTopicExchange");
		assertThat(binding.getRoutingKey()).isEqualTo("topic");
	}
}
