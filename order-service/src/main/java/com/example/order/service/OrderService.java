package com.example.order.service;

import com.example.order.dto.OrderRequest;
import com.example.order.dto.OrderResponse;
import com.example.order.entity.OrderStatus;
import com.example.order.event.FlashSaleOrderEvent;

public interface OrderService {

    OrderResponse createOrder(OrderRequest request);

    void updateOrderStatus(Long orderId, OrderStatus status);

    void createOrderFromFlashSale(FlashSaleOrderEvent event);
}
