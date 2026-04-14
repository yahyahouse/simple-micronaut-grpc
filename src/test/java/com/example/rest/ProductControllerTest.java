package com.example.rest;

import com.example.dto.ErrorResponse;
import com.example.dto.ProductRequest;
import com.example.dto.ProductResponse;
import io.micronaut.core.type.Argument;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test untuk REST API ProductController.
 * Menggunakan @MicronautTest yang otomatis menjalankan embedded server.
 * Test ini mencakup:
 *   - Happy path: operasi CRUD lengkap
 *   - Not found: request ke ID yang tidak ada (404)
 *   - Validation error: request dengan data tidak valid (400)
 */
@MicronautTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductControllerTest {

    /**
     * HTTP client yang diarahkan ke base URL /api/products.
     * Micronaut akan otomatis menggunakan port random dari embedded server.
     */
    @Inject
    @Client("/api/products")
    HttpClient client;

    // ID produk yang dibuat pada test create, digunakan oleh test berikutnya
    private static Long createdProductId;

    // ==================== LIST PRODUCTS ====================

    /**
     * Test: GET /api/products - harus mengembalikan daftar produk.
     * Data dummy sudah dimasukkan oleh DataInitializer saat startup.
     */
    @Test
    @Order(1)
    @DisplayName("Harus berhasil mengambil semua produk")
    void testListProducts() {
        // Kirim request GET
        HttpResponse<List<ProductResponse>> response = client.toBlocking()
                .exchange(
                        HttpRequest.GET("/"),
                        Argument.listOf(ProductResponse.class)
                );

        // Verifikasi status 200 OK
        assertEquals(HttpStatus.OK, response.getStatus());
        assertNotNull(response.body());

        // Harus ada data dari DataInitializer
        assertFalse(response.body().isEmpty(), "Daftar produk seharusnya tidak kosong");
        assertTrue(response.body().size() >= 5, "Harus ada minimal 5 produk dari data dummy");
    }

    // ==================== GET BY ID ====================

    /**
     * Test: GET /api/products/1 - harus mengembalikan produk pertama.
     */
    @Test
    @Order(2)
    @DisplayName("Harus berhasil mengambil produk berdasarkan ID")
    void testGetProductById() {
        HttpResponse<ProductResponse> response = client.toBlocking()
                .exchange(
                        HttpRequest.GET("/1"),
                        ProductResponse.class
                );

        assertEquals(HttpStatus.OK, response.getStatus());
        assertNotNull(response.body());
        assertNotNull(response.body().getId());
        assertNotNull(response.body().getName());
        assertNotNull(response.body().getCreatedAt());
    }

    /**
     * Test: GET /api/products/99999 - harus mengembalikan 404 Not Found.
     * Skenario: request dengan ID yang tidak ada di database.
     */
    @Test
    @Order(3)
    @DisplayName("Harus mengembalikan 404 saat produk tidak ditemukan")
    void testGetProductNotFound() {
        HttpClientResponseException exception = assertThrows(
                HttpClientResponseException.class,
                () -> client.toBlocking()
                        .exchange(
                                HttpRequest.GET("/99999"),
                                ProductResponse.class
                        )
        );

        // Verifikasi status 404
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

        // Verifikasi format error response
        ErrorResponse errorResponse = exception.getResponse()
                .getBody(ErrorResponse.class)
                .orElse(null);

        assertNotNull(errorResponse, "Error response tidak boleh null");
        assertEquals(404, errorResponse.getStatus());
        assertNotNull(errorResponse.getMessage());
        assertNotNull(errorResponse.getTimestamp());
    }

    // ==================== CREATE PRODUCT ====================

    /**
     * Test: POST /api/products - harus berhasil membuat produk baru.
     * Skenario happy path dengan data yang valid.
     */
    @Test
    @Order(4)
    @DisplayName("Harus berhasil membuat produk baru")
    void testCreateProduct() {
        // Siapkan data produk baru
        ProductRequest request = ProductRequest.builder()
                .name("Produk Test Baru")
                .description("Deskripsi produk test untuk unit testing")
                .price(99000.0)
                .stock(100)
                .build();

        HttpResponse<ProductResponse> response = client.toBlocking()
                .exchange(
                        HttpRequest.POST("/", request),
                        ProductResponse.class
                );

        // Verifikasi status 201 Created
        assertEquals(HttpStatus.CREATED, response.getStatus());
        assertNotNull(response.body());

        // Verifikasi data yang dikembalikan sesuai dengan yang dikirim
        ProductResponse created = response.body();
        assertNotNull(created.getId(), "ID produk harus di-generate otomatis");
        assertEquals("Produk Test Baru", created.getName());
        assertEquals("Deskripsi produk test untuk unit testing", created.getDescription());
        assertEquals(99000.0, created.getPrice());
        assertEquals(100, created.getStock());
        assertNotNull(created.getCreatedAt(), "CreatedAt harus diisi otomatis");

        // Simpan ID untuk digunakan test berikutnya
        createdProductId = created.getId();
    }

    /**
     * Test: POST /api/products dengan nama kosong - harus mengembalikan 400.
     * Skenario validasi: field wajib tidak diisi.
     */
    @Test
    @Order(5)
    @DisplayName("Harus mengembalikan 400 saat nama produk kosong")
    void testCreateProductValidationError() {
        // Request dengan nama kosong (melanggar @NotBlank)
        ProductRequest invalidRequest = ProductRequest.builder()
                .name("")
                .description("Deskripsi valid")
                .price(10000.0)
                .stock(5)
                .build();

        HttpClientResponseException exception = assertThrows(
                HttpClientResponseException.class,
                () -> client.toBlocking()
                        .exchange(
                                HttpRequest.POST("/", invalidRequest),
                                ProductResponse.class
                        )
        );

        // Verifikasi status 400 Bad Request
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    /**
     * Test: POST /api/products dengan harga negatif - harus mengembalikan 400.
     * Skenario validasi: harga harus positif.
     */
    @Test
    @Order(6)
    @DisplayName("Harus mengembalikan 400 saat harga produk negatif")
    void testCreateProductNegativePrice() {
        ProductRequest invalidRequest = ProductRequest.builder()
                .name("Produk Valid")
                .description("Deskripsi valid")
                .price(-1000.0)  // Harga negatif, melanggar @Positive
                .stock(5)
                .build();

        HttpClientResponseException exception = assertThrows(
                HttpClientResponseException.class,
                () -> client.toBlocking()
                        .exchange(
                                HttpRequest.POST("/", invalidRequest),
                                ProductResponse.class
                        )
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    // ==================== UPDATE PRODUCT ====================

    /**
     * Test: PUT /api/products/{id} - harus berhasil memperbarui produk.
     * Menggunakan ID yang dibuat pada test createProduct.
     */
    @Test
    @Order(7)
    @DisplayName("Harus berhasil memperbarui produk yang ada")
    void testUpdateProduct() {
        assertNotNull(createdProductId, "ID produk yang dibuat sebelumnya harus ada");

        // Data update
        ProductRequest updateRequest = ProductRequest.builder()
                .name("Produk Test Diperbarui")
                .description("Deskripsi sudah diperbarui")
                .price(149000.0)
                .stock(200)
                .build();

        HttpResponse<ProductResponse> response = client.toBlocking()
                .exchange(
                        HttpRequest.PUT("/" + createdProductId, updateRequest),
                        ProductResponse.class
                );

        // Verifikasi status 200 OK
        assertEquals(HttpStatus.OK, response.getStatus());
        assertNotNull(response.body());

        // Verifikasi data sudah diperbarui
        ProductResponse updated = response.body();
        assertEquals(createdProductId, updated.getId());
        assertEquals("Produk Test Diperbarui", updated.getName());
        assertEquals(149000.0, updated.getPrice());
        assertEquals(200, updated.getStock());
    }

    /**
     * Test: PUT /api/products/99999 - harus mengembalikan 404.
     * Skenario: update produk yang tidak ada.
     */
    @Test
    @Order(8)
    @DisplayName("Harus mengembalikan 404 saat update produk yang tidak ada")
    void testUpdateProductNotFound() {
        ProductRequest request = ProductRequest.builder()
                .name("Nama Baru")
                .price(10000.0)
                .stock(1)
                .build();

        HttpClientResponseException exception = assertThrows(
                HttpClientResponseException.class,
                () -> client.toBlocking()
                        .exchange(
                                HttpRequest.PUT("/99999", request),
                                ProductResponse.class
                        )
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    // ==================== DELETE PRODUCT ====================

    /**
     * Test: DELETE /api/products/{id} - harus berhasil menghapus produk.
     * Menggunakan ID yang dibuat pada test createProduct.
     */
    @Test
    @Order(9)
    @DisplayName("Harus berhasil menghapus produk")
    void testDeleteProduct() {
        assertNotNull(createdProductId, "ID produk yang dibuat sebelumnya harus ada");

        HttpResponse<Void> response = client.toBlocking()
                .exchange(
                        HttpRequest.DELETE("/" + createdProductId),
                        Void.class
                );

        // Verifikasi status 204 No Content
        assertEquals(HttpStatus.NO_CONTENT, response.getStatus());
    }

    /**
     * Test: GET /api/products/{id} setelah dihapus - harus mengembalikan 404.
     * Memverifikasi bahwa produk benar-benar sudah dihapus.
     */
    @Test
    @Order(10)
    @DisplayName("Harus mengembalikan 404 setelah produk dihapus")
    void testGetDeletedProduct() {
        assertNotNull(createdProductId, "ID produk yang dibuat sebelumnya harus ada");

        HttpClientResponseException exception = assertThrows(
                HttpClientResponseException.class,
                () -> client.toBlocking()
                        .exchange(
                                HttpRequest.GET("/" + createdProductId),
                                ProductResponse.class
                        )
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    /**
     * Test: DELETE /api/products/99999 - harus mengembalikan 404.
     * Skenario: hapus produk yang tidak ada.
     */
    @Test
    @Order(11)
    @DisplayName("Harus mengembalikan 404 saat hapus produk yang tidak ada")
    void testDeleteProductNotFound() {
        HttpClientResponseException exception = assertThrows(
                HttpClientResponseException.class,
                () -> client.toBlocking()
                        .exchange(
                                HttpRequest.DELETE("/99999"),
                                Void.class
                        )
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }
}
