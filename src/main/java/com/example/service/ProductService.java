package com.example.service;

import com.example.dto.ProductRequest;
import com.example.dto.ProductResponse;
import com.example.exception.ProductNotFoundException;
import com.example.model.Product;
import com.example.repository.ProductRepository;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer yang berisi logika bisnis untuk manajemen produk.
 * Bertanggung jawab untuk validasi data, konversi antara entity dan DTO,
 * serta pemanggilan repository untuk operasi database.
 *
 * Menggunakan constructor injection sesuai best practice Micronaut.
 */
@Singleton
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    /**
     * Constructor injection untuk ProductRepository.
     * Micronaut akan secara otomatis meng-inject dependency ini.
     *
     * @param productRepository repository untuk akses data produk
     */
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Mengambil semua produk dari database.
     *
     * @return daftar ProductResponse semua produk
     */
    @Transactional
    public List<ProductResponse> findAll() {
        log.debug("Mengambil semua produk dari database");
        List<Product> products = productRepository.findAll();
        log.debug("Ditemukan {} produk", products.size());
        return products.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Mengambil satu produk berdasarkan ID.
     *
     * @param id ID produk yang dicari
     * @return ProductResponse data produk
     * @throws ProductNotFoundException jika produk tidak ditemukan
     */
    @Transactional
    public ProductResponse findById(Long id) {
        log.debug("Mencari produk dengan ID: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Produk dengan ID {} tidak ditemukan", id);
                    return new ProductNotFoundException(id);
                });
        return toResponse(product);
    }

    /**
     * Mengambil entity Product berdasarkan ID (untuk penggunaan internal).
     *
     * @param id ID produk yang dicari
     * @return entity Product
     * @throws ProductNotFoundException jika produk tidak ditemukan
     */
    @Transactional
    public Product findEntityById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    /**
     * Membuat produk baru dan menyimpannya ke database.
     *
     * @param request data produk baru yang akan dibuat
     * @return ProductResponse data produk yang berhasil dibuat
     */
    @Transactional
    public ProductResponse create(ProductRequest request) {
        log.debug("Membuat produk baru: {}", request.getName());

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stock(request.getStock())
                .createdAt(LocalDateTime.now())
                .build();

        Product savedProduct = productRepository.save(product);
        log.info("Produk baru berhasil dibuat dengan ID: {}", savedProduct.getId());

        return toResponse(savedProduct);
    }

    /**
     * Memperbarui data produk yang sudah ada.
     *
     * @param id      ID produk yang akan diperbarui
     * @param request data baru yang akan menggantikan data lama
     * @return ProductResponse data produk setelah diperbarui
     * @throws ProductNotFoundException jika produk tidak ditemukan
     */
    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        log.debug("Memperbarui produk dengan ID: {}", id);

        // Pastikan produk ada sebelum diperbarui
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Produk dengan ID {} tidak ditemukan untuk diperbarui", id);
                    return new ProductNotFoundException(id);
                });

        // Perbarui field yang diizinkan untuk diubah
        existingProduct.setName(request.getName());
        existingProduct.setDescription(request.getDescription());
        existingProduct.setPrice(request.getPrice());
        existingProduct.setStock(request.getStock());

        Product updatedProduct = productRepository.update(existingProduct);
        log.info("Produk dengan ID {} berhasil diperbarui", id);

        return toResponse(updatedProduct);
    }

    /**
     * Menghapus produk berdasarkan ID.
     *
     * @param id ID produk yang akan dihapus
     * @throws ProductNotFoundException jika produk tidak ditemukan
     */
    @Transactional
    public void delete(Long id) {
        log.debug("Menghapus produk dengan ID: {}", id);

        // Pastikan produk ada sebelum dihapus
        if (!productRepository.existsById(id)) {
            log.warn("Produk dengan ID {} tidak ditemukan untuk dihapus", id);
            throw new ProductNotFoundException(id);
        }

        productRepository.deleteById(id);
        log.info("Produk dengan ID {} berhasil dihapus", id);
    }

    /**
     * Mengkonversi entity Product menjadi DTO ProductResponse.
     * Method private helper yang digunakan secara internal.
     *
     * @param product entity produk yang akan dikonversi
     * @return ProductResponse hasil konversi
     */
    private ProductResponse toResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .createdAt(product.getCreatedAt() != null
                        ? product.getCreatedAt().toString()
                        : null)
                .build();
    }
}
