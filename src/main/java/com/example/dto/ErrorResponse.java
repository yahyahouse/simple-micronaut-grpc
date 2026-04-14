package com.example.dto;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO untuk response error yang terstandarisasi.
 * Dikembalikan oleh GlobalExceptionHandler saat terjadi kesalahan.
 * Format: { "status": 404, "message": "...", "timestamp": "..." }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Introspected
@Serdeable
public class ErrorResponse {

    /** HTTP status code (contoh: 404, 400, 500) */
    private int status;

    /** Pesan error yang menjelaskan kesalahan */
    private String message;

    /** Waktu terjadinya error dalam format ISO 8601 */
    private String timestamp;
}
