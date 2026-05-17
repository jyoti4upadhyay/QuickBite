package com.quickbite.order.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Declares all RabbitMQ infrastructure for the Order-Service.
 * Uses a topic exchange so downstream services can subscribe
 * to specific order event routing keys.
 */
@Configuration
public class RabbitMQConfig {

    // ── Exchange names ────────────────────────────────────────────────────────
    @Value("${rabbitmq.exchange.order}")
    private String orderExchange;

    @Value("${rabbitmq.exchange.notification}")
    private String notificationExchange;

    // ── Queue names ───────────────────────────────────────────────────────────
    @Value("${rabbitmq.queue.order-placed}")       private String queueOrderPlaced;
    @Value("${rabbitmq.queue.order-confirmed}")    private String queueOrderConfirmed;
    @Value("${rabbitmq.queue.order-preparing}")    private String queueOrderPreparing;
    @Value("${rabbitmq.queue.order-picked-up}")    private String queueOrderPickedUp;
    @Value("${rabbitmq.queue.order-delivered}")    private String queueOrderDelivered;
    @Value("${rabbitmq.queue.order-cancelled}")    private String queueOrderCancelled;
    @Value("${rabbitmq.queue.notification}")       private String queueNotification;

    // ── Routing keys ──────────────────────────────────────────────────────────
    @Value("${rabbitmq.routing-key.order-placed}")    private String rkPlaced;
    @Value("${rabbitmq.routing-key.order-confirmed}") private String rkConfirmed;
    @Value("${rabbitmq.routing-key.order-preparing}") private String rkPreparing;
    @Value("${rabbitmq.routing-key.order-picked-up}") private String rkPickedUp;
    @Value("${rabbitmq.routing-key.order-delivered}") private String rkDelivered;
    @Value("${rabbitmq.routing-key.order-cancelled}") private String rkCancelled;
    @Value("${rabbitmq.routing-key.notification}")    private String rkNotification;

    // ═════════════════════════════════════════════════════════════════════════
    //  EXCHANGES
    // ═════════════════════════════════════════════════════════════════════════

    @Bean
    public TopicExchange orderTopicExchange() {
        return ExchangeBuilder.topicExchange(orderExchange).durable(true).build();
    }

    @Bean
    public TopicExchange notificationTopicExchange() {
        return ExchangeBuilder.topicExchange(notificationExchange).durable(true).build();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  QUEUES  (durable = survive broker restart)
    // ═════════════════════════════════════════════════════════════════════════

    @Bean public Queue queueOrderPlaced()    { return QueueBuilder.durable(queueOrderPlaced).build(); }
    @Bean public Queue queueOrderConfirmed() { return QueueBuilder.durable(queueOrderConfirmed).build(); }
    @Bean public Queue queueOrderPreparing() { return QueueBuilder.durable(queueOrderPreparing).build(); }
    @Bean public Queue queueOrderPickedUp()  { return QueueBuilder.durable(queueOrderPickedUp).build(); }
    @Bean public Queue queueOrderDelivered() { return QueueBuilder.durable(queueOrderDelivered).build(); }
    @Bean public Queue queueOrderCancelled() { return QueueBuilder.durable(queueOrderCancelled).build(); }
    @Bean public Queue queueNotification()   { return QueueBuilder.durable(queueNotification).build(); }

    // ═════════════════════════════════════════════════════════════════════════
    //  BINDINGS
    // ═════════════════════════════════════════════════════════════════════════

    @Bean public Binding bindingPlaced()
    { return BindingBuilder.bind(queueOrderPlaced()).to(orderTopicExchange()).with(rkPlaced); }
    @Bean public Binding bindingConfirmed()
    { return BindingBuilder.bind(queueOrderConfirmed()).to(orderTopicExchange()).with(rkConfirmed); }
    @Bean public Binding bindingPreparing()
    { return BindingBuilder.bind(queueOrderPreparing()).to(orderTopicExchange()).with(rkPreparing); }
    @Bean public Binding bindingPickedUp()
    { return BindingBuilder.bind(queueOrderPickedUp()).to(orderTopicExchange()).with(rkPickedUp); }
    @Bean public Binding bindingDelivered()
    { return BindingBuilder.bind(queueOrderDelivered()).to(orderTopicExchange()).with(rkDelivered); }
    @Bean public Binding bindingCancelled()
    { return BindingBuilder.bind(queueOrderCancelled()).to(orderTopicExchange()).with(rkCancelled); }
    @Bean public Binding bindingNotification()
    { return BindingBuilder.bind(queueNotification()).to(notificationTopicExchange()).with(rkNotification); }

    // ═════════════════════════════════════════════════════════════════════════
    //  SERIALIZATION — use JSON (not Java serialization)
    // ═════════════════════════════════════════════════════════════════════════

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