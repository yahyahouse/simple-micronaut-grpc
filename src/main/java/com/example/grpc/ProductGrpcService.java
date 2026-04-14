package com.example.grpc;

import com.example.exception.ProductNotFoundException;
import com.example.model.Product;
import com.example.proto.*;
import com.example.service.ProductService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * Implementasi gRPC service untuk manajemen produk.
 * Memperluas ProductServiceGrpc.ProductServiceImplBase yang di-generate dari product.proto.
 *
 * Mengekspos operasi berikut melalui gRPC (default port 9090):
 *   - GetProduct    : mengambil produk berdasarkan ID
 *   - ListProducts  : mengambil semua produk
 *   - CreateProduct : membuat produk baru
 *   - DeleteProduct : menghapus produk berdasarkan ID
 *
 * Micronaut akan otomatis mendaftarkan bean @Singleton ini sebagai gRPC service.
 */
@Singleton
@Slf4j
public class ProductGrpcService extends ProductServiceGrpc.ProductServiceImplBase {

    private final ProductService productService;

    /**
     * Constructor injection untuk ProductService.
     *
     * @param productService service yang berisi logika bisnis produk
     */
    public ProductGrpcService(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Mengambil satu produk berdasarkan ID melalui gRPC.
     *
     * @param request          request berisi ID produk
     * @param responseObserver observer untuk mengirim response atau error
     */
    @Override
    public void getProduct(ProductRequest request, StreamObserver<ProductResponse> responseObserver) {
        log.debug("gRPC: GetProduct dipanggil dengan ID: {}", request.getId());

        try {
            // Ambil entity produk langsung untuk konversi ke proto response
            Product product = productService.findEntityById(request.getId());
            ProductResponse response = toProtoResponse(product);

            // Kirim response ke client
            responseObserver.onNext(response);
            responseObserver.onCompleted();

            log.debug("gRPC: GetProduct berhasil - ID: {}", request.getId());

        } catch (ProductNotFoundException e) {
            log.warn("gRPC: Produk tidak ditemukan - ID: {}", request.getId());
            // Kembalikan status NOT_FOUND ke gRPC client
            responseObserver.onError(
                    Status.NOT_FOUND
                            .withDescription(e.getMessage())
                            .asRuntimeException()
            );
        } catch (Exception e) {
            log.error("gRPC: Error pada GetProduct - ID: {}", request.getId(), e);
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Terjadi kesalahan internal")
                            .asRuntimeException()
            );
        }
    }

    /**
     * Mengambil semua produk melalui gRPC.
     *
     * @param request          pesan kosong (tidak ada parameter)
     * @param responseObserver observer untuk mengirim response atau error
     */
    @Override
    public void listProducts(Empty request, StreamObserver<ProductListResponse> responseObserver) {
        log.debug("gRPC: ListProducts dipanggil");

        try {
            // Ambil semua entity produk dari repository
            List<Product> products = productService.findAll()
                    .stream()
                    .map(dto -> {
                        // Konversi dari DTO kembali ke entity (menggunakan service internal)
                        return productService.findEntityById(dto.getId());
                    })
                    .toList();

            // Buat daftar proto response
            ProductListResponse.Builder listBuilder = ProductListResponse.newBuilder();
            products.forEach(product -> listBuilder.addProducts(toProtoResponse(product)));

            responseObserver.onNext(listBuilder.build());
            responseObserver.onCompleted();

            log.debug("gRPC: ListProducts berhasil - {} produk ditemukan", products.size());

        } catch (Exception e) {
            log.error("gRPC: Error pada ListProducts", e);
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Terjadi kesalahan internal")
                            .asRuntimeException()
            );
        }
    }

    /**
     * Membuat produk baru melalui gRPC.
     *
     * @param request          request berisi data produk baru
     * @param responseObserver observer untuk mengirim response atau error
     */
    @Override
    public void createProduct(CreateProductRequest request, StreamObserver<ProductResponse> responseObserver) {
        log.debug("gRPC: CreateProduct dipanggil - Nama: {}", request.getName());

        try {
            // Validasi nama tidak boleh kosong
            if (request.getName() == null || request.getName().isBlank()) {
                responseObserver.onError(
                        Status.INVALID_ARGUMENT
                                .withDescription("Nama produk tidak boleh kosong")
                                .asRuntimeException()
                );
                return;
            }

            // Konversi proto request ke domain request DTO
            com.example.dto.ProductRequest domainRequest = com.example.dto.ProductRequest.builder()
                    .name(request.getName())
                    .description(request.getDescription())
                    .price(request.getPrice())
                    .stock(request.getStock())
                    .build();

            // Buat produk menggunakan service
            com.example.dto.ProductResponse createdProduct = productService.create(domainRequest);

            // Ambil entity untuk konversi ke proto response
            Product savedProduct = productService.findEntityById(createdProduct.getId());
            ProductResponse response = toProtoResponse(savedProduct);

            responseObserver.onNext(response);
            responseObserver.onCompleted();

            log.info("gRPC: Produk baru berhasil dibuat - ID: {}", createdProduct.getId());

        } catch (Exception e) {
            log.error("gRPC: Error pada CreateProduct", e);
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Gagal membuat produk baru")
                            .asRuntimeException()
            );
        }
    }

    /**
     * Menghapus produk berdasarkan ID melalui gRPC.
     *
     * @param request          request berisi ID produk yang akan dihapus
     * @param responseObserver observer untuk mengirim response atau error
     */
    @Override
    public void deleteProduct(ProductRequest request, StreamObserver<DeleteResponse> responseObserver) {
        log.debug("gRPC: DeleteProduct dipanggil dengan ID: {}", request.getId());

        try {
            productService.delete(request.getId());

            // Kirim response sukses
            DeleteResponse response = DeleteResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("Produk dengan ID " + request.getId() + " berhasil dihapus")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

            log.info("gRPC: Produk dengan ID {} berhasil dihapus", request.getId());

        } catch (ProductNotFoundException e) {
            log.warn("gRPC: Produk tidak ditemukan untuk dihapus - ID: {}", request.getId());
            responseObserver.onError(
                    Status.NOT_FOUND
                            .withDescription(e.getMessage())
                            .asRuntimeException()
            );
        } catch (Exception e) {
            log.error("gRPC: Error pada DeleteProduct - ID: {}", request.getId(), e);
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Gagal menghapus produk")
                            .asRuntimeException()
            );
        }
    }

    /**
     * Mengkonversi entity Product menjadi proto ProductResponse.
     * Method helper private yang digunakan oleh semua method gRPC.
     *
     * @param product entity produk yang akan dikonversi
     * @return ProductResponse proto message
     */
    private ProductResponse toProtoResponse(Product product) {
        return ProductResponse.newBuilder()
                .setId(product.getId())
                .setName(product.getName() != null ? product.getName() : "")
                .setDescription(product.getDescription() != null ? product.getDescription() : "")
                .setPrice(product.getPrice() != null ? product.getPrice() : 0.0)
                .setStock(product.getStock() != null ? product.getStock() : 0)
                .setCreatedAt(product.getCreatedAt() != null
                        ? product.getCreatedAt().toString()
                        : "")
                .build();
    }
}
