package com.example.order.service.impl;

import com.example.order.dto.OrderRequest;
import com.example.order.dto.OrderResponse;
import com.example.order.entity.Order;
import com.example.order.entity.OrderStatus;
import com.example.order.event.FlashSaleOrderEvent;
import com.example.order.event.OrderCreatedEvent;
import com.example.order.exception.ResourceNotFoundException;
import com.example.order.kafka.OrderEventProducer;
import com.example.order.repository.OrderRepository;
import com.example.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;

    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        log.info("Creating order for customer={}, product={}", request.getCustomerName(), request.getProductName());

        Order order = Order.builder()
                .customerName(request.getCustomerName())
                .customerEmail(request.getCustomerEmail())
                .productName(request.getProductName())
                .quantity(request.getQuantity())
                .totalPrice(request.getTotalPrice())
                .orderStatus(OrderStatus.PENDING)
                .build();

        Order saved = orderRepository.save(order);

        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .orderId(saved.getId())
                .customerName(saved.getCustomerName())
                .customerEmail(saved.getCustomerEmail())
                .productName(saved.getProductName())
                .quantity(saved.getQuantity())
                .totalPrice(saved.getTotalPrice())
                .createdAt(saved.getCreatedAt())
                .build();

        orderEventProducer.publishOrderCreatedEvent(event);

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public void updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        order.setOrderStatus(status);
        orderRepository.save(order);

        log.info("Order id={} status updated to {}", orderId, status);
    }

    @Override
    @Transactional
    public void createOrderFromFlashSale(FlashSaleOrderEvent event) {
        BigDecimal totalPrice = event.getPrice().multiply(BigDecimal.valueOf(event.getQuantity()));

        Order order = Order.builder()
                .customerName(event.getCustomerName())
                .customerEmail(event.getCustomerEmail())
                .productName(event.getProductName())
                .quantity(event.getQuantity())
                .totalPrice(totalPrice)
                .orderStatus(OrderStatus.PENDING)
                .build();

        Order saved = orderRepository.save(order);

        log.info("Flash sale order id={} created for product={}", saved.getId(), event.getProductName());
    }

    private OrderResponse mapToResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .customerName(order.getCustomerName())
                .customerEmail(order.getCustomerEmail())
                .productName(order.getProductName())
                .quantity(order.getQuantity())
                .totalPrice(order.getTotalPrice())
                .createdAt(order.getCreatedAt())
                .build();
    }
}
