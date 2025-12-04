package depauw.mnguyen.delink.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * RabbitMQ configuration for dev environment
 * Main service only needs to send requests and receive responses
 */
@Configuration
@Profile("dev")
public class RabbitMQConfig {

    // Queue names
    public static final String MATCHING_REQUEST_QUEUE = "matching.request.queue";
    public static final String MATCHING_RESPONSE_QUEUE = "matching.response.queue";

    // Exchange names
    public static final String MATCHING_EXCHANGE = "matching.exchange";

    // Routing keys
    public static final String REQUEST_ROUTING_KEY = "matching.request";
    public static final String RESPONSE_ROUTING_KEY = "matching.response";

    /**
     * Queue for sending matching requests (main service -> matching service)
     */
    @Bean
    public Queue matchingRequestQueue() {
        return QueueBuilder.durable(MATCHING_REQUEST_QUEUE)
                .build();
    }

    /**
     * Queue for receiving matching results (matching service -> main service)
     */
    @Bean
    public Queue matchingResponseQueue() {
        return QueueBuilder.durable(MATCHING_RESPONSE_QUEUE)
                .build();
    }

    /**
     * Direct exchange for routing messages
     */
    @Bean
    public DirectExchange matchingExchange() {
        return new DirectExchange(MATCHING_EXCHANGE);
    }

    /**
     * Bind request queue to exchange
     */
    @Bean
    public Binding requestBinding(Queue matchingRequestQueue, DirectExchange matchingExchange) {
        return BindingBuilder.bind(matchingRequestQueue)
                .to(matchingExchange)
                .with(REQUEST_ROUTING_KEY);
    }

    /**
     * Bind response queue to exchange
     */
    @Bean
    public Binding responseBinding(Queue matchingResponseQueue, DirectExchange matchingExchange) {
        return BindingBuilder.bind(matchingResponseQueue)
                .to(matchingExchange)
                .with(RESPONSE_ROUTING_KEY);
    }

    /**
     * JSON message converter for serializing/deserializing messages
     */
    @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * Configure RabbitTemplate with JSON converter
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }

    /**
     * Configure listener container factory with JSON converter
     */
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        return factory;
    }
}