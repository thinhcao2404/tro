# Kiểm thử Tích hợp Dịch vụ (Integration Testing)

## 1. Mục tiêu
Kiểm chứng các quy trình nghiệp vụ liên dịch vụ (**Consumer → Provider**) hoạt động đúng qua REST API (không truy cập chéo CSDL), kiểm tra dữ liệu đầu vào/đầu ra và xử lý tối thiểu 2 tình huống lỗi tích hợp (`404 Not Found`, `503 Service Unavailable` / Timeout).

## 2. Bảng ca kiểm thử

| Mã TC | Kịch bản kiểm thử | Đầu vào / Điều kiện | Kết quả kỳ vọng | Trạng thái |
| :--- | :--- | :--- | :--- | :--- |
| **IT-01** | Check-in thành công (`contract-service` → `property-service`) | `POST /api/v1/contracts/checkin` với `roomId=2` (`AVAILABLE`), `tenantId=1` | Trả `200 OK`, tạo hợp đồng `ACTIVE`; phòng `2` chuyển sang `OCCUPIED` | Đạt |
| **IT-02** | Lập hóa đơn thành công (`billing-service` → `contract-service` + `property-service`) | `POST /api/v1/invoices` với `contractId=1` (`ACTIVE`), `month=11`, `year=2026` | Trả `201 Created`, tự động điền `roomNumber` và `roomCost` từ Provider | Đạt |
| **IT-03** | Lỗi tích hợp 1 — Provider trả `404 Not Found` | `POST /api/v1/invoices` với `contractId=9999` (không tồn tại) | `contract-service` trả `404` → `billing-service` trả **`404 Not Found`** | Đạt |
| **IT-04** | Lỗi tích hợp 2 — Provider không khả dụng | Dừng container `property-service` (`docker compose stop property-service`), gọi `POST /api/v1/invoices` | `billing-service` bắt `IllegalStateException` / `ResourceAccessException`, trả **`503 Service Unavailable`** | Đạt |
| **IT-05** | Lỗi tích hợp 3 — Provider phản hồi chậm vượt Timeout 3s | Gọi `GET /api/v1/rooms/1?slow=true` (delay 10s) từ Consumer | `RestClient` ngắt sau `3s`, trả **`503 Service Unavailable`** | Đạt |
