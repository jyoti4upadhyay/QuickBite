package com.quickbite.payment.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.exchange.order}")
    private String orderExchange;

    @Value("${rabbitmq.queue.orderCancelled}")
    private String queueOrderCancelled;

    @Value("${rabbitmq.routingKey.orderCancelled}")
    private String rkOrderCancelled;

    // Exchange
    @Bean
    public TopicExchange orderTopicExchange() {
        return new TopicExchange(orderExchange);
    }

    // Queue
    @Bean
    public Queue queueOrderCancelled() {
        return QueueBuilder.durable(queueOrderCancelled).build();
    }

    // Binding
    @Bean
    public Binding bindingOrderCancelled() {
        return BindingBuilder
                .bind(queueOrderCancelled())
                .to(orderTopicExchange())
                .with(rkOrderCancelled);
    }

    // JSON Converter
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    // RabbitTemplate
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }
}
