package dev.saifullabaig.rabbitmqdemo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

/**
 * Loads the context without a broker (connections are lazy) and checks the wiring.
 */
@SpringBootTest
@ActiveProfiles("test")
class RabbitmqDemoApplicationTests {

	@Autowired
	private RabbitTemplate rabbitTemplate;

	@Autowired
	private ApplicationContext context;

	@Test
	void rabbitTemplateUsesJsonConverterNotJavaSerialization() {
		assertThat(rabbitTemplate.getMessageConverter()).isInstanceOf(JacksonJsonMessageConverter.class);
	}

	@Test
	void startupPublisherCanBeDisabled() {
		assertThat(context.getBeanNamesForType(MessagePublisher.class)).isEmpty();
	}
}
