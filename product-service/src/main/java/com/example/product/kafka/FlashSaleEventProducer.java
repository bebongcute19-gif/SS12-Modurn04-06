package com.example.product.kafka;

import com.example.product.event.FlashSaleOrderEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class FlashSaleEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topic.flash-sale-orders}")
    private String flashSaleOrdersTopic;

    public void publishFlashSaleOrderEvent(FlashSaleOrderEvent event) {
        log.info("Publishing FlashSaleOrderEvent for productId={} to topic={}", event.getProductId(), flashSaleOrdersTopic);
        kafkaTemplate.send(flashSaleOrdersTopic, String.valueOf(event.getProductId()), event);
    }
}
