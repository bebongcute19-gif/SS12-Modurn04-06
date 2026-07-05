package com.example.notification.kafka;

import com.example.notification.event.FlashSaleOrderEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class FlashSaleNotificationConsumer {

    @KafkaListener(
            topics = "${app.kafka.topic.flash-sale-orders}",
            groupId = "${app.kafka.group.flashsale}",
            containerFactory = "flashSaleKafkaListenerContainerFactory"
    )
    public void consumeFlashSaleOrderEvent(FlashSaleOrderEvent event) {
        log.info("NOTIFICATION SERVICE");
        log.info("Flash Sale Purchase Success.");
        log.info("Product ID : {}", event.getProductId());
        log.info("Customer : {}", event.getCustomerName());
    }
}
