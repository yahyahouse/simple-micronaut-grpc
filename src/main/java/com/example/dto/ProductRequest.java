package com.example.dto;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO (Data Transfer Object) untuk request pembuatan atau update produk.
 * Digunakan pada endpoint REST API POST dan PUT.
 * Anotasi @Introspected diperlukan untuk GraalVM Native Image.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Introspected
@Serdeable
public class ProductRequest {

    /**
     * Nama produk, tidak boleh kosong atau null.
     */
    @NotBlank(message = "Nama produk tidak boleh kosong")
    private String name;

    /**
     * Deskripsi produk (opsional).
     */
    private String description;

    /**
     * Harga produk, harus berupa angka positif.
     */
    @NotNull(message = "Harga produk tidak boleh null")
    @Positive(message = "Harga produk harus lebih dari 0")
    private Double price;

    /**
     * Jumlah stok produk, harus berupa angka non-negatif.
     */
    @NotNull(message = "Stok produk tidak boleh null")
    @PositiveOrZero(message = "Stok produk tidak boleh negatif")
    private Integer stock;
}
