package com.fahrul.spring.polos.tanpakeju.model;
import java.math.BigDecimal;

public record OrderItem(
        Long id,
        Long orderId,
        Long productId,
        String productName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal subTotal
) {
}
