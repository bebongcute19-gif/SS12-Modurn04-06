package com.example.product.service.impl;

import com.example.product.dto.FlashSalePurchaseRequest;
import com.example.product.dto.FlashSalePurchaseResponse;
import com.example.product.entity.Product;
import com.example.product.event.FlashSaleOrderEvent;
import com.example.product.exception.ResourceNotFoundException;
import com.example.product.kafka.FlashSaleEventProducer;
import com.example.product.repository.ProductRepository;
import com.example.product.service.FlashSaleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlashSaleServiceImpl implements FlashSaleService {

    private static final String STOCK_KEY_PREFIX = "flashsale:stock:";
    private static final String LOCK_KEY_PREFIX = "lock:product:";
    private static final long WAIT_TIME_SECONDS = 3L;
    private static final long LEASE_TIME_SECONDS = 5L;

    private final ProductRepository productRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RedissonClient redissonClient;
    private final FlashSaleEventProducer flashSaleEventProducer;

    @Override
    public void startFlashSale(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

        String stockKey = STOCK_KEY_PREFIX + productId;
        redisTemplate.opsForValue().set(stockKey, String.valueOf(product.getStock()));

        log.info("Flash Sale started for product id={} with stock={}", productId, product.getStock());
    }

    @Override
    public FlashSalePurchaseResponse purchaseFlashSaleProduct(Long productId, FlashSalePurchaseRequest request) {
        String threadName = Thread.currentThread().getName();
        String lockKey = LOCK_KEY_PREFIX + productId;
        String stockKey = STOCK_KEY_PREFIX + productId;
        RLock lock = redissonClient.getLock(lockKey);

        boolean isLocked = false;
        try {
            log.info("{} - Trying to acquire lock: {}", threadName, lockKey);
            isLocked = lock.tryLock(WAIT_TIME_SECONDS, LEASE_TIME_SECONDS, TimeUnit.SECONDS);

            if (!isLocked) {
                log.info("{} - Could not acquire lock. Product Sold Out", threadName);
                return FlashSalePurchaseResponse.soldOut();
            }

            log.info("{} - Lock acquired", threadName);

            Object stockValue = redisTemplate.opsForValue().get(stockKey);
            int currentStock = stockValue != null ? Integer.parseInt(String.valueOf(stockValue)) : 0;

            if (currentStock <= 0 || currentStock < request.getQuantity()) {
                log.info("{} - Product Sold Out", threadName);
                return FlashSalePurchaseResponse.soldOut();
            }

            redisTemplate.opsForValue().decrement(stockKey, request.getQuantity());
            log.info("{} - Redis stock decreased for product id={}", threadName, productId);

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

            FlashSaleOrderEvent event = FlashSaleOrderEvent.builder()
                    .productId(productId)
                    .productName(product.getName())
                    .customerName(request.getCustomerName())
                    .customerEmail(request.getCustomerEmail())
                    .quantity(request.getQuantity())
                    .price(product.getPrice())
                    .purchasedAt(LocalDateTime.now())
                    .build();

            flashSaleEventProducer.publishFlashSaleOrderEvent(event);

            log.info("{} - Purchase successful", threadName);
            return FlashSalePurchaseResponse.success();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while trying to acquire lock for product: " + productId, e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.info("{} - Unlock completed", threadName);
            }
        }
    }
}
