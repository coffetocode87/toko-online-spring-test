package com.fahrul.spring.polos.tanpakeju.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OrderRequest(
        @NotNull(message = "Customer ID wajib diisi")
        Long customerId,

        @Size(max = 255, message = "Catatan maksimal 255 karakter")
        String notes,

        @NotEmpty(message = "Order minimal memiliki 1 item")
        List<@Valid OrderItemRequest> items
) {
}

