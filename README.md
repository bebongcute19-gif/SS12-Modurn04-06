# Flash Sale Feature

Extends the existing platform with a Flash Sale flow that prevents overselling using Redis stock counters and a Redisson distributed lock, then hands off order creation and notification to Kafka.

## New/modified files by project

### product-service (extends the existing product-cache / distributed-lock / pub-sub project)

- `build.gradle` — added `spring-kafka`
- `src/main/resources/application.properties` — added Kafka producer config and `flash-sale-orders` topic
- `event/FlashSaleOrderEvent.java` — new
- `dto/FlashSalePurchaseRequest.java` — new
- `dto/FlashSalePurchaseResponse.java` — new
- `config/KafkaProducerConfig.java` — new
- `kafka/FlashSaleEventProducer.java` — new
- `service/FlashSaleService.java` — new
- `service/impl/FlashSaleServiceImpl.java` — new
- `controller/FlashSaleController.java` — new

### order-service (extends order-kafka-microservices)

- `event/FlashSaleOrderEvent.java` — new
- `config/KafkaConsumerConfig.java` — updated, adds a second consumer/container-factory pair for `flash-sale-orders` alongside the existing `shipping-events` consumer (unchanged)
- `kafka/FlashSaleOrderEventConsumer.java` — new
- `service/OrderService.java` — updated, adds `createOrderFromFlashSale`
- `service/impl/OrderServiceImpl.java` — updated, implements `createOrderFromFlashSale`; existing methods untouched
- `src/main/resources/application.properties` — added `flash-sale-orders` topic and `order-flashsale-group`

### notification-service (extends order-kafka-microservices)

- `event/FlashSaleOrderEvent.java` — new
- `config/KafkaConsumerConfig.java` — updated, adds a second consumer/container-factory pair for `flash-sale-orders` alongside the existing `shipping-events` consumer (unchanged)
- `kafka/FlashSaleNotificationConsumer.java` — new
- `src/main/resources/application.properties` — added `flash-sale-orders` topic and `notification-flashsale-group`

## Flow

1. `POST /api/flashsale/start/{productId}` on product-service reads the product's current stock from PostgreSQL and writes it into Redis as `flashsale:stock:{productId}`.
2. `POST /api/flashsale/purchase/{productId}` with `{ "customerName", "customerEmail", "quantity" }`:
   - Acquires a Redisson lock `lock:product:{id}` (waitTime 3s, leaseTime 5s).
   - Reads `flashsale:stock:{productId}`; if stock is `<= 0` or less than the requested quantity, returns `Product Sold Out` (HTTP 409) and creates no order.
   - Otherwise atomically decrements the Redis stock, publishes a `FlashSaleOrderEvent` to `flash-sale-orders`, and releases the lock in `finally`.
3. `order-service` consumes `flash-sale-orders` (group `order-flashsale-group`) and saves a new `Order` (status `PENDING`) into PostgreSQL.
4. `notification-service` consumes `flash-sale-orders` (group `notification-flashsale-group`) and logs `Flash Sale Purchase Success.`

## Existing functionality preserved

- Product Redis cache (`@Cacheable`, `@CacheEvict`, TTL) — untouched.
- Redisson distributed lock for normal purchases (`purchaseProduct`) — untouched, and the flash sale flow reuses the same `lock:product:{id}` key format.
- Redis Pub/Sub for promotion updates — untouched.
- `order-events`, `shipping-events` producers/consumers — untouched; `flash-sale-orders` is wired in as an additional, independent topic/group in each service.
