package dev.saifullabaig.rabbitlistenerproject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consumes {@link SimpleMessage} JSON payloads from {@code MyQueue}.
 *
 * <p>Message contents are logged at DEBUG only, so payload data does not end up in INFO logs.
 */
@Component
public class RabbitMQMessageListener {

	private static final Logger log = LoggerFactory.getLogger(RabbitMQMessageListener.class);

	@RabbitListener(queues = RabbitMQConfig.MY_QUEUE)
	public void onMessage(SimpleMessage message) {
		log.info("Received message from {}", RabbitMQConfig.MY_QUEUE);
		log.debug("Payload: {}", message);
	}
}
