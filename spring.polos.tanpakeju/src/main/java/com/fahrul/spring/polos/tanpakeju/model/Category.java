package com.fahrul.spring.polos.tanpakeju.model;

import java.time.LocalDateTime;

public record Category(Long id, String name, String description, LocalDateTime createdAt, LocalDateTime updatedAt) {
}
