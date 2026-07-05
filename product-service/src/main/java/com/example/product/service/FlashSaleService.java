package com.example.product.service;

import com.example.product.dto.FlashSalePurchaseRequest;
import com.example.product.dto.FlashSalePurchaseResponse;

public interface FlashSaleService {

    void startFlashSale(Long productId);

    FlashSalePurchaseResponse purchaseFlashSaleProduct(Long productId, FlashSalePurchaseRequest request);
}
