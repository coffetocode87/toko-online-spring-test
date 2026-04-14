package com.fahrul.spring.polos.tanpakeju.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Product(
        Long id,
        Long categoryId,
        String categoryName,
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

