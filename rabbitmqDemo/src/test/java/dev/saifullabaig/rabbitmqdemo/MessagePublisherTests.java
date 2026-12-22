package dev.saifullabaig.rabbitmqdemo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

/**
 * Unit tests for the publisher and the JSON wire format (no broker required).
 */
class MessagePublisherTests {

	@Test
	void publishSendsToTopicExchangeWithRoutingKey() {
		RabbitTemplate template = mock(RabbitTemplate.class);
		var message = new SimpleMessage("n", "d");

		new MessagePublisher(template).publish(message);

		verify(template).convertAndSend("MyTopicExchange", "topic", message);
	}

	@Test
	void messageMatchesWhatTheListenerProjectExpects() {
		// rabbitlistenerproject's MessageContractTests feeds this body and header to its listener.
		Message amqpMessage = new RabbitConfig().jsonMessageConverter()
				.toMessage(new SimpleMessage("hello", "world"), new MessageProperties());

		assertThat(amqpMessage.getMessageProperties().getContentType()).isEqualTo(MessageProperties.CONTENT_TYPE_JSON);
		assertThat(new String(amqpMessage.getBody(), StandardCharsets.UTF_8))
				.isEqualTo("{\"name\":\"hello\",\"description\":\"world\"}");
		assertThat(amqpMessage.getMessageProperties().getHeaders())
				.containsEntry("__TypeId__", "dev.saifullabaig.rabbitmqdemo.SimpleMessage");
	}
}
