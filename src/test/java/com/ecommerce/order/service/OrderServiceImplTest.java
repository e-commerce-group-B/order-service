package com.ecommerce.order.service;

import com.ecommerce.order.client.ProductClient;
import com.ecommerce.order.dto.OrderEvent;
import com.ecommerce.order.dto.OrderRequest;
import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.dto.ProductDto;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.exception.ProductNotFoundException;
import com.ecommerce.order.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link OrderServiceImpl}.
 *
 * <p>Covers the order-creation business logic in isolation by mocking the
 * repository, product client and event publisher. Verifies total-price
 * calculation, persistence, event publishing, and failure handling when the
 * referenced product does not exist.
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductClient productClient;

    @Mock
    private OrderEventPublisher eventPublisher;

    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderServiceImpl(orderRepository, productClient, eventPublisher);
    }

    @Test
    void createOrder_happyPath_calculatesTotalPersistsAndPublishes() {
        OrderRequest request = OrderRequest.builder()
                .customerId(100L)
                .productId(1L)
                .quantity(3)
                .build();

        ProductDto product = ProductDto.builder()
                .productId(1L)
                .name("Laptop")
                .unitPrice(new BigDecimal("1200.00"))
                .build();
        when(productClient.getProductById(1L)).thenReturn(product);

        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            o.setOrderId(500L);
            return o;
        });

        OrderResponse response = orderService.createOrder(request);

        // total price = 1200.00 * 3 = 3600.00
        assertThat(response.getTotalPrice()).isEqualByComparingTo("3600.00");
        assertThat(response.getOrderId()).isEqualTo(500L);
        assertThat(response.getProductName()).isEqualTo("Laptop");
        assertThat(response.getStatus()).isEqualTo("CREATED");

        verify(productClient).getProductById(1L);
        verify(orderRepository, times(1)).save(any(Order.class));

        ArgumentCaptor<OrderEvent> eventCaptor = ArgumentCaptor.forClass(OrderEvent.class);
        verify(eventPublisher, times(1)).publish(eventCaptor.capture());
        assertThat(eventCaptor.getValue().getOrderId()).isEqualTo(500L);
        assertThat(eventCaptor.getValue().getTotalPrice()).isEqualByComparingTo("3600.00");
    }

    @Test
    void createOrder_calculatesTotalPrice_withFractionalUnitPrice() {
        OrderRequest request = OrderRequest.builder()
                .customerId(100L)
                .productId(2L)
                .quantity(4)
                .build();

        ProductDto product = ProductDto.builder()
                .productId(2L)
                .name("USB Cable")
                .unitPrice(new BigDecimal("19.99"))
                .build();
        when(productClient.getProductById(2L)).thenReturn(product);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            o.setOrderId(501L);
            return o;
        });

        OrderResponse response = orderService.createOrder(request);

        // total price = 19.99 * 4 = 79.96
        assertThat(response.getTotalPrice()).isEqualByComparingTo("79.96");
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(eventPublisher, times(1)).publish(any(OrderEvent.class));
    }

    @Test
    void createOrder_throws_whenProductMissing_andDoesNotPersistOrPublish() {
        OrderRequest request = OrderRequest.builder()
                .customerId(100L)
                .productId(99L)
                .quantity(1)
                .build();
        when(productClient.getProductById(99L)).thenThrow(new ProductNotFoundException(99L));

        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(ProductNotFoundException.class);

        verify(orderRepository, never()).save(any());
        verify(eventPublisher, never()).publish(any());
    }
}
