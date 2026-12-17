package dev.saifullabaig.rabbitlistenerproject;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Core topology and message conversion for the consumer.
 *
 * <p>Queue, exchange and binding beans are declared on the broker by Boot's auto-configured
 * {@code RabbitAdmin} when the first connection opens. The connection itself is Boot's
 * auto-configured factory (credentials from {@code spring.rabbitmq.*} / environment); the
 * former hand-built {@code CachingConnectionFactory} with a hardcoded password and the manual
 * {@code SimpleMessageListenerContainer} were removed in favour of {@code @RabbitListener}.
 */
@Configuration
public class RabbitMQConfig {

	public static final String MY_QUEUE = "MyQueue";
	public static final String MY_EXCHANGE = "MyTopicExchange";
	public static final String ROUTING_KEY = "topic";

	/** Durable: the queue definition survives a broker restart. */
	@Bean
	Queue myQueue() {
		return new Queue(MY_QUEUE, true);
	}

	@Bean
	TopicExchange myExchange() {
		return new TopicExchange(MY_EXCHANGE, true, false);
	}

	/** Routes messages published to MyTopicExchange with key "topic" into MyQueue. */
	@Bean
	Binding binding(Queue myQueue, TopicExchange myExchange) {
		return BindingBuilder.bind(myQueue).to(myExchange).with(ROUTING_KEY);
	}

	/**
	 * JSON converter used by the auto-configured listener container factory.
	 *
	 * <p>Replaces Java deserialisation (an RCE vector with untrusted brokers/producers). The
	 * payload type is inferred from the {@code @RabbitListener} method parameter; the
	 * {@code __TypeId__} header is only honoured for classes in this application's package,
	 * so a producer cannot make the consumer instantiate arbitrary classes.
	 */
	@Bean
	MessageConverter jsonMessageConverter() {
		return new JacksonJsonMessageConverter(RabbitMQConfig.class.getPackageName());
	}
}
