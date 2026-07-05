package com.example.order.kafka;

import com.example.order.event.FlashSaleOrderEvent;
import com.example.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class FlashSaleOrderEventConsumer {

    private final OrderService orderService;

    @KafkaListener(
            topics = "${app.kafka.topic.flash-sale-orders}",
            groupId = "${app.kafka.group.flashsale}",
            containerFactory = "flashSaleKafkaListenerContainerFactory"
    )
    public void consumeFlashSaleOrderEvent(FlashSaleOrderEvent event) {
        log.info("ORDER SERVICE");
        log.info("Flash Sale Order Event Received");
        log.info("Product ID : {}", event.getProductId());
        log.info("Saving order into PostgreSQL");

        orderService.createOrderFromFlashSale(event);

        log.info("Flash sale order saved successfully");
    }
}
