package com.example.notification.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FlashSaleOrderEvent implements Serializable {

    private Long productId;
    private String productName;
    private String customerName;
    private String customerEmail;
    private Integer quantity;
    private BigDecimal price;
    private LocalDateTime purchasedAt;
}
