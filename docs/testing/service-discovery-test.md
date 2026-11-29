# Kiểm thử Service Registry & Service Discovery

## 1. Mục tiêu
Kiểm chứng **Eureka Server (`eureka-server:8761`)**, khả năng tự động đăng ký của **8 dịch vụ** (`api-gateway` + 7 business services), cơ chế gọi dịch vụ qua **Service ID** (không hardcode IP/port) và khả năng phục hồi khi dừng/khởi động lại Provider.

## 2. Bảng ca kiểm thử

| Mã TC | Kịch bản kiểm thử | Thao tác thực hiện | Kết quả kỳ vọng | Trạng thái |
| :--- | :--- | :--- | :--- | :--- |
| **SD-01** | Đăng ký tất cả dịch vụ vào Eureka | Khởi động hệ thống bằng `docker compose up -d`, mở `http://localhost:8761` | Đầy đủ 8 ứng dụng (`API-GATEWAY`, `IDENTITY-SERVICE`, `PROPERTY-SERVICE`, `TENANT-SERVICE`, `CONTRACT-SERVICE`, `BILLING-SERVICE`, `NOTIFICATION-SERVICE`, `PAYMENT-SERVICE`) ở trạng thái `UP (1)` | Đạt |
| **SD-02** | Consumer gọi Provider qua Service ID | Gửi `POST /api/v1/invoices` qua `api-gateway:8888` | `billing-service` phân giải `http://contract-service` và `http://property-service` từ Eureka, trả `201 Created` | Đạt |
| **SD-03** | Dừng một dịch vụ Provider | Chạy `docker compose stop property-service` | `PROPERTY-SERVICE` biến mất khỏi Eureka Dashboard; gọi `POST /api/v1/invoices` trả `503 Service Unavailable` an toàn | Đạt |
| **SD-04** | Khởi động lại Provider và phục hồi | Chạy `docker compose start property-service`, chờ ~30s | `PROPERTY-SERVICE` tự động đăng ký lại `UP (1)` trên Eureka; gọi lại API lập hóa đơn hoạt động bình thường | Đạt |
