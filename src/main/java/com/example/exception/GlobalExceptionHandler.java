package com.example.exception;

import com.example.dto.ErrorResponse;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Error;
import io.micronaut.http.annotation.Produces;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;

/**
 * Handler global untuk menangani exception di seluruh aplikasi.
 * Menggunakan anotasi @Error(global = true) agar aktif di semua controller.
 * Mengembalikan response JSON yang terstandarisasi untuk setiap jenis error.
 */
@Slf4j
@Controller
public class GlobalExceptionHandler {

    /**
     * Menangani ProductNotFoundException dan mengembalikan HTTP 404.
     * Dipanggil ketika produk yang diminta tidak ada di database.
     *
     * @param request  HTTP request yang menyebabkan error
     * @param exception exception produk tidak ditemukan
     * @return HTTP response 404 dengan body ErrorResponse
     */
    @Error(global = true, exception = ProductNotFoundException.class)
    @Produces(MediaType.APPLICATION_JSON)
    public HttpResponse<ErrorResponse> handleProductNotFound(
            HttpRequest<?> request,
            ProductNotFoundException exception) {

        log.warn("Produk tidak ditemukan - URI: {}, Pesan: {}",
                request.getUri(), exception.getMessage());

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.NOT_FOUND.getCode())
                .message(exception.getMessage())
                .timestamp(LocalDateTime.now().toString())
                .build();

        return HttpResponse.<ErrorResponse>status(HttpStatus.NOT_FOUND)
                .body(errorResponse);
    }

    /**
     * Menangani ConstraintViolationException dan mengembalikan HTTP 400.
     * Dipanggil ketika validasi request body gagal (@Valid pada controller).
     *
     * @param request  HTTP request yang menyebabkan error
     * @param exception exception validasi constraint
     * @return HTTP response 400 dengan body ErrorResponse
     */
    @Error(global = true, exception = ConstraintViolationException.class)
    @Produces(MediaType.APPLICATION_JSON)
    public HttpResponse<ErrorResponse> handleValidation(
            HttpRequest<?> request,
            ConstraintViolationException exception) {

        // Kumpulkan semua pesan validasi yang gagal
        StringBuilder messageBuilder = new StringBuilder("Validasi gagal: ");
        exception.getConstraintViolations().forEach(violation ->
                messageBuilder.append(violation.getPropertyPath())
                        .append(" - ")
                        .append(violation.getMessage())
                        .append("; ")
        );

        log.warn("Validasi gagal - URI: {}, Pesan: {}",
                request.getUri(), messageBuilder);

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST.getCode())
                .message(messageBuilder.toString().trim())
                .timestamp(LocalDateTime.now().toString())
                .build();

        return HttpResponse.<ErrorResponse>status(HttpStatus.BAD_REQUEST)
                .body(errorResponse);
    }

    /**
     * Menangani semua exception lainnya dan mengembalikan HTTP 500.
     * Handler ini merupakan fallback untuk semua error yang tidak ter-handle.
     *
     * @param request  HTTP request yang menyebabkan error
     * @param exception exception umum
     * @return HTTP response 500 dengan body ErrorResponse
     */
    @Error(global = true)
    @Produces(MediaType.APPLICATION_JSON)
    public HttpResponse<ErrorResponse> handleGenericException(
            HttpRequest<?> request,
            Exception exception) {

        log.error("Terjadi kesalahan tidak terduga - URI: {}, Pesan: {}",
                request.getUri(), exception.getMessage(), exception);

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR.getCode())
                .message("Terjadi kesalahan internal pada server")
                .timestamp(LocalDateTime.now().toString())
                .build();

        return HttpResponse.<ErrorResponse>serverError()
                .body(errorResponse);
    }
}
