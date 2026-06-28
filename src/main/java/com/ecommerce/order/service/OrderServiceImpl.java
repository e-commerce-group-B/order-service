package com.ecommerce.order.service;

import com.ecommerce.order.client.ProductClient;
import com.ecommerce.order.dto.OrderEvent;
import com.ecommerce.order.dto.OrderRequest;
import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.dto.ProductDto;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final OrderEventPublisher eventPublisher;

    public OrderServiceImpl(OrderRepository orderRepository,
                            ProductClient productClient,
                            OrderEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.productClient = productClient;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        log.info("Creating order for customerId: {}, productId: {}",
                request.getCustomerId(), request.getProductId());


        ProductDto product = productClient.getProductById(request.getProductId());


        BigDecimal totalPrice = product.getUnitPrice()
                .multiply(BigDecimal.valueOf(request.getQuantity()));


        Order order = Order.builder()
                .customerId(request.getCustomerId())
                .productId(product.getProductId())
                .productName(product.getName())
                .quantity(request.getQuantity())
                .totalPrice(totalPrice)
                .orderDate(LocalDateTime.now())
                .status("CREATED")
                .build();
        Order saved = orderRepository.save(order);
        log.info("Order persisted with id: {}", saved.getOrderId());

      
        OrderEvent event = OrderEvent.builder()
                .orderId(saved.getOrderId())
                .customerId(saved.getCustomerId())
                .productId(saved.getProductId())
                .productName(saved.getProductName())
                .quantity(saved.getQuantity())
                .totalPrice(saved.getTotalPrice())
                .timestamp(LocalDateTime.now())
                .build();
        eventPublisher.publish(event);

        return toResponse(saved);
    }

    private OrderResponse toResponse(Order order) {
        return OrderResponse.builder()
                .orderId(order.getOrderId())
                .customerId(order.getCustomerId())
                .productId(order.getProductId())
                .productName(order.getProductName())
                .quantity(order.getQuantity())
                .totalPrice(order.getTotalPrice())
                .orderDate(order.getOrderDate())
                .status(order.getStatus())
                .build();
    }
}
