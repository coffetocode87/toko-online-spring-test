package com.fahrul.spring.polos.tanpakeju.model;


import java.time.LocalDateTime;

public record Customer(
        Long id,
        String name,
        String email,
        String phone,
        String city,
        LocalDateTime createdAt
) {
}
