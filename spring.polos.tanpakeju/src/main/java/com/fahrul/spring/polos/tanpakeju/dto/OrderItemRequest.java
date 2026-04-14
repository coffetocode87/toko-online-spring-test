package com.fahrul.spring.polos.tanpakeju.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderItemRequest(
        @NotNull(message = "Product ID wajib diisi")
        Long productId,

        @NotNull(message = "Quantity wajib diisi")
        @Min(value = 1, message = "Quantity minimal 1")
        Integer quantity
) {
}
