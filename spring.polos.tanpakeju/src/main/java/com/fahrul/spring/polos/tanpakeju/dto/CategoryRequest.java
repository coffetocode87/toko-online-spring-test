package com.fahrul.spring.polos.tanpakeju.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "Nama kategori wajib diisi")
        @Size(max = 100, message = "Nama kategori maksimal 100 karakter")
        String name,

        @Size(max = 255, message = "Deskripsi maksimal 255 karakter")
        String description
) {
}
