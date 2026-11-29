# API Contract — Hệ thống Quản lý Nhà trọ (QLTro)

Tài liệu này đặc tả các API phục vụ quy trình tích hợp **Consumer – Provider** trong hệ thống QLTro. Toàn bộ lời gọi từ bên ngoài đi qua **API Gateway (`http://localhost:8888`)**, còn giao tiếp nội bộ giữa các dịch vụ sử dụng `@LoadBalanced RestClient` thông qua **Service ID** đăng ký trên Eureka (`http://property-service`, `http://contract-service`, `http://billing-service`, `http://identity-service`).

---

## 1. Quy trình 1 — Khởi tạo hợp đồng thuê (Check-in)

### 1.1. Consumer API: `POST /api/v1/contracts/checkin` (`contract-service`)
- **Quyền truy cập:** `ROLE_LANDLORD` (`Authorization: Bearer <JWT>`)
- **Request Body (`ContractCreateRequest`):**
  - `roomId` (`Long`, `@NotNull`)
  - `tenantId` (`Long`, `@NotNull`)
  - `deposit` (`BigDecimal`, `@NotNull`, `@DecimalMin("0.0")`)
  - `startDate` (`LocalDate`, `@NotNull`)
  - `endDate` (`LocalDate`, tùy chọn)
```json
{
  "roomId": 2,
  "tenantId": 1,
  "deposit": 3500000.00,
  "startDate": "2026-11-01",
  "endDate": "2027-10-31"
}
```
- **Response `200 OK` (`ContractResponse`):** Trả về thông tin hợp đồng vừa tạo với `status: "ACTIVE"`.

### 1.2. Provider APIs được gọi (`property-service`)
- **`GET /api/v1/rooms/internal/check-status/{id}`**
  - **Mục đích:** Kiểm tra phòng có tồn tại và đang ở trạng thái `AVAILABLE` hay không.
  - **Response:** `200 OK` (`true` / `false`) hoặc `404 Not Found` nếu phòng không tồn tại.
- **`PATCH /api/v1/rooms/internal/{id}/status`**
  - **Mục đích:** Cập nhật trạng thái phòng sang `OCCUPIED` (Check-in) hoặc `AVAILABLE` (Check-out).
  - **Request Body:** `{"status": "OCCUPIED"}`
  - **Response:** `200 OK` (`Room` JSON) hoặc `404 Not Found`.

---

## 2. Quy trình 2 — Lập hóa đơn hàng tháng

### 2.1. Consumer API: `POST /api/v1/invoices` (`billing-service`)
- **Quyền truy cập:** `ROLE_LANDLORD` (`Authorization: Bearer <JWT>`)
- **Request Body (`InvoiceCreateRequest`):**
  - `contractId` (`Long`, `@NotNull`)
  - `month` (`Integer`, `@NotNull`, `@Min(1)`, `@Max(12)`)
  - `year` (`Integer`, `@NotNull`, `@Min(2020)`)
  - `oldElec` (`BigDecimal`, `@NotNull`, `@DecimalMin("0.0")`)
  - `newElec` (`BigDecimal`, `@NotNull`, `@DecimalMin("0.0")`)
  - `waterUsageOrCost` (`BigDecimal`, `@NotNull`, `@DecimalMin("0.0")`)
  - `otherCost` (`BigDecimal`, mặc định `0`)
```json
{
  "contractId": 1,
  "month": 11,
  "year": 2026,
  "oldElec": 100,
  "newElec": 150,
  "waterUsageOrCost": 4,
  "otherCost": 50000
}
```
- **Response `201 Created` (`InvoiceDetailResponse`):** Trả về hóa đơn gồm `roomNumber`, `roomCost`, `elecCost`, `waterCost`, `otherCost`, `totalAmount` và `status: "UNPAID"`.

### 2.2. Provider APIs được gọi
- **`GET /api/v1/contracts/{contractId}` (`contract-service`):**
  - **Mục đích:** Xác minh hợp đồng tồn tại, đang `ACTIVE` và lấy `roomId`.
  - **Response:** `200 OK` (`ContractSummary`) hoặc `404 Not Found`.
- **`GET /api/v1/rooms/{id}` (`property-service`):**
  - **Mục đích:** Lấy `roomNumber` và `price` niêm yết của phòng (hỗ trợ `?slow=true` để mô phỏng timeout).
  - **Response:** `200 OK` (`RoomSummary`) hoặc `404 Not Found`.

---

## 3. Cấu trúc phản hồi lỗi chuẩn (`ErrorResponse`)

Tất cả các dịch vụ dùng `@RestControllerAdvice` (`GlobalExceptionHandler`) trả về JSON thống nhất:

```json
{
  "timestamp": "2026-11-28T21:30:00",
  "status": 503,
  "error": "Service Unavailable",
  "message": "property-service hiện không khả dụng.",
  "path": "/api/v1/invoices"
}
```

| HTTP Status | Ý nghĩa | Tình huống kích hoạt |
| :--- | :--- | :--- |
| `400 Bad Request` | Dữ liệu đầu vào / nghiệp vụ không hợp lệ | Thiếu field `@Valid`, `newElec < oldElec`, phòng đã có người thuê, trùng hóa đơn tháng/năm |
| `404 Not Found` | Provider không tìm thấy tài nguyên | `contractId` hoặc `roomId` không tồn tại |
| `502 Bad Gateway` | Lỗi phản hồi bất thường từ Provider | Provider trả lỗi 5xx hoặc 4xx không xác định |
| `503 Service Unavailable` | Provider không khả dụng hoặc Timeout | Container Provider dừng, không có instance trên Eureka (`IllegalStateException`), hoặc phản hồi quá `3s` (`ResourceAccessException`) |
