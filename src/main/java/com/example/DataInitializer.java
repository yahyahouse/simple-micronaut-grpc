package com.example;

import com.example.model.Product;
import com.example.repository.ProductRepository;
import io.micronaut.context.event.ApplicationEventListener;
import io.micronaut.runtime.server.event.ServerStartupEvent;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Inisialisasi data dummy saat aplikasi pertama kali dijalankan.
 * Mengimplementasikan ApplicationEventListener untuk ServerStartupEvent
 * agar data dimasukkan setelah server siap, termasuk koneksi database.
 *
 * Data dummy ini berguna untuk demonstrasi dan testing awal.
 */
@Singleton
@Slf4j
public class DataInitializer implements ApplicationEventListener<ServerStartupEvent> {

    private final ProductRepository productRepository;

    /**
     * Constructor injection untuk ProductRepository.
     *
     * @param productRepository repository untuk operasi database produk
     */
    public DataInitializer(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Dipanggil secara otomatis saat server berhasil dijalankan.
     * Memeriksa apakah database sudah kosong sebelum memasukkan data dummy.
     *
     * @param event event startup server
     */
    @Override
    public void onApplicationEvent(ServerStartupEvent event) {
        log.info("Memeriksa data awal di database...");

        // Hanya masukkan data jika database masih kosong
        if (productRepository.count() == 0) {
            log.info("Database kosong, memasukkan data dummy...");
            insertDummyData();
            log.info("Data dummy berhasil dimasukkan ke database");
        } else {
            log.info("Database sudah memiliki data, melewati inisialisasi");
        }
    }

    /**
     * Memasukkan produk dummy ke database.
     * Berisi beberapa produk elektronik sebagai contoh data.
     */
    private void insertDummyData() {
        List<Product> dummyProducts = List.of(
                Product.builder()
                        .name("Laptop Gaming ASUS ROG")
                        .description("Laptop gaming high-performance dengan prosesor Intel Core i9, RAM 32GB, GPU RTX 4080")
                        .price(25000000.0)
                        .stock(15)
                        .createdAt(LocalDateTime.now().minusDays(30))
                        .build(),

                Product.builder()
                        .name("Smartphone Samsung Galaxy S24")
                        .description("Smartphone flagship dengan kamera 200MP, layar Dynamic AMOLED 6.7 inci, baterai 5000mAh")
                        .price(12500000.0)
                        .stock(50)
                        .createdAt(LocalDateTime.now().minusDays(20))
                        .build(),

                Product.builder()
                        .name("Headphone Sony WH-1000XM5")
                        .description("Headphone premium dengan teknologi Active Noise Canceling terbaik di kelasnya")
                        .price(4500000.0)
                        .stock(30)
                        .createdAt(LocalDateTime.now().minusDays(15))
                        .build(),

                Product.builder()
                        .name("Monitor LG UltraWide 34\"")
                        .description("Monitor ultrawide 34 inci resolusi WQHD 3440x1440, refresh rate 144Hz, panel IPS")
                        .price(8750000.0)
                        .stock(10)
                        .createdAt(LocalDateTime.now().minusDays(10))
                        .build(),

                Product.builder()
                        .name("Mechanical Keyboard Keychron K8")
                        .description("Keyboard mekanikal wireless tenkeyless dengan switch Gateron Brown, kompatibel Mac dan Windows")
                        .price(1350000.0)
                        .stock(75)
                        .createdAt(LocalDateTime.now().minusDays(5))
                        .build()
        );

        // Simpan semua produk ke database sekaligus
        productRepository.saveAll(dummyProducts);

        // Tampilkan ringkasan produk yang berhasil disimpan
        dummyProducts.forEach(product ->
                log.debug("Produk dummy ditambahkan: {} (Harga: Rp {})",
                        product.getName(), product.getPrice())
        );
    }
}
