package com.example.exception;

/**
 * Exception yang dilempar ketika produk tidak ditemukan di database.
 * Akan ditangkap oleh GlobalExceptionHandler dan mengembalikan HTTP 404.
 */
public class ProductNotFoundException extends RuntimeException {

    /**
     * Membuat exception dengan pesan yang menyertakan ID produk yang tidak ditemukan.
     *
     * @param id ID produk yang tidak ditemukan
     */
    public ProductNotFoundException(Long id) {
        super("Produk dengan ID " + id + " tidak ditemukan");
    }

    /**
     * Membuat exception dengan pesan kustom.
     *
     * @param message pesan error kustom
     */
    public ProductNotFoundException(String message) {
        super(message);
    }
}
