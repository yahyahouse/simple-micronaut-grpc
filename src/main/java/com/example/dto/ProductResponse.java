package com.example.dto;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO (Data Transfer Object) untuk response data produk.
 * Digunakan untuk mengembalikan data produk dari REST API.
 * Field createdAt dikonversi menjadi String untuk serialisasi JSON.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Introspected
@Serdeable
public class ProductResponse {

    /** ID unik produk */
    private Long id;

    /** Nama produk */
    private String name;

    /** Deskripsi produk */
    private String description;

    /** Harga produk */
    private Double price;

    /** Jumlah stok tersedia */
    private Integer stock;

    /** Waktu pembuatan produk dalam format ISO 8601 */
    private String createdAt;
}
