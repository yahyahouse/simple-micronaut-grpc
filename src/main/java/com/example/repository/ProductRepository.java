package com.example.repository;

import com.example.model.Product;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.repository.CrudRepository;

import java.util.List;

/**
 * Repository untuk operasi CRUD pada entity Product.
 * Micronaut Data akan menghasilkan implementasi secara otomatis saat kompilasi.
 * Menggunakan CrudRepository yang menyediakan operasi dasar: save, findById, findAll, delete.
 */
@Repository
public interface ProductRepository extends CrudRepository<Product, Long> {

    /**
     * Mengambil semua produk dari database.
     * Override untuk mengembalikan List<Product> bukan Iterable<Product>.
     *
     * @return daftar semua produk
     */
    @Override
    List<Product> findAll();
}
