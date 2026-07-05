package com.example.product.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FlashSalePurchaseResponse {

    private boolean success;
    private String message;

    public static FlashSalePurchaseResponse soldOut() {
        return new FlashSalePurchaseResponse(false, "Product Sold Out");
    }

    public static FlashSalePurchaseResponse success() {
        return new FlashSalePurchaseResponse(true, "Flash Sale Purchase Success");
    }
}
