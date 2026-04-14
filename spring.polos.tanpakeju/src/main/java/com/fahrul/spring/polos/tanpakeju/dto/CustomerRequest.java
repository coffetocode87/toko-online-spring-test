package com.fahrul.spring.polos.tanpakeju.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CustomerRequest(
        @NotBlank(message = "Nama customer wajib diisi")
        @Size(max = 120, message = "Nama customer maksimal 120 karakter")
        String name,

        @NotBlank(message = "Email wajib diisi")
        @Email(message = "Format email tidak valid")
        @Size(max = 120, message = "Email maksimal 120 karakter")
        String email,

        @NotBlank(message = "Nomor telepon wajib diisi")
        @Size(max = 20, message = "Nomor telepon maksimal 20 karakter")
        String phone,

        @NotBlank(message = "Kota wajib diisi")
        @Size(max = 100, message = "Kota maksimal 100 karakter")
        String city
) {
}
