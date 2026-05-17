package com.quickbite.review.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Declares the review topic exchange and the two rating-update queues.
 * review-service is a PRODUCER here — restaurant-service and
 * delivery-service are the consumers.
 */
@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.exchange.review}")
    private String reviewExchange;

    @Value("${rabbitmq.queue.restaurant-rating-update}")
    private String queueRestaurantRating;

    @Value("${rabbitmq.queue.agent-rating-update}")
    private String queueAgentRating;

    @Value("${rabbitmq.routing-key.restaurant-rating-update}")
    private String rkRestaurantRating;

    @Value("${rabbitmq.routing-key.agent-rating-update}")
    private String rkAgentRating;

    @Bean
    public TopicExchange reviewTopicExchange() {
        return ExchangeBuilder.topicExchange(reviewExchange).durable(true).build();
    }

    @Bean
    public Queue queueRestaurantRatingUpdate() {
        return QueueBuilder.durable(queueRestaurantRating).build();
    }

    @Bean
    public Queue queueAgentRatingUpdate() {
        return QueueBuilder.durable(queueAgentRating).build();
    }

    @Bean
    public Binding bindingRestaurantRating() {
        return BindingBuilder.bind(queueRestaurantRatingUpdate())
                .to(reviewTopicExchange()).with(rkRestaurantRating);
    }

    @Bean
    public Binding bindingAgentRating() {
        return BindingBuilder.bind(queueAgentRatingUpdate())
                .to(reviewTopicExchange()).with(rkAgentRating);
    }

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