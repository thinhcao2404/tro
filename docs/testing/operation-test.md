# Kiểm thử Vận hành Hệ thống (Operations Testing)

## 1. Mục tiêu
Kiểm chứng khả năng giám sát sức khỏe qua **Spring Boot Actuator** (`/actuator/health`), theo dõi log đa dịch vụ, dừng/khởi động lại container, bảo toàn dữ liệu qua **Docker Volumes** và phân tích xử lý sự cố.

## 2. Bảng ca kiểm thử

| Mã TC | Kịch bản kiểm thử | Thao tác thực hiện | Kết quả kỳ vọng | Trạng thái |
| :--- | :--- | :--- | :--- | :--- |
| **OP-01** | Kiểm tra sức khỏe qua Actuator | Gọi `GET /actuator/health` tới `api-gateway:8888` và các business services (`8080`–`8086`) | Trả về `200 OK`, `"status": "UP"`, kèm chi tiết `db: UP`, `rabbit: UP`, `discoveryComposite: UP` | Đạt |
| **OP-02** | Theo dõi và đọc log dịch vụ | Chạy `docker compose logs -f --tail=100 billing-service property-service` | Quan sát rõ log khởi động, đăng ký Eureka, Hibernate SQL và log lỗi khi Provider gặp sự cố | Đạt |
| **OP-03** | Dừng và khởi động lại dịch vụ | `docker compose stop billing-service` → `docker compose ps -a billing-service` (`Exited`) → `docker compose start billing-service` | Các dịch vụ khác vẫn chạy bình thường; sau khi `start`, `billing-service` lên lại `Up (healthy)` và `/actuator/health` trả `UP` | Đạt |
| **OP-04** | Bảo toàn dữ liệu sau khi khởi động lại | Tạo phòng/hóa đơn mới → `docker compose down` → `docker compose up -d` → gọi `GET` kiểm tra lại | Dữ liệu mới tạo vẫn còn nguyên vẹn 100% nhờ 7 MySQL Named Volumes (`*_db_data`) | Đạt |

## 3. Phân tích tình huống sự cố
- **Sự cố:** Container `property-service` bị dừng đột ngột hoặc quá tải phản hồi chậm (> `3s`) khi `billing-service` lập hóa đơn.
- **Nguyên nhân:** Dịch vụ bị tắt (`docker compose stop`) hoặc nghẽn xử lý (mô phỏng qua `?slow=true` delay `10s`).
- **Ảnh hưởng:** Các nghiệp vụ phụ thuộc `property-service` (lập hóa đơn, check-in hợp đồng) tạm thời không thực hiện được; các dịch vụ khác vẫn hoạt động bình thường, không gây treo dây chuyền.
- **Phương án xử lý:** Consumer bắt `IllegalStateException` / `ResourceAccessException` trả ngay `503 Service Unavailable`; kiểm tra `/actuator/health` và `docker compose logs property-service` để tìm nguyên nhân; chạy `docker compose start property-service` để khôi phục.
