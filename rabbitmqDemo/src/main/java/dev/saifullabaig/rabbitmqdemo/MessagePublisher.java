package dev.saifullabaig.rabbitmqdemo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Publishes a sample {@link SimpleMessage} once the application has started.
 *
 * <p>Disable with {@code app.publisher.send-on-startup=false} (the tests do, so they do not
 * need a running broker).
 */
@Component
@ConditionalOnProperty(name = "app.publisher.send-on-startup", havingValue = "true", matchIfMissing = true)
public class MessagePublisher implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(MessagePublisher.class);

	private final RabbitTemplate rabbitTemplate;

	public MessagePublisher(RabbitTemplate rabbitTemplate) {
		this.rabbitTemplate = rabbitTemplate;
	}

	@Override
	public void run(String... args) {
		publish(new SimpleMessage("First simple Message", "simple first Description"));
	}

	/** Converts the payload to JSON (see {@link RabbitConfig}) and sends it to the topic exchange. */
	public void publish(SimpleMessage message) {
		rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY, message);
		log.info("Published message to exchange {} with routing key {}", RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY);
		log.debug("Payload: {}", message);
	}
}
