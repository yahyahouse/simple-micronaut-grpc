package com.example;

import io.micronaut.runtime.Micronaut;
import lombok.extern.slf4j.Slf4j;

/**
 * Kelas utama aplikasi Micronaut.
 * Titik masuk untuk menjalankan aplikasi dengan HTTP Server dan gRPC Server.
 */
@Slf4j
public class Application {

    /**
     * Method main untuk menjalankan aplikasi.
     * Micronaut akan otomatis memulai HTTP server (port 8080) dan gRPC server (port 9090).
     *
     * @param args argumen command line
     */
    public static void main(String[] args) {
        log.info("Memulai aplikasi Simple Micronaut gRPC...");
        Micronaut.run(Application.class, args);
        log.info("Aplikasi berhasil dijalankan");
    }
}
