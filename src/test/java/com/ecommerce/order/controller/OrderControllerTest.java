package com.ecommerce.order.controller;

import com.ecommerce.order.dto.OrderRequest;
import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.exception.ProductNotFoundException;
import com.ecommerce.order.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    @Test
    void createOrder_returns201() throws Exception {
        OrderRequest request = OrderRequest.builder()
                .customerId(100L)
                .productId(1L)
                .quantity(2)
                .build();
        OrderResponse response = OrderResponse.builder()
                .orderId(500L)
                .customerId(100L)
                .productId(1L)
                .productName("Laptop")
                .quantity(2)
                .totalPrice(new BigDecimal("2400.00"))
                .orderDate(LocalDateTime.now())
                .status("CREATED")
                .build();
        when(orderService.createOrder(any(OrderRequest.class))).thenReturn(response);

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderId").value(500))
                .andExpect(jsonPath("$.totalPrice").value(2400.00))
                .andExpect(jsonPath("$.status").value("CREATED"));
    }

    @Test
    void createOrder_returns400_whenQuantityInvalid() throws Exception {
        OrderRequest request = OrderRequest.builder()
                .customerId(100L)
                .productId(1L)
                .quantity(0)
                .build();

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createOrder_returns404_whenProductMissing() throws Exception {
        OrderRequest request = OrderRequest.builder()
                .customerId(100L)
                .productId(99L)
                .quantity(1)
                .build();
        when(orderService.createOrder(any(OrderRequest.class)))
                .thenThrow(new ProductNotFoundException(99L));

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }
}
