package dev.saifullabaig.rabbitmqdemo;

import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Messaging configuration for the producer.
 *
 * <p>By default {@code RabbitTemplate} uses {@code SimpleMessageConverter}, which falls back
 * to Java serialisation for arbitrary objects. Java deserialisation of untrusted bytes is a
 * well-known remote-code-execution vector, and it also ties both sides to the same class
 * name. Declaring a JSON converter bean makes Boot's auto-configured {@code RabbitTemplate}
 * send {@code application/json} instead.
 *
 * <p>{@link JacksonJsonMessageConverter} is the Jackson 3 based successor of
 * {@code Jackson2JsonMessageConverter}, which Spring AMQP 4 deprecates for removal.
 */
@Configuration
public class RabbitConfig {

	/** Topic exchange the listener project binds its queue to. */
	public static final String EXCHANGE = "MyTopicExchange";

	/** Routing key matching the listener project's binding. */
	public static final String ROUTING_KEY = "topic";

	@Bean
	MessageConverter jsonMessageConverter() {
		return new JacksonJsonMessageConverter();
	}
}
