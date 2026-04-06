package com.arjun.order_service.bookstore.orders.config;

import com.arjun.order_service.ApplicationProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMQConfig {

    private final ApplicationProperties properties;


    RabbitMQConfig(ApplicationProperties properties) {
        this.properties = properties;
    }

    @Bean
    DirectExchange exchange() {
        return new DirectExchange(properties.orderEventsExchange());
    }

    @Bean
    Queue newOrdersQueue() {
        return new Queue(properties.newOrdersQueue());
    }

    @Bean
    Binding newOrdersQueueBinding() {
        return BindingBuilder
                .bind(newOrdersQueue())
                .to(exchange())
                .with(properties.newOrdersQueue()); /*  Here we are providing routing key */
    }

    /*  Queue for Deliver-Order */
    @Bean
    Queue deliveredOrderQueue() {
        return new Queue(properties.deliveredOrdersQueue());
    }

    @Bean
    Binding deliveredOrdersQueueBinding() {
        return BindingBuilder
                .bind(deliveredOrderQueue())
                .to(exchange())
                .with(properties.deliveredOrdersQueue());
    }

    /*  Queue for Cancelled-Order */
    @Bean
    Queue cancelledOrdersQueue() {
        return new Queue(properties.cancelledOrdersQueue());
    }

    @Bean
    Binding cancelledOrdersQueueBinding() {
        return BindingBuilder
                .bind(cancelledOrdersQueue())
                .to(exchange())
                .with(properties.cancelledOrdersQueue());
    }

    /*  Queue for Error-Order queue */
    @Bean
    Queue errorOrdersQueue() {
        return new Queue(properties.errorOrdersQueue());
    }

    @Bean
    Binding errorOrdersQueueBinding() {
        return BindingBuilder
                .bind(errorOrdersQueue())
                .to(exchange())
                .with(properties.errorOrdersQueue());
    }


    /* Rabbit Template configuration for JSON message conversion */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, ObjectMapper objectMapper) {
        final var rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jacksonConverter(objectMapper));
        return rabbitTemplate;
    }

    @Bean
    public Jackson2JsonMessageConverter jacksonConverter(ObjectMapper mapper) {
        return new Jackson2JsonMessageConverter(mapper);
    }


}
