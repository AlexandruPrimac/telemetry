package be.kdg.platform.telemetry.common.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ configuration for the telemetry service.
 *
 * The telemetry service LISTENS ONLY to platform.telemetry queue for:
 * - GAME_STARTED: When a game session begins
 * - MOVE_PLAYED: When a move is made in a game
 * - GAME_COMPLETED: When a game finishes
 *
 * All received messages are logged to the database.
 *
 * NOTE: platform.inbound queue (GAME_READY, GAME_ENDED, GAME_ERROR) is handled
 * by the operational consumer, NOT by telemetry.
 */
@Configuration
public class RabbitMQConfig {

    // Queue name for telemetry service to LISTEN to
    public static final String TELEMETRY_QUEUE = "platform.telemetry";

    /**
     * JSON message converter for automatic serialization/deserialization
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * RabbitTemplate with JSON converter (for potential future use)
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }

    /**
     * Listener container factory with JSON converter
     */
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        return factory;
    }

    // ========== LISTENING QUEUE ==========

    /**
     * Queue: platform.telemetry
     * Listens for GAME_STARTED, MOVE_PLAYED, GAME_COMPLETED events from game backends
     */
    @Bean
    public Queue platformTelemetryQueue() {
        return QueueBuilder.durable(TELEMETRY_QUEUE).build();
    }
}
