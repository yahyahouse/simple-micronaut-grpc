package com.example.grpc;

import com.example.proto.*;
import io.grpc.ManagedChannel;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.micronaut.grpc.annotation.GrpcChannel;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test untuk gRPC ProductGrpcService.
 * Menggunakan @MicronautTest yang otomatis menjalankan embedded gRPC server.
 * Test ini mencakup:
 *   - Happy path: operasi CRUD lengkap via gRPC
 *   - Not found: request ke ID yang tidak ada
 *   - Validation error: request dengan data tidak valid
 *
 * @GrpcChannel("localhost") meng-inject channel ke gRPC server yang berjalan
 * pada port yang dikonfigurasi di application.yml (default: 9090).
 */
@MicronautTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductGrpcServiceTest {

    /**
     * Channel gRPC yang terhubung ke embedded gRPC server.
     * Micronaut otomatis mengatur koneksi ke localhost.
     */
    @Inject
    @GrpcChannel("localhost")
    ManagedChannel channel;

    /**
     * Blocking stub untuk memanggil gRPC service secara synchronous.
     * Lebih mudah digunakan dalam test dibandingkan async stub.
     */
    private ProductServiceGrpc.ProductServiceBlockingStub stub;

    // ID produk yang dibuat pada test create, digunakan oleh test berikutnya
    private static Long createdProductId;

    /**
     * Setup sebelum setiap test: buat blocking stub dari channel.
     */
    @BeforeEach
    void setup() {
        stub = ProductServiceGrpc.newBlockingStub(channel);
    }

    // ==================== LIST PRODUCTS ====================

    /**
     * Test: ListProducts - harus mengembalikan daftar produk.
     * Data dummy sudah ada dari DataInitializer.
     */
    @Test
    @Order(1)
    @DisplayName("gRPC: Harus berhasil mengambil semua produk")
    void testListProducts() {
        // Kirim request ListProducts dengan pesan Empty
        ProductListResponse response = stub.listProducts(Empty.newBuilder().build());

        // Verifikasi response tidak null
        assertNotNull(response);

        // Harus ada produk dari DataInitializer (minimal 5 produk dummy)
        assertFalse(response.getProductsList().isEmpty(),
                "Daftar produk gRPC seharusnya tidak kosong");
        assertTrue(response.getProductsCount() >= 5,
                "Harus ada minimal 5 produk dari data dummy");

        // Verifikasi struktur data produk pertama
        ProductResponse firstProduct = response.getProducts(0);
        assertNotNull(firstProduct);
        assertTrue(firstProduct.getId() > 0, "ID produk harus positif");
        assertFalse(firstProduct.getName().isEmpty(), "Nama produk tidak boleh kosong");
    }

    // ==================== GET PRODUCT ====================

    /**
     * Test: GetProduct - harus mengembalikan produk berdasarkan ID.
     */
    @Test
    @Order(2)
    @DisplayName("gRPC: Harus berhasil mengambil produk berdasarkan ID")
    void testGetProduct() {
        // Ambil ID dari produk pertama yang ada
        ProductListResponse listResponse = stub.listProducts(Empty.newBuilder().build());
        long existingId = listResponse.getProducts(0).getId();

        // Request GetProduct dengan ID yang valid
        ProductRequest request = ProductRequest.newBuilder()
                .setId(existingId)
                .build();

        ProductResponse response = stub.getProduct(request);

        // Verifikasi data response
        assertNotNull(response);
        assertEquals(existingId, response.getId());
        assertFalse(response.getName().isEmpty(), "Nama produk tidak boleh kosong");
        assertTrue(response.getPrice() > 0, "Harga produk harus positif");
        assertFalse(response.getCreatedAt().isEmpty(), "CreatedAt tidak boleh kosong");
    }

    /**
     * Test: GetProduct dengan ID yang tidak ada - harus mengembalikan NOT_FOUND.
     */
    @Test
    @Order(3)
    @DisplayName("gRPC: Harus mengembalikan NOT_FOUND saat produk tidak ditemukan")
    void testGetProductNotFound() {
        ProductRequest request = ProductRequest.newBuilder()
                .setId(99999L)
                .build();

        // Harus melempar StatusRuntimeException dengan status NOT_FOUND
        StatusRuntimeException exception = assertThrows(
                StatusRuntimeException.class,
                () -> stub.getProduct(request)
        );

        // Verifikasi gRPC status code
        assertEquals(Status.Code.NOT_FOUND, exception.getStatus().getCode());
        assertNotNull(exception.getStatus().getDescription(),
                "Pesan error tidak boleh null");
    }

    // ==================== CREATE PRODUCT ====================

    /**
     * Test: CreateProduct - harus berhasil membuat produk baru.
     */
    @Test
    @Order(4)
    @DisplayName("gRPC: Harus berhasil membuat produk baru")
    void testCreateProduct() {
        CreateProductRequest request = CreateProductRequest.newBuilder()
                .setName("Produk gRPC Test")
                .setDescription("Produk yang dibuat melalui gRPC untuk testing")
                .setPrice(75000.0)
                .setStock(50)
                .build();

        ProductResponse response = stub.createProduct(request);

        // Verifikasi data yang dikembalikan
        assertNotNull(response);
        assertTrue(response.getId() > 0, "ID produk harus di-generate dan positif");
        assertEquals("Produk gRPC Test", response.getName());
        assertEquals("Produk yang dibuat melalui gRPC untuk testing", response.getDescription());
        assertEquals(75000.0, response.getPrice(), 0.001);
        assertEquals(50, response.getStock());
        assertFalse(response.getCreatedAt().isEmpty(), "CreatedAt harus diisi otomatis");

        // Simpan ID untuk digunakan test berikutnya
        createdProductId = response.getId();
    }

    /**
     * Test: CreateProduct dengan nama kosong - harus mengembalikan INVALID_ARGUMENT.
     */
    @Test
    @Order(5)
    @DisplayName("gRPC: Harus mengembalikan INVALID_ARGUMENT saat nama kosong")
    void testCreateProductInvalidName() {
        CreateProductRequest request = CreateProductRequest.newBuilder()
                .setName("")  // Nama kosong, tidak valid
                .setPrice(10000.0)
                .setStock(5)
                .build();

        StatusRuntimeException exception = assertThrows(
                StatusRuntimeException.class,
                () -> stub.createProduct(request)
        );

        // Verifikasi gRPC status code INVALID_ARGUMENT
        assertEquals(Status.Code.INVALID_ARGUMENT, exception.getStatus().getCode());
    }

    // ==================== DELETE PRODUCT ====================

    /**
     * Test: DeleteProduct - harus berhasil menghapus produk.
     * Menggunakan ID yang dibuat pada test createProduct.
     */
    @Test
    @Order(6)
    @DisplayName("gRPC: Harus berhasil menghapus produk")
    void testDeleteProduct() {
        assertNotNull(createdProductId, "ID produk dari test create harus tersedia");

        ProductRequest request = ProductRequest.newBuilder()
                .setId(createdProductId)
                .build();

        DeleteResponse response = stub.deleteProduct(request);

        // Verifikasi response sukses
        assertNotNull(response);
        assertTrue(response.getSuccess(), "Operasi hapus harus berhasil");
        assertFalse(response.getMessage().isEmpty(), "Pesan konfirmasi tidak boleh kosong");
    }

    /**
     * Test: GetProduct setelah dihapus - harus mengembalikan NOT_FOUND.
     * Memverifikasi bahwa produk benar-benar sudah dihapus dari database.
     */
    @Test
    @Order(7)
    @DisplayName("gRPC: Harus mengembalikan NOT_FOUND setelah produk dihapus")
    void testGetProductAfterDelete() {
        assertNotNull(createdProductId, "ID produk dari test create harus tersedia");

        ProductRequest request = ProductRequest.newBuilder()
                .setId(createdProductId)
                .build();

        StatusRuntimeException exception = assertThrows(
                StatusRuntimeException.class,
                () -> stub.getProduct(request)
        );

        assertEquals(Status.Code.NOT_FOUND, exception.getStatus().getCode());
    }

    /**
     * Test: DeleteProduct dengan ID yang tidak ada - harus mengembalikan NOT_FOUND.
     */
    @Test
    @Order(8)
    @DisplayName("gRPC: Harus mengembalikan NOT_FOUND saat hapus produk yang tidak ada")
    void testDeleteProductNotFound() {
        ProductRequest request = ProductRequest.newBuilder()
                .setId(99999L)
                .build();

        StatusRuntimeException exception = assertThrows(
                StatusRuntimeException.class,
                () -> stub.deleteProduct(request)
        );

        assertEquals(Status.Code.NOT_FOUND, exception.getStatus().getCode());
    }

    /**
     * Test: Verifikasi jumlah produk di list setelah create dan delete.
     * Test integrasi yang memverifikasi konsistensi data.
     */
    @Test
    @Order(9)
    @DisplayName("gRPC: Jumlah produk harus konsisten setelah operasi CRUD")
    void testProductCountConsistency() {
        // Ambil jumlah produk awal
        ProductListResponse initialList = stub.listProducts(Empty.newBuilder().build());
        int initialCount = initialList.getProductsCount();

        // Buat produk baru
        CreateProductRequest createRequest = CreateProductRequest.newBuilder()
                .setName("Produk Konsistensi Test")
                .setPrice(50000.0)
                .setStock(10)
                .build();

        ProductResponse created = stub.createProduct(createRequest);

        // Verifikasi jumlah bertambah 1
        ProductListResponse afterCreate = stub.listProducts(Empty.newBuilder().build());
        assertEquals(initialCount + 1, afterCreate.getProductsCount(),
                "Jumlah produk harus bertambah 1 setelah create");

        // Hapus produk yang baru dibuat
        stub.deleteProduct(ProductRequest.newBuilder().setId(created.getId()).build());

        // Verifikasi jumlah kembali ke awal
        ProductListResponse afterDelete = stub.listProducts(Empty.newBuilder().build());
        assertEquals(initialCount, afterDelete.getProductsCount(),
                "Jumlah produk harus kembali ke semula setelah delete");
    }
}
