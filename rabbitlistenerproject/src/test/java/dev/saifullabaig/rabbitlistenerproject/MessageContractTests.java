package dev.saifullabaig.rabbitlistenerproject;

import static org.mockito.Mockito.verify;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.listener.AbstractMessageListenerContainer;
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistry;
import org.springframework.amqp.rabbit.listener.api.ChannelAwareMessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

/**
 * Hands the listener container the message rabbitmqDemo produces (its MessagePublisherTests pins
 * the same body and header), using the application's own converter and listener wiring. No broker
 * is involved, so this covers the message format and not delivery.
 */
@SpringBootTest
@ActiveProfiles("test")
class MessageContractTests {

	@Autowired
	private RabbitListenerEndpointRegistry registry;

	@MockitoSpyBean
	private RabbitMQMessageListener listener;

	@Test
	void producerMessageReachesListenerAsOwnType() throws Exception {
		MessageProperties props = new MessageProperties();
		props.setContentType(MessageProperties.CONTENT_TYPE_JSON);
		props.setHeader("__TypeId__", "dev.saifullabaig.rabbitmqdemo.SimpleMessage");
		byte[] body = "{\"name\":\"hello\",\"description\":\"world\"}".getBytes(StandardCharsets.UTF_8);

		var container = (AbstractMessageListenerContainer) registry.getListenerContainers().iterator().next();
		((ChannelAwareMessageListener) container.getMessageListener()).onMessage(new Message(body, props), null);

		verify(listener).onMessage(new SimpleMessage("hello", "world"));
	}
}
