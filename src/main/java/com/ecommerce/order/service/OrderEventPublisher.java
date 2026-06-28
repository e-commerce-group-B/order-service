package com.ecommerce.order.service;

import com.ecommerce.order.dto.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Component
public class OrderEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(OrderEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public OrderEventPublisher(RabbitTemplate rabbitTemplate,
                               @Value("${rabbitmq.exchange:order-exchange}") String exchange,
                               @Value("${rabbitmq.routing-key:order.created}") String routingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    public void publish(OrderEvent event) {
        log.info("Publishing order event for orderId: {}", event.getOrderId());
        rabbitTemplate.convertAndSend(exchange, routingKey, event);
        log.info("Order event published to exchange '{}' with routing key '{}'", exchange, routingKey);
    }
}
