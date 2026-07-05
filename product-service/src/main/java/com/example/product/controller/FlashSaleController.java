package com.example.product.controller;

import com.example.product.dto.FlashSalePurchaseRequest;
import com.example.product.dto.FlashSalePurchaseResponse;
import com.example.product.service.FlashSaleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/flashsale")
@RequiredArgsConstructor
public class FlashSaleController {

    private final FlashSaleService flashSaleService;

    @PostMapping("/start/{productId}")
    public ResponseEntity<Void> startFlashSale(@PathVariable Long productId) {
        flashSaleService.startFlashSale(productId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/purchase/{productId}")
    public ResponseEntity<FlashSalePurchaseResponse> purchaseFlashSaleProduct(
            @PathVariable Long productId,
            @Valid @RequestBody FlashSalePurchaseRequest request) {

        FlashSalePurchaseResponse response = flashSaleService.purchaseFlashSaleProduct(productId, request);

        if (!response.isSuccess()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        return ResponseEntity.ok(response);
    }
}
