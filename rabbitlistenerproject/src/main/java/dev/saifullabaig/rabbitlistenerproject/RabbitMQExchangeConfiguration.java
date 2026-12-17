package dev.saifullabaig.rabbitlistenerproject;

import org.springframework.amqp.core.Exchange;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Showcase of exchange types and declaration flags. None of these are used for routing in
 * the demo; they exist to show what {@code RabbitAdmin} declares on the broker.
 *
 * <ul>
 *   <li><b>autoDelete</b> - removed when the last bound queue is unbound;</li>
 *   <li><b>internal</b> - clients cannot publish to it directly, only exchange-to-exchange;</li>
 *   <li><b>durable</b> - survives a broker restart;</li>
 *   <li><b>ignoreDeclarationExceptions</b> - a mismatch with an existing exchange is logged
 *       instead of failing startup.</li>
 * </ul>
 */
@Configuration
public class RabbitMQExchangeConfiguration {

	@Bean
	Exchange exampleExchange() {
		return new TopicExchange("ExampleExchange");
	}

	@Bean
	Exchange example2ndExchange() {
		return ExchangeBuilder.directExchange("Example2ndExchange")
				.autoDelete()
				.internal()
				.build();
	}

	@Bean
	Exchange newExchange() {
		return ExchangeBuilder.topicExchange("TopicExchange")
				.autoDelete()
				.durable(true)
				.internal()
				.build();
	}

	@Bean
	Exchange fanoutExchange() {
		return ExchangeBuilder.fanoutExchange("FanoutTestExchange")
				.autoDelete()
				.durable(false)
				.internal()
				.build();
	}

	@Bean
	Exchange headersExchange() {
		return ExchangeBuilder.headersExchange("HeadersTestExchange")
				.internal()
				.durable(true)
				.ignoreDeclarationExceptions()
				.build();
	}
}
