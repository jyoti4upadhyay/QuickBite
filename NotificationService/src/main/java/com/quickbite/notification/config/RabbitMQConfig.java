package com.quickbite.notification.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ infrastructure for Notification-Service.
 *
 * Strategy: Notification-Service ONLY LISTENS — it does not publish events.
 * All exchanges are declared by their publishers (order-service, payment-service).
 * We declare them here too so the service can start even if publishers are down.
 *
 * Exchange / Queue / Routing-Key names match order-service application.yaml exactly.
 */
@Configuration
public class RabbitMQConfig {

    // ── Exchange names (match order-service & payment-service exactly) ─────────
    @Value("${rabbitmq.exchange.order}")        private String orderExchange;
    @Value("${rabbitmq.exchange.notification}") private String notificationExchange;

    // ── Queue names ────────────────────────────────────────────────────────────
    @Value("${rabbitmq.queue.order-placed}")    private String qOrderPlaced;
    @Value("${rabbitmq.queue.order-confirmed}") private String qOrderConfirmed;
    @Value("${rabbitmq.queue.order-preparing}") private String qOrderPreparing;
    @Value("${rabbitmq.queue.order-picked-up}") private String qOrderPickedUp;
    @Value("${rabbitmq.queue.order-delivered}") private String qOrderDelivered;
    @Value("${rabbitmq.queue.order-cancelled}") private String qOrderCancelled;
    @Value("${rabbitmq.queue.notification}")    private String qNotification;
    @Value("${rabbitmq.queue.payment-success}") private String qPaymentSuccess;
    @Value("${rabbitmq.queue.payment-refund}")  private String qPaymentRefund;
    @Value("${rabbitmq.queue.broadcast}")       private String qBroadcast;

    // ── Routing keys ───────────────────────────────────────────────────────────
    @Value("${rabbitmq.routing-key.order-placed}")    private String rkPlaced;
    @Value("${rabbitmq.routing-key.order-confirmed}") private String rkConfirmed;
    @Value("${rabbitmq.routing-key.order-preparing}") private String rkPreparing;
    @Value("${rabbitmq.routing-key.order-picked-up}") private String rkPickedUp;
    @Value("${rabbitmq.routing-key.order-delivered}") private String rkDelivered;
    @Value("${rabbitmq.routing-key.order-cancelled}") private String rkCancelled;
    @Value("${rabbitmq.routing-key.notification}")    private String rkNotification;
    @Value("${rabbitmq.routing-key.payment-success}") private String rkPaymentSuccess;
    @Value("${rabbitmq.routing-key.payment-refund}")  private String rkPaymentRefund;
    @Value("${rabbitmq.routing-key.broadcast}")       private String rkBroadcast;

    // ═══════════════════════════════════════════════════════════════════════
    //  EXCHANGES (durable — survive broker restart)
    // ═══════════════════════════════════════════════════════════════════════

    @Bean
    public TopicExchange orderTopicExchange() {
        return ExchangeBuilder.topicExchange(orderExchange).durable(true).build();
    }

    @Bean
    public TopicExchange notificationTopicExchange() {
        return ExchangeBuilder.topicExchange(notificationExchange).durable(true).build();
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  QUEUES (durable)
    // ═══════════════════════════════════════════════════════════════════════

    @Bean public Queue queueOrderPlaced()    { return QueueBuilder.durable(qOrderPlaced).build(); }
    @Bean public Queue queueOrderConfirmed() { return QueueBuilder.durable(qOrderConfirmed).build(); }
    @Bean public Queue queueOrderPreparing() { return QueueBuilder.durable(qOrderPreparing).build(); }
    @Bean public Queue queueOrderPickedUp()  { return QueueBuilder.durable(qOrderPickedUp).build(); }
    @Bean public Queue queueOrderDelivered() { return QueueBuilder.durable(qOrderDelivered).build(); }
    @Bean public Queue queueOrderCancelled() { return QueueBuilder.durable(qOrderCancelled).build(); }
    @Bean public Queue queueNotification()   { return QueueBuilder.durable(qNotification).build(); }
    @Bean public Queue queuePaymentSuccess() { return QueueBuilder.durable(qPaymentSuccess).build(); }
    @Bean public Queue queuePaymentRefund()  { return QueueBuilder.durable(qPaymentRefund).build(); }
    @Bean public Queue queueBroadcast()      { return QueueBuilder.durable(qBroadcast).build(); }

    // ═══════════════════════════════════════════════════════════════════════
    //  BINDINGS
    // ═══════════════════════════════════════════════════════════════════════

    @Bean public Binding bindingOrderPlaced()
    { return BindingBuilder.bind(queueOrderPlaced()).to(orderTopicExchange()).with(rkPlaced); }

    @Bean public Binding bindingOrderConfirmed()
    { return BindingBuilder.bind(queueOrderConfirmed()).to(orderTopicExchange()).with(rkConfirmed); }

    @Bean public Binding bindingOrderPreparing()
    { return BindingBuilder.bind(queueOrderPreparing()).to(orderTopicExchange()).with(rkPreparing); }

    @Bean public Binding bindingOrderPickedUp()
    { return BindingBuilder.bind(queueOrderPickedUp()).to(orderTopicExchange()).with(rkPickedUp); }

    @Bean public Binding bindingOrderDelivered()
    { return BindingBuilder.bind(queueOrderDelivered()).to(orderTopicExchange()).with(rkDelivered); }

    @Bean public Binding bindingOrderCancelled()
    { return BindingBuilder.bind(queueOrderCancelled()).to(orderTopicExchange()).with(rkCancelled); }

    @Bean public Binding bindingNotification()
    { return BindingBuilder.bind(queueNotification()).to(notificationTopicExchange()).with(rkNotification); }

    @Bean public Binding bindingPaymentSuccess()
    { return BindingBuilder.bind(queuePaymentSuccess()).to(notificationTopicExchange()).with(rkPaymentSuccess); }

    @Bean public Binding bindingPaymentRefund()
    { return BindingBuilder.bind(queuePaymentRefund()).to(notificationTopicExchange()).with(rkPaymentRefund); }

    @Bean public Binding bindingBroadcast()
    { return BindingBuilder.bind(queueBroadcast()).to(notificationTopicExchange()).with(rkBroadcast); }

    // ═══════════════════════════════════════════════════════════════════════
    //  SERIALIZATION — JSON (same as all other QuickBite services)
    // ═══════════════════════════════════════════════════════════════════════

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