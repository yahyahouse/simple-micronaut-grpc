package com.example.controller;

import com.example.dto.ProductRequest;
import com.example.dto.ProductResponse;
import com.example.service.ProductService;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.*;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * Controller REST API untuk endpoint manajemen produk.
 * Mengekspos operasi CRUD melalui HTTP dengan format JSON.
 *
 * Base URL: /api/products
 *
 * Endpoint yang tersedia:
 *   GET    /api/products         - Daftar semua produk
 *   GET    /api/products/{id}    - Detail produk by ID
 *   POST   /api/products         - Tambah produk baru
 *   PUT    /api/products/{id}    - Update produk
 *   DELETE /api/products/{id}    - Hapus produk
 */
@Controller("/api/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class ProductController {

    private final ProductService productService;

    /**
     * Constructor injection untuk ProductService.
     *
     * @param productService service yang berisi logika bisnis produk
     */
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Mengambil semua produk yang tersedia.
     *
     * @return daftar semua produk dalam format JSON
     */
    @Get
    public List<ProductResponse> listProducts() {
        log.debug("REST: Menerima request GET /api/products");
        List<ProductResponse> products = productService.findAll();
        log.debug("REST: Mengembalikan {} produk", products.size());
        return products;
    }

    /**
     * Mengambil detail satu produk berdasarkan ID.
     *
     * @param id ID produk yang dicari
     * @return data produk jika ditemukan, atau 404 jika tidak ada
     */
    @Get("/{id}")
    public ProductResponse getProduct(Long id) {
        log.debug("REST: Menerima request GET /api/products/{}", id);
        ProductResponse response = productService.findById(id);
        log.debug("REST: Mengembalikan produk: {}", response.getName());
        return response;
    }

    /**
     * Membuat produk baru.
     *
     * @param request data produk baru (divalidasi dengan @Valid)
     * @return data produk yang berhasil dibuat dengan HTTP status 201 Created
     */
    @Post
    @Status(HttpStatus.CREATED)
    public ProductResponse createProduct(@Body @Valid ProductRequest request) {
        log.debug("REST: Menerima request POST /api/products - Nama: {}", request.getName());
        ProductResponse response = productService.create(request);
        log.info("REST: Produk baru berhasil dibuat - ID: {}", response.getId());
        return response;
    }

    /**
     * Memperbarui data produk yang sudah ada.
     *
     * @param id      ID produk yang akan diperbarui
     * @param request data baru untuk menggantikan data lama (divalidasi dengan @Valid)
     * @return data produk setelah diperbarui
     */
    @Put("/{id}")
    public ProductResponse updateProduct(Long id, @Body @Valid ProductRequest request) {
        log.debug("REST: Menerima request PUT /api/products/{}", id);
        ProductResponse response = productService.update(id, request);
        log.info("REST: Produk dengan ID {} berhasil diperbarui", id);
        return response;
    }

    /**
     * Menghapus produk berdasarkan ID.
     *
     * @param id ID produk yang akan dihapus
     * @return HTTP 204 No Content jika berhasil dihapus
     */
    @Delete("/{id}")
    public HttpResponse<Void> deleteProduct(Long id) {
        log.debug("REST: Menerima request DELETE /api/products/{}", id);
        productService.delete(id);
        log.info("REST: Produk dengan ID {} berhasil dihapus", id);
        return HttpResponse.noContent();
    }
}
