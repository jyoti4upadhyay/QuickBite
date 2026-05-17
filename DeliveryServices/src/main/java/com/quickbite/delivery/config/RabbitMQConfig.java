package com.quickbite.delivery.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Binds delivery-service queues onto the order-service topic exchange.
 * Delivery-service is a consumer only — it never publishes order events.
 */
@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.exchange.order}")         private String orderExchange;
    @Value("${rabbitmq.queue.order-confirmed}")  private String queueConfirmed;
    @Value("${rabbitmq.queue.order-picked-up}")  private String queuePickedUp;
    @Value("${rabbitmq.queue.order-delivered}")  private String queueDelivered;
    @Value("${rabbitmq.routing-key.order-confirmed}")  private String rkConfirmed;
    @Value("${rabbitmq.routing-key.order-picked-up}")  private String rkPickedUp;
    @Value("${rabbitmq.routing-key.order-delivered}")  private String rkDelivered;

    @Bean
    public TopicExchange orderTopicExchange() {
        return ExchangeBuilder.topicExchange(orderExchange).durable(true).build();
    }

    @Bean public Queue queueOrderConfirmed()
        { return QueueBuilder.durable(queueConfirmed).build(); }
    @Bean public Queue queueOrderPickedUp()
        { return QueueBuilder.durable(queuePickedUp).build(); }
    @Bean public Queue queueOrderDelivered()
        { return QueueBuilder.durable(queueDelivered).build(); }

    @Bean public Binding bindingConfirmed()
        { return BindingBuilder.bind(queueOrderConfirmed()).to(orderTopicExchange()).with(rkConfirmed); }
    @Bean public Binding bindingPickedUp()
        { return BindingBuilder.bind(queueOrderPickedUp()).to(orderTopicExchange()).with(rkPickedUp); }
    @Bean public Binding bindingDelivered()
        { return BindingBuilder.bind(queueOrderDelivered()).to(orderTopicExchange()).with(rkDelivered); }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }
}
