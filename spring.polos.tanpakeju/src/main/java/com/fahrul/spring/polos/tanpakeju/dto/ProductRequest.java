package com.fahrul.spring.polos.tanpakeju.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductRequest(@NotNull(message = "Category ID wajib diisi") Long categoryId,

		@NotBlank(message = "Nama produk wajib diisi") @Size(max = 150, message = "Nama produk maksimal 150 karakter") String name,

		@Size(max = 255, message = "Deskripsi maksimal 255 karakter") String description,

		@NotNull(message = "Harga wajib diisi") @DecimalMin(value = "0.0", inclusive = false, message = "Harga harus lebih besar dari 0") BigDecimal price,

		@NotNull(message = "Stok wajib diisi") @Min(value = 0, message = "Stok tidak boleh negatif") Integer stock) {
}
