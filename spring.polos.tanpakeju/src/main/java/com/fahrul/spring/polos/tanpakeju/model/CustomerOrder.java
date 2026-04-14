package com.fahrul.spring.polos.tanpakeju.model;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CustomerOrder(
        Long id,
        Long customerId,
        String customerName,
        String status,
        String notes,
        BigDecimal totalAmount,
        LocalDateTime createdAt,
        List<OrderItem> items
) {
}