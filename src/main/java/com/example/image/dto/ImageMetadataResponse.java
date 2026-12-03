package com.example.image.dto;

import java.time.LocalDateTime;

public record ImageMetadataResponse(
        Long id,
        String originalFilename,
        String contentType,
        long size,
        int width,
        int height,
        String format,
        LocalDateTime createdAt) {
}