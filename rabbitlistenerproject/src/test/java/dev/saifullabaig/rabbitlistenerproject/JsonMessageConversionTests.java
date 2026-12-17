package dev.saifullabaig.rabbitlistenerproject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;

/**
 * Exercises the consumer's JSON converter configuration without a broker.
 */
class JsonMessageConversionTests {

	private final MessageConverter converter = new RabbitMQConfig().jsonMessageConverter();

	@Test
	void producerJsonIsMappedToListenerParameterType() {
		MessageProperties props = jsonProps();
		// Header as written by rabbitmqDemo: a class that does not exist in this application.
		props.setHeader("__TypeId__", "dev.saifullabaig.rabbitmqdemo.SimpleMessage");
		// Set by the listener adapter from the @RabbitListener method signature.
		props.setInferredArgumentType(SimpleMessage.class);

		Object result = converter.fromMessage(message("{\"name\":\"a\",\"description\":\"b\"}", props));

		assertThat(result).isEqualTo(new SimpleMessage("a", "b"));
	}

	@Test
	void typeHeaderOutsideTrustedPackagesIsRejected() {
		MessageProperties props = jsonProps();
		// A classic deserialisation gadget; java.lang/java.util are trusted by default, so use
		// a class from another package to show the allow-list at work.
		props.setHeader("__TypeId__", "org.springframework.context.support.FileSystemXmlApplicationContext");

		assertThatThrownBy(() -> converter.fromMessage(message("{}", props)))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("not in the trusted packages");
	}

	@Test
	void converterIsJsonBased() {
		assertThat(converter).isInstanceOf(JacksonJsonMessageConverter.class);
	}

	@Test
	void listenerAcceptsPayload() {
		// Smoke test: logging only, must not throw.
		new RabbitMQMessageListener().onMessage(new SimpleMessage("a", "b"));
	}

	private static MessageProperties jsonProps() {
		MessageProperties props = new MessageProperties();
		props.setContentType(MessageProperties.CONTENT_TYPE_JSON);
		return props;
	}

	private static Message message(String json, MessageProperties props) {
		return new Message(json.getBytes(StandardCharsets.UTF_8), props);
	}
}
