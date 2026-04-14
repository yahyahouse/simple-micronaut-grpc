# simple-micronaut-grpc

Aplikasi backend sederhana untuk manajemen data produk yang mengekspos dua jenis interface:
- **REST API** — untuk konsumsi eksternal (browser/mobile) pada port `8080`
- **gRPC** — untuk komunikasi internal antar service pada port `9090`

Dikompilasi sebagai **GraalVM Native Image** untuk performa maksimal.

## Tech Stack

| Teknologi | Versi |
|---|---|
| Java | 21 |
| Micronaut | 4.3.5 |
| Micronaut gRPC | 4.3.0 |
| Micronaut Data JPA | 4.6.3 |
| Protocol Buffers | 3.25.3 |
| gRPC Java | 1.62.2 |
| H2 Database | In-memory |
| Lombok | 1.18.30 |
| Maven | 3.9+ |

---

## Struktur Project

```
simple-micronaut-grpc/
├── src/
│   ├── main/
│   │   ├── java/com/example/
│   │   │   ├── Application.java              # Entry point aplikasi
│   │   │   ├── DataInitializer.java          # Inisialisasi data dummy
│   │   │   ├── controller/
│   │   │   │   └── ProductController.java    # REST API endpoints
│   │   │   ├── grpc/
│   │   │   │   └── ProductGrpcService.java   # gRPC service implementation
│   │   │   ├── service/
│   │   │   │   └── ProductService.java       # Business logic
│   │   │   ├── repository/
│   │   │   │   └── ProductRepository.java    # Data access layer
│   │   │   ├── model/
│   │   │   │   └── Product.java              # JPA entity
│   │   │   ├── dto/
│   │   │   │   ├── ProductRequest.java       # Request DTO
│   │   │   │   ├── ProductResponse.java      # Response DTO
│   │   │   │   └── ErrorResponse.java        # Error response DTO
│   │   │   └── exception/
│   │   │       ├── ProductNotFoundException.java
│   │   │       └── GlobalExceptionHandler.java
│   │   ├── proto/
│   │   │   └── product.proto                 # Protocol Buffer definitions
│   │   └── resources/
│   │       └── application.yml               # Konfigurasi aplikasi
│   └── test/
│       └── java/com/example/
│           ├── rest/
│           │   └── ProductControllerTest.java
│           └── grpc/
│               └── ProductGrpcServiceTest.java
├── pom.xml
└── README.md
```

---

## Prerequisites

- **Java 21** (atau GraalVM 21 untuk native image)
- **Maven 3.9+**
- (Opsional) **GraalVM Native Image** untuk build native

---

## Build & Run

### Normal (JVM Mode)

```bash
# Build project
mvn clean install

# Jalankan aplikasi
java -jar target/simple-micronaut-grpc-1.0.0-SNAPSHOT.jar
```

### Development Mode (Hot Reload)

```bash
./mvnw mn:run
```

### GraalVM Native Image

```bash
# Pastikan GRAALVM_HOME sudah dikonfigurasi dan native-image tersedia
export JAVA_HOME=$GRAALVM_HOME

# Build native image (proses ini membutuhkan waktu beberapa menit)
./mvnw package -Dpackaging=native-image

# Jalankan native binary
./target/simple-micronaut-grpc
```

---

## Menjalankan Test

```bash
# Jalankan semua test
mvn test

# Jalankan test tertentu
mvn test -Dtest=ProductControllerTest
mvn test -Dtest=ProductGrpcServiceTest
```

---

## REST API Reference

### Base URL: `http://localhost:8080/api/products`

#### GET /api/products — Daftar semua produk

```bash
curl http://localhost:8080/api/products
```

**Response 200 OK:**
```json
[
  {
    "id": 1,
    "name": "Laptop Gaming ASUS ROG",
    "description": "Laptop gaming high-performance...",
    "price": 25000000.0,
    "stock": 15,
    "createdAt": "2026-04-14T10:00:00"
  }
]
```

---

#### GET /api/products/{id} — Detail produk

```bash
curl http://localhost:8080/api/products/1
```

**Response 200 OK:**
```json
{
  "id": 1,
  "name": "Laptop Gaming ASUS ROG",
  "description": "Laptop gaming high-performance...",
  "price": 25000000.0,
  "stock": 15,
  "createdAt": "2026-04-14T10:00:00"
}
```

**Response 404 Not Found:**
```json
{
  "status": 404,
  "message": "Produk dengan ID 99 tidak ditemukan",
  "timestamp": "2026-04-14T10:00:00"
}
```

---

#### POST /api/products — Tambah produk baru

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Produk A",
    "description": "Deskripsi produk A",
    "price": 10000.0,
    "stock": 100
  }'
```

**Response 201 Created:**
```json
{
  "id": 6,
  "name": "Produk A",
  "description": "Deskripsi produk A",
  "price": 10000.0,
  "stock": 100,
  "createdAt": "2026-04-14T10:00:00"
}
```

**Response 400 Bad Request (validasi gagal):**
```json
{
  "status": 400,
  "message": "Validasi gagal: name - Nama produk tidak boleh kosong",
  "timestamp": "2026-04-14T10:00:00"
}
```

---

#### PUT /api/products/{id} — Update produk

```bash
curl -X PUT http://localhost:8080/api/products/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Produk A Updated",
    "description": "Deskripsi baru",
    "price": 15000.0,
    "stock": 50
  }'
```

**Response 200 OK:** (data produk yang sudah diperbarui)

---

#### DELETE /api/products/{id} — Hapus produk

```bash
curl -X DELETE http://localhost:8080/api/products/1
```

**Response 204 No Content** (body kosong)

---

## gRPC Reference

### Server: `localhost:9090`

Gunakan [grpcurl](https://github.com/fullstorydev/grpcurl) untuk testing dari command line.

#### ListProducts — Daftar semua produk

```bash
grpcurl -plaintext localhost:9090 product.ProductService/ListProducts
```

#### GetProduct — Detail produk berdasarkan ID

```bash
grpcurl -plaintext \
  -d '{"id": 1}' \
  localhost:9090 product.ProductService/GetProduct
```

#### CreateProduct — Tambah produk baru

```bash
grpcurl -plaintext \
  -d '{
    "name": "Produk gRPC",
    "description": "Dibuat via gRPC",
    "price": 50000,
    "stock": 10
  }' \
  localhost:9090 product.ProductService/CreateProduct
```

#### DeleteProduct — Hapus produk

```bash
grpcurl -plaintext \
  -d '{"id": 1}' \
  localhost:9090 product.ProductService/DeleteProduct
```

---

## Model Data Produk

| Field | Tipe | Keterangan |
|---|---|---|
| `id` | Long | ID unik, di-generate otomatis |
| `name` | String | Nama produk, wajib diisi |
| `description` | String | Deskripsi produk (opsional) |
| `price` | Double | Harga, harus > 0 |
| `stock` | Integer | Jumlah stok, >= 0 |
| `createdAt` | LocalDateTime | Waktu dibuat, otomatis |

---

## Error Handling

Semua error dikembalikan dalam format JSON yang konsisten:

```json
{
  "status": 404,
  "message": "Produk dengan ID 1 tidak ditemukan",
  "timestamp": "2026-04-14T10:00:00.000"
}
```

| HTTP Status | Kondisi |
|---|---|
| `400 Bad Request` | Validasi request gagal |
| `404 Not Found` | Produk tidak ditemukan |
| `500 Internal Server Error` | Kesalahan internal server |

---

## GraalVM Native Image Notes

Micronaut dirancang **native-ready by default**. Tidak diperlukan konfigurasi `reflect-config.json` manual karena:

- Micronaut melakukan dependency injection saat **compile time**, bukan runtime reflection
- Anotasi `@Introspected` pada DTO memastikan introspeksi tersedia saat native build
- `micronaut-grpc-annotation` processor menghasilkan konfigurasi GraalVM yang diperlukan

---

## Konfigurasi Ports

| Service | Port | Protokol |
|---|---|---|
| HTTP REST API | `8080` | HTTP/1.1 |
| gRPC Server | `9090` | HTTP/2 (gRPC) |
| H2 Console | Tidak aktif | — |

Untuk mengubah port, edit `src/main/resources/application.yml`.
