package com.example.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity JPA yang merepresentasikan data produk di database.
 * Lombok digunakan untuk mengurangi boilerplate code.
 */
@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    /**
     * ID produk, di-generate otomatis oleh database.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nama produk, tidak boleh kosong.
     */
    @Column(nullable = false, length = 255)
    private String name;

    /**
     * Deskripsi detail produk.
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * Harga produk, tidak boleh null.
     */
    @Column(nullable = false)
    private Double price;

    /**
     * Jumlah stok tersedia, tidak boleh null.
     */
    @Column(nullable = false)
    private Integer stock;

    /**
     * Waktu produk dibuat, diisi otomatis saat create.
     */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /**
     * Callback JPA yang dijalankan sebelum entity disimpan pertama kali.
     * Mengisi createdAt secara otomatis.
     */
    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}
