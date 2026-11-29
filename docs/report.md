# BÁO CÁO BÀI KIỂM TRA SỐ 2 – PHÁT TRIỂN PHẦN MỀM HƯỚNG DỊCH VỤ

- **Đề tài:** Hệ thống Quản lý Nhà trọ (QLTro) theo kiến trúc Microservices
- **Giảng viên hướng dẫn:** ThS. Hoàng Quang Huy
- **Nhóm thực hiện:** Nhóm 5 – Lớp `20261IT6151005`
- **Thành viên:**
  1. Cao Đức Thịnh – 2023603894
  2. Phạm Việt Trung – 2023604571
  3. Nguyễn Văn Truyện – 2023604714
  4. Ngô Văn Võ – 2023605350

---

## PHẦN 1. GIỚI THIỆU HỆ THỐNG

### 1.1. Tên đề tài và bối cảnh bài toán
- **Tên đề tài:** Xây dựng và triển khai hệ thống **Quản lý Nhà trọ (QLTro)** theo kiến trúc Microservices.
- **Bối cảnh:** Trong hoạt động quản lý nhà trọ, chủ trọ thường xuyên phải xử lý nhiều nghiệp vụ lặp lại và có tính liên kết chặt chẽ như theo dõi trạng thái phòng (trống / đang thuê), quản lý hồ sơ khách thuê, lập và thanh lý hợp đồng, ghi nhận chỉ số điện nước, lập hóa đơn hàng tháng, đối soát thanh toán và gửi thông báo. Nếu lưu trữ rời rạc bằng sổ sách hoặc tệp thủ công, dữ liệu dễ sai lệch khi số lượng phòng và người thuê tăng lên.
- **Hướng tiếp cận:** Hệ thống QLTro được xây dựng nhằm tập trung hóa và tự động hóa quy trình quản lý vòng đời thuê phòng cho hai nhóm người dùng chính:
  - **Chủ trọ (`ROLE_LANDLORD`):** Quản lý danh mục phòng, hồ sơ khách thuê, lập/thanh lý hợp đồng, cấu hình đơn giá dịch vụ, ghi chỉ số điện nước, lập hóa đơn và theo dõi thanh toán/doanh thu.
  - **Khách thuê (`ROLE_TENANT`):** Đăng nhập xem hợp đồng cá nhân, tra cứu hóa đơn của bản thân và thực hiện thanh toán trực tuyến.

### 1.2. Mục tiêu hệ thống
1. **Quản lý vòng đời thuê phòng khép kín:** Từ lúc phòng được khai báo, khách thuê được tiếp nhận, hợp đồng được kích hoạt/thanh lý (tự động đồng bộ trạng thái phòng), đến lúc lập hóa đơn, thanh toán và gửi thông báo email tự động.
2. **Tuân thủ kiến trúc Microservices & Database-per-Service:** Mỗi dịch vụ nghiệp vụ đảm nhận một miền nghiệp vụ riêng biệt và sở hữu cơ sở dữ liệu MySQL độc lập, không truy cập chéo CSDL của nhau.
3. **Tích hợp, khám phá dịch vụ và giao tiếp tin cậy:** Kết hợp giao tiếp đồng bộ qua `@LoadBalanced RestClient` (Service Discovery thông qua Eureka Server, chuyển tiếp JWT Token) và giao tiếp bất đồng bộ hướng sự kiện qua RabbitMQ.
4. **Đóng gói, triển khai và vận hành hoàn chỉnh:** Container hóa toàn bộ hệ thống bằng Docker & Docker Compose, bảo toàn dữ liệu bằng Docker Volumes, cấu hình biến môi trường tập trung và giám sát trạng thái sức khỏe dịch vụ qua Spring Boot Actuator.

### 1.3. Các chức năng chính của hệ thống
1. **Định danh & Bảo mật (`identity-service`):** Đăng nhập, cấp/làm mới/thu hồi cặp JWT Access Token & Refresh Token, mã hóa mật khẩu BCrypt, phân quyền theo vai trò (`ROLE_LANDLORD`, `ROLE_TENANT`), tự động khởi tạo tài khoản khách thuê và tài khoản chủ trọ mặc định.
2. **Quản lý phòng trọ (`property-service`):** Quản lý danh sách phòng, số tầng, giá thuê, mô tả tiện nghi, lọc phòng trống (`AVAILABLE`) và cập nhật trạng thái phòng (`AVAILABLE` / `OCCUPIED`) đồng bộ theo hợp đồng.
3. **Quản lý khách thuê (`tenant-service`):** Tiếp nhận, cập nhật, xóa hồ sơ khách thuê; kiểm tra định dạng SĐT/CCCD; kiểm tra ràng buộc hợp đồng đang hiệu lực trước khi xóa; tự động gọi sang `identity-service` để cấp tài khoản đăng nhập cho khách thuê mới.
4. **Quản lý hợp đồng (`contract-service`):** Lập hợp đồng mới (Check-in) và thanh lý hợp đồng (Check-out), kiểm tra trạng thái phòng và cập nhật trạng thái phòng tại `property-service`, cung cấp API xem hợp đồng cá nhân cho khách thuê (trích xuất `tenantId` từ JWT để chống BOLA/IDOR) và phát sự kiện qua RabbitMQ.
5. **Quản lý hóa đơn & Chỉ số (`billing-service`):** Cấu hình đơn giá tiện ích (điện, nước, dịch vụ khác), ghi nhận chỉ số điện nước, tính toán tự động tổng tiền hóa đơn, sinh mã thanh toán/VietQR, cung cấp API xem hóa đơn cá nhân và thống kê doanh thu.
6. **Thanh toán trực tuyến (`payment-service`):** Tích hợp cổng thanh toán **VNPay Sandbox**, tạo URL thanh toán cho hóa đơn, xử lý callback/IPN từ VNPay, tự động cập nhật trạng thái hóa đơn sang đã thanh toán (`PAID`) và phát sự kiện thanh toán thành công qua RabbitMQ.
7. **Thông báo tự động (`notification-service`):** Lắng nghe các sự kiện từ RabbitMQ (ví dụ: tạo tài khoản, hóa đơn mới, thanh toán thành công) để gửi email thông báo qua SMTP và lưu lịch sử thông báo.

### 1.4. Công nghệ sử dụng
- **Ngôn ngữ & Framework:** Java 21 (JDK 21), Spring Boot (3.3.4 / 4.1.x), Spring Security + OAuth2 Resource Server (JWT `jjwt 0.11.5`), Spring Data JPA, Spring Validation, MapStruct `1.6.3`, Lombok.
- **Hạ tầng Microservices (Spring Cloud 2025.1.x):**
  - **Service Registry & Discovery:** Netflix Eureka Server & Eureka Client.
  - **API Gateway:** Spring Cloud Gateway (WebFlux) định tuyến động qua `lb://SERVICE-ID`.
  - **Load Balancing & HTTP Client:** Spring Cloud LoadBalancer kết hợp `RestClient` (`@LoadBalanced`, read timeout `3s`).
- **Message Broker:** RabbitMQ (`rabbitmq:3-management-alpine`) cho giao tiếp bất đồng bộ và retry listener.
- **Cơ sở dữ liệu:** MySQL 8.0 theo mô hình *Database-per-Service* (7 database độc lập).
- **Giám sát & Vận hành:** Spring Boot Actuator (`/actuator/health`, `/actuator/info`).
- **Container hóa & Triển khai:** Docker (multi-stage build với `maven:3.9-eclipse-temurin-21-alpine` và `eclipse-temurin:21-jre-alpine`), Docker Compose, Docker Bridge Network (`tro-network`), Named Volumes.
- **Tích hợp bên thứ ba:** VNPay Sandbox API, SMTP Mail.

### 1.5. Đối chiếu phần đã thực hiện ở Bài kiểm tra số 1 (TX1) và phần bổ sung ở Bài kiểm tra số 2

| Hạng mục | Đã thực hiện ở Bài kiểm tra số 1 (TX1) | Bổ sung / Nâng cấp cho Bài kiểm tra số 2 |
| :--- | :--- | :--- |
| **Số lượng dịch vụ nghiệp vụ** | 5 dịch vụ cốt lõi: `identity-service`, `property-service`, `tenant-service`, `contract-service`, `billing-service` (5 MySQL DB riêng). | Bổ sung thêm 2 dịch vụ mới: `payment-service` (thanh toán VNPay Sandbox, `payment_db`) và `notification-service` (gửi email thông báo, `notification_db`). |
| **Service Registry & API Gateway** | Chỉ mới thiết kế API Gateway trên sơ đồ kiến trúc; các dịch vụ gọi nhau trực tiếp qua URL cấu hình tĩnh. | Triển khai thực tế `eureka-server` (port `8761`) và `api-gateway` (Spring Cloud Gateway WebFlux, port `8888`) định tuyến qua `lb://SERVICE-ID`. |
| **Tích hợp & Giao tiếp dịch vụ** | Giao tiếp REST đồng bộ cơ bản qua `RestClient`, truyền JWT và xử lý một số lỗi nghiệp vụ. | Chuẩn hóa giao tiếp qua Service Discovery (`@LoadBalanced RestClient` với Service ID, không hardcode IP/port), cấu hình `readTimeout` 3s, xử lý lỗi tích hợp (HTTP 404, service không khả dụng/timeout); bổ sung giao tiếp bất đồng bộ qua **RabbitMQ**. |
| **Thanh toán & Thông báo** | Sinh ảnh VietQR tĩnh/động ở `billing-service`, chủ trọ xác nhận `PAID` thủ công. | Tự động hóa thanh toán qua `payment-service` (VNPay Sandbox + IPN) và gửi email bất đồng bộ qua `notification-service`. |
| **Container hóa & Triển khai** | Chạy từng service cục bộ trên máy cá nhân, chưa có Docker. | Tạo `Dockerfile` multi-stage cho toàn bộ 9 Spring Boot services; viết `docker-compose.yml` quản lý 17 containers (9 app services + 7 MySQL DBs + RabbitMQ), mạng `tro-network`, `.env.example` và 8 Docker Volumes. |
| **Vận hành & Giám sát** | Chưa có công cụ kiểm tra sức khỏe dịch vụ và kiểm thử chịu lỗi. | Tích hợp **Spring Boot Actuator** (`/actuator/health`, `/actuator/info`) cho toàn bộ 9 services, cấu hình Docker healthcheck, theo dõi log và kiểm thử dừng/khởi động lại container bảo toàn dữ liệu. |

---

## PHẦN 2. THIẾT KẾ KIẾN TRÚC

> **Kế thừa và bổ sung so với Bài kiểm tra số 1 (TX1):** Ở TX1, hệ thống mới chỉ dừng ở 5 dịch vụ nghiệp vụ (`identity`, `property`, `tenant`, `contract`, `billing`) giao tiếp qua URL tĩnh và mô hình API Gateway trên sơ đồ lý thuyết. Sang Bài kiểm tra số 2, nhóm đã **bổ sung hoàn chỉnh** `eureka-server` (Service Registry), `api-gateway` (Spring Cloud Gateway định tuyến động), 2 dịch vụ mới (`payment-service`, `notification-service`), Message Broker `rabbitmq`, cùng kiến trúc container hóa 17 containers với Docker network và named volumes.

### 2.1. Sơ đồ Microservices (Kiến trúc tích hợp và triển khai)

#### a) Sơ đồ kiến trúc tích hợp Microservices
```mermaid
flowchart LR
    Client["Client"] --> GW["API Gateway<br/>(:8888)"]
    GW -.-> Eureka["Eureka Server<br/>(:8761)"]

    GW --> Services

    subgraph Services["Microservices & Database-per-Service"]
        direction LR
        PAY["payment-service<br/>:8086 (payment_db)"]
        TEN["tenant-service<br/>:8082 (tenant_db)"]
        BILL["billing-service<br/>:8084 (billing_db)"]
        CON["contract-service<br/>:8083 (contract_db)"]
        PROP["property-service<br/>:8081 (property_db)"]
        ID["identity-service<br/>:8080 (identity_db)"]
        NOTI["notification-service<br/>:8085 (notification_db)"]
        RMQ[("RabbitMQ<br/>:5672")]

        PAY --> BILL & CON
        BILL --> CON & PROP
        TEN --> CON & ID
        CON --> PROP

        ID & CON & PAY -.-> RMQ
        RMQ -.-> NOTI & BILL
    end

    Services -.-> Eureka
```
*Hình 2.1. Sơ đồ kiến trúc tích hợp Microservices hệ thống QLTro (nét liền: HTTP/REST `@LoadBalanced RestClient`; nét đứt: Service Discovery & sự kiện bất đồng bộ RabbitMQ).*

**Giải thích sơ đồ kiến trúc tích hợp:**
- **Điểm vào thống nhất (`api-gateway:8888`):** Mọi yêu cầu từ Client đi qua API Gateway. Gateway tra cứu địa chỉ thực tế của dịch vụ đích từ `eureka-server` thông qua giao thức `lb://<SERVICE-ID>` (Spring Cloud LoadBalancer).
- **Service Registry (`eureka-server:8761`):** Tất cả 7 dịch vụ nghiệp vụ và `api-gateway` đều đăng ký thông tin instance và gửi heartbeat định kỳ về Eureka Server.
- **Hai cơ chế giao tiếp liên dịch vụ:**
  1. **Đồng bộ (HTTP/REST):** Các dịch vụ sử dụng `@LoadBalanced RestClient` gọi nhau qua Service ID (như `http://property-service`, `http://contract-service`), tự động chuyển tiếp JWT Bearer Token và áp dụng `readTimeout = 3s`.
  2. **Bất đồng bộ (Event-Driven qua RabbitMQ):** Các sự kiện như tạo tài khoản khách thuê (`identity-service` → `notification-service`), sự kiện hợp đồng (`contract-service` → `billing-service`) và hoàn tất thanh toán (`payment-service` → `billing-service`) được truyền qua RabbitMQ giúp giảm coupling và tăng khả năng chịu lỗi.
- **Tách biệt dữ liệu:** Mỗi dịch vụ nghiệp vụ kết nối duy nhất tới một cơ sở dữ liệu MySQL riêng biệt.

#### b) Sơ đồ kiến trúc triển khai (Docker Deployment)
```mermaid
flowchart LR
    Host["Host Machine"] -->|":8888 / :8761 / :8080..8086"| NET

    subgraph NET["Docker Network: tro-network (17 Containers)"]
        direction TB
        INFRA["eureka-server (:8761)<br/>api-gateway (:8888)"]
        APPS["7 Business Services<br/>(:8080 - :8086)"]
        RMQ["rabbitmq (:5672, :15672)"]
        DBS["7 MySQL 8.0 DBs<br/>(identity-db .. payment-db)"]

        INFRA <--> APPS
        APPS <--> RMQ
        APPS --> DBS
    end

    RMQ --- V0[("Volume: rabbitmq_data")]
    DBS --- V1[("7 Volumes: *_db_data")]
```
*Hình 2.2. Sơ đồ kiến trúc triển khai hệ thống QLTro trên Docker Compose.*

**Giải thích sơ đồ triển khai:**
- Toàn bộ **17 containers** (1 `eureka-server`, 1 `api-gateway`, 7 business services, 1 `rabbitmq`, 7 `mysql:8.0`) chạy cô lập trong cùng Docker bridge network `tro-network` và giao tiếp nội bộ qua tên container/Service ID.
- Dữ liệu trạng thái được lưu trữ bền vững thông qua **8 Docker Named Volumes** (`rabbitmq_data` và 7 volume `*_db_data`), bảo đảm không mất dữ liệu khi dừng hoặc khởi động lại container.

---

### 2.2. Trách nhiệm dịch vụ và Cơ sở dữ liệu tương ứng

Hệ thống áp dụng nghiêm ngặt nguyên tắc **Database-per-Service**: mỗi dịch vụ nghiệp vụ toàn quyền quản lý schema và dữ liệu của mình, không có khóa ngoại vật lý chéo CSDL và tuyệt đối không truy cập trực tiếp vào CSDL của dịch vụ khác để thay thế việc gọi API.

**Thay đổi về cơ sở dữ liệu so với Bài kiểm tra số 1 (TX1):**
- **Bổ sung 2 cơ sở dữ liệu mới:** Bên cạnh 5 CSDL từ TX1 (`identity_db`, `property_db`, `tenant_db`, `contract_db`, `billing_db`), hệ thống bổ sung thêm **`payment_db`** (bảng `payment_transactions` lưu giao dịch thanh toán VNPay) và **`notification_db`** (bảng `notification_logs` lưu lịch sử gửi email và kiểm soát chống xử lý trùng sự kiện).
- **Cô lập hạ tầng CSDL trên Docker:** Thay vì dùng chung một MySQL Server cục bộ như ở TX1, ở Bài kiểm tra số 2 mỗi trong 7 dịch vụ được tách thành một **container MySQL 8.0 riêng biệt** (`identity-db` … `payment-db`) gắn với **7 Docker Named Volumes** độc lập (`*_db_data`).

- **Nhóm dịch vụ hạ tầng (không có CSDL):**
  - `eureka-server` (`8761`): Lưu trữ registry in-memory danh sách các service instance đang hoạt động và trạng thái sức khỏe (UP/DOWN).
  - `api-gateway` (`8888`): Định tuyến request theo path (`/api/v1/auth/**`, `/api/v1/rooms/**`, `/api/v1/tenants/**`, `/api/v1/contracts/**`, `/api/v1/invoices/**`, `/api/v1/utilities/**`, `/api/v1/payments/**`) tới đúng Service ID tương ứng.
- **Nhóm 7 dịch vụ nghiệp vụ & CSDL sở hữu:**
  - `identity-service` (`8080`) → `identity_db` (`sys_accounts`, `refresh_tokens`): Định danh, xác thực BCrypt, phát hành/làm mới/thu hồi JWT Token, quản lý tài khoản chủ trọ và khách thuê.
  - `property-service` (`8081`) → `property_db` (`prop_rooms`): Quản lý danh mục phòng trọ, giá niêm yết, tiện nghi và trạng thái phòng (`AVAILABLE` / `OCCUPIED`).
  - `tenant-service` (`8082`) → `tenant_db` (`tenant_profiles`): Lưu trữ hồ sơ pháp lý khách thuê (họ tên, SĐT, CCCD), kiểm tra ràng buộc hợp đồng trước khi xóa.
  - `contract-service` (`8083`) → `contract_db` (`contract_agreements`): Quản lý vòng đời hợp đồng (Check-in, Check-out, tiền cọc, thời hạn thuê).
  - `billing-service` (`8084`) → `billing_db` (`utility_configs`, `bill_invoices`): Cấu hình đơn giá điện/nước/dịch vụ, ghi chỉ số tiêu thụ, lập hóa đơn, sinh VietQR và báo cáo doanh thu.
  - `payment-service` (`8086`) → `payment_db` (`payment_transactions`): Quản lý giao dịch thanh toán trực tuyến qua VNPay Sandbox, xác thực chữ ký IPN/Return và đối soát trạng thái giao dịch.
  - `notification-service` (`8085`) → `notification_db` (`notification_logs`): Tiêu thụ sự kiện từ RabbitMQ, gửi email thông báo qua SMTP và lưu lịch sử gửi thông báo.

#### Bảng mô tả tổng hợp các dịch vụ

| Tên dịch vụ (Port) | Chức năng chính | API tiêu biểu | Database (Bảng) | Consumer / Provider | Dịch vụ phụ thuộc |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`eureka-server`** (`8761`) | Service Registry & Discovery | `/eureka/**`, `/actuator/health` | Không có | Hạ tầng Registry | Không có |
| **`api-gateway`** (`8888`) | Định tuyến động `lb://SERVICE-ID` | `/api/v1/**`, `/actuator/health` | Không có | Gateway / Discovery Client | `eureka-server`, 7 business services |
| **`identity-service`** (`8080`) | Xác thực JWT, quản lý tài khoản | `POST /api/v1/auth/login`, `/refresh`, `/logout`, `/change-password`; `POST/PUT /api/v1/accounts/tenants`, `DELETE /api/v1/accounts/{tenantId}` | `identity_db` (`sys_accounts`, `refresh_tokens`) | **Provider** (cho `tenant-service`); **Event Producer** | `eureka-server`, `rabbitmq` |
| **`property-service`** (`8081`) | Quản lý phòng & trạng thái phòng | `GET/POST/PUT/PATCH/DELETE /api/v1/rooms/**`; `GET /internal/check-status/{id}`, `PATCH /internal/{id}/status` | `property_db` (`prop_rooms`) | **Provider** (cho `contract-service`, `billing-service`) | `eureka-server` |
| **`tenant-service`** (`8082`) | Quản lý hồ sơ khách thuê | `GET/POST /api/v1/tenants`, `PUT/DELETE /api/v1/tenants/{tenantId}` | `tenant_db` (`tenant_profiles`) | **Consumer** (gọi `identity-service`, `contract-service`) | `eureka-server`, `identity-service`, `contract-service` |
| **`contract-service`** (`8083`) | Quản lý hợp đồng thuê trọ | `POST /api/v1/contracts/checkin`, `PATCH /{id}/checkout`, `GET /{contractId}`, `GET /my-contracts`, `GET /internal/check-active` | `contract_db` (`contract_agreements`) | **Consumer** (gọi `property-service`) & **Provider** (cho `tenant`, `billing`, `payment`); **Event Producer** | `eureka-server`, `property-service`, `rabbitmq` |
| **`billing-service`** (`8084`) | Đơn giá tiện ích, hóa đơn, doanh thu | `POST/GET /api/v1/invoices`, `GET /{id}`, `PATCH /{id}/status`, `GET /revenue-report`; `GET/POST/PUT /api/v1/utilities` | `billing_db` (`bill_invoices`, `utility_configs`) | **Consumer** (gọi `contract`, `property`) & **Provider** (cho `payment-service`); **Event Consumer** | `eureka-server`, `contract-service`, `property-service`, `rabbitmq` |
| **`payment-service`** (`8086`) | Thanh toán VNPay Sandbox & IPN | `POST/GET /api/v1/payments`, `GET /{id}`, `PATCH /{transactionCode}/confirm`, `PATCH /{transactionCode}/cancel`, `GET /vnpay-ipn`, `GET /vnpay-return` | `payment_db` (`payment_transactions`) | **Consumer** (gọi `billing-service`, `contract-service`); **Event Producer** | `eureka-server`, `billing-service`, `contract-service`, `rabbitmq` |
| **`notification-service`** (`8085`) | Gửi email SMTP & lưu log thông báo | Không expose API nghiệp vụ (`/actuator/health`) | `notification_db` (`notification_logs`) | **Event Consumer** (nhận sự kiện từ RabbitMQ) | `eureka-server`, `rabbitmq` |

---

### 2.3. Phân định Consumer / Provider và Quy trình nghiệp vụ giao tiếp

#### a) Phân định cặp Consumer – Provider
- **Giao tiếp đồng bộ (REST API qua `@LoadBalanced RestClient`):**
  - `tenant-service` (**Consumer**) → `identity-service` (**Provider**): Tạo, cập nhật, xóa tài khoản khách thuê.
  - `tenant-service` (**Consumer**) → `contract-service` (**Provider**): Kiểm tra khách thuê có đang ràng buộc hợp đồng `ACTIVE` trước khi xóa.
  - `contract-service` (**Consumer**) → `property-service` (**Provider**): Kiểm tra phòng trống (`AVAILABLE`) và cập nhật trạng thái phòng (`OCCUPIED`/`AVAILABLE`).
  - `billing-service` (**Consumer**) → `contract-service` & `property-service` (**Providers**): Lấy thông tin hợp đồng và đơn giá phòng khi lập/xem hóa đơn.
  - `payment-service` (**Consumer**) → `billing-service` & `contract-service` (**Providers**): Kiểm tra hóa đơn hợp lệ (`UNPAID`) và xác thực quyền sở hữu hợp đồng trước khi tạo giao dịch VNPay.
- **Giao tiếp bất đồng bộ (RabbitMQ):**
  - `identity-service` (**Producer**) → `notification-service` (**Consumer**): Gửi email thông tin tài khoản mới tạo.
  - `contract-service` (**Producer**) → `billing-service` (**Consumer**): Đồng bộ sự kiện hợp đồng.
  - `payment-service` (**Producer**) → `billing-service` (**Consumer**): Tự động cập nhật trạng thái hóa đơn sang `PAID` khi thanh toán thành công.

#### b) Các quy trình nghiệp vụ tiêu biểu giữa nhiều dịch vụ
1. **Quy trình Khởi tạo hợp đồng thuê (Check-in) & Đồng bộ trạng thái phòng:**
   - Chủ trọ gửi `POST /api/v1/contracts/checkin` qua `api-gateway` tới `contract-service`.
   - `contract-service` (Consumer) gọi `GET /api/v1/rooms/internal/check-status/{id}` tới `property-service` (Provider) để kiểm tra phòng tồn tại và đang `AVAILABLE`.
   - Nếu hợp lệ, `contract-service` lưu hợp đồng `ACTIVE` vào `contract_db`, sau đó gọi `PATCH /api/v1/rooms/internal/{roomId}/status` sang `property-service` để chuyển phòng sang `OCCUPIED`, đồng thời phát sự kiện qua RabbitMQ.
2. **Quy trình Thanh toán hóa đơn trực tuyến qua VNPay:**
   - Khách thuê gửi `POST /api/v1/payments` qua `api-gateway` tới `payment-service`.
   - `payment-service` (Consumer) gọi `billing-service` (Provider) lấy thông tin hóa đơn và số tiền cần thanh toán, đồng thời gọi `contract-service` (Provider) xác minh hóa đơn thuộc về đúng khách thuê đang đăng nhập.
   - `payment-service` lưu giao dịch `PENDING` và trả về URL VNPay. Khi VNPay gọi callback về `/api/v1/payments/vnpay-ipn`, `payment-service` xác thực chữ ký, cập nhật giao dịch thành `SUCCESS` và phát sự kiện `PAYMENT_COMPLETED` qua RabbitMQ để `billing-service` chuyển hóa đơn thành `PAID`.

---

### 2.4. Nhận xét các vấn đề phát sinh trong quá trình thiết kế kiến trúc
- **Chuyển đổi từ URL cố định (TX1) sang Service Discovery:** Ở TX1, các service trỏ thẳng `localhost:808x` nên dễ cấu hình nhưng không thể scale hoặc chạy linh hoạt trong Docker. Khi chuyển sang `http://<service-id>` kết hợp `@LoadBalanced RestClient`, bắt buộc phải cấu hình tách biệt `@Primary RestClient.Builder` (cho các lời gọi thông thường nếu cần) và `@LoadBalanced RestClient.Builder` (cho giao tiếp nội bộ qua Eureka) để tránh xung đột bean trong Spring.
- **Quản lý thứ tự khởi động và phụ thuộc giữa 17 containers:** Khi triển khai toàn bộ hệ thống trên Docker, các business services không thể đăng ký Eureka hoặc kết nối DB/RabbitMQ nếu hạ tầng chưa sẵn sàng. Nhóm phải thiết kế `healthcheck` cho từng MySQL DB, RabbitMQ và `eureka-server` kết hợp `depends_on` (`condition: service_healthy`) để đảm bảo tính ổn định khi khởi động đồng loạt.
- **Đảm bảo tính nhất quán dữ liệu theo mô hình Database-per-Service:** Do không có transaction phân tán (2PC) giữa các DB, các thao tác liên dịch vụ (như Check-in hợp đồng đồng bộ trạng thái phòng hay Thanh toán VNPay cập nhật hóa đơn) phải thiết kế thêm bước kiểm tra điều kiện trước khi ghi, bắt lỗi chặt chẽ (`readTimeout = 3s`) và kết hợp RabbitMQ retry khi xử lý sự kiện bất đồng bộ.

---

## PHẦN 3. TÍCH HỢP DỊCH VỤ

### 3.1. Quy trình nghiệp vụ tích hợp Consumer – Provider
Hệ thống tuân thủ tuyệt đối nguyên tắc **không truy cập trực tiếp vào cơ sở dữ liệu của dịch vụ khác** để thay thế việc gọi API. Mọi nhu cầu đọc, xác minh hoặc cập nhật dữ liệu liên dịch vụ đều thực hiện thông qua REST API (đồng bộ) hoặc RabbitMQ (bất đồng bộ).

Hai quy trình nghiệp vụ tích hợp tiêu biểu được triển khai và kiểm thử trong hệ thống:
1. **Quy trình 1 — Khởi tạo hợp đồng thuê (Check-in):**
   - `contract-service` (**Consumer**) tiếp nhận `POST /api/v1/contracts/checkin` từ Chủ trọ.
   - Gọi `property-service` (**Provider**) qua `GET /api/v1/rooms/internal/check-status/{id}` để xác minh phòng tồn tại và đang ở trạng thái `AVAILABLE`.
   - Sau khi lưu hợp đồng `ACTIVE` vào `contract_db`, `contract-service` gọi `PATCH /api/v1/rooms/internal/{id}/status` sang `property-service` để chuyển trạng thái phòng sang `OCCUPIED`, đồng thời phát sự kiện `ContractCreatedEvent` qua RabbitMQ.
2. **Quy trình 2 — Lập hóa đơn hàng tháng (`POST /api/v1/invoices`):**
   - `billing-service` (**Consumer**) tiếp nhận `POST /api/v1/invoices` từ Chủ trọ.
   - Gọi `contract-service` (**Provider**) qua `GET /api/v1/contracts/{contractId}` để kiểm tra hợp đồng tồn tại, đang `ACTIVE` và lấy `roomId`.
   - Gọi `property-service` (**Provider**) qua `GET /api/v1/rooms/{id}` để lấy số phòng và giá phòng niêm yết, kết hợp đơn giá điện/nước trong `utility_configs` để tính tổng tiền và lưu hóa đơn `UNPAID` vào `bill_invoices`.

```mermaid
sequenceDiagram
    actor Landlord as Chủ trọ
    participant GW as API Gateway (:8888)
    participant BILL as billing-service (Consumer)
    participant CON as contract-service (Provider)
    participant PROP as property-service (Provider)

    Landlord->>GW: POST /api/v1/invoices (JWT)
    GW->>BILL: Forward request + JWT
    BILL->>CON: GET /api/v1/contracts/{contractId}
    alt Hợp đồng 404 hoặc Provider không khả dụng/timeout
        CON-->>BILL: 404 Not Found / ResourceAccessException
        BILL-->>Landlord: 404 Not Found / 503 Service Unavailable
    else Hợp đồng ACTIVE
        CON-->>BILL: 200 OK (ContractSummary)
        BILL->>PROP: GET /api/v1/rooms/{id}
        PROP-->>BILL: 200 OK (RoomSummary)
        BILL->>BILL: Tính tiền & lưu bill_invoices
        BILL-->>Landlord: 201 Created (InvoiceDetailResponse)
    end
```
*Hình 3.1. Sơ đồ tuần tự quy trình tích hợp Lập hóa đơn hàng tháng (`billing-service` → `contract-service` & `property-service`).*

---

### 3.2. API Contract của các quy trình tích hợp

#### 1) Quy trình 1 — Khởi tạo hợp đồng thuê (Check-in)
- **API đầu vào của Consumer (`contract-service`):**
  - `POST /api/v1/contracts/checkin` (Quyền: `ROLE_LANDLORD`).
  - **Request Body (`ContractCreateRequest`):** `roomId` (`@NotNull`), `tenantId` (`@NotNull`), `deposit` (`@NotNull`, `@DecimalMin("0.0")`), `startDate` (`@NotNull`), `endDate`.
  - **Response `200 OK` (`ContractResponse`):** Thông tin hợp đồng mới với `status: "ACTIVE"`.
- **Các API của Provider (`property-service`) được gọi:**
  - `GET /api/v1/rooms/internal/check-status/{id}`: Kiểm tra phòng có sẵn sàng (`AVAILABLE`) hay không → trả về `200 OK` (`true`/`false`), hoặc `404 Not Found` nếu phòng không tồn tại.
  - `PATCH /api/v1/rooms/internal/{id}/status`: Nhận body `{"status": "OCCUPIED"}` để cập nhật trạng thái phòng → trả về `200 OK` (`Room` JSON).

#### 2) Quy trình 2 — Lập hóa đơn hàng tháng
- **API đầu vào của Consumer (`billing-service`):**
  - `POST /api/v1/invoices` (Quyền: `ROLE_LANDLORD`).
  - **Request Body (`InvoiceCreateRequest`):** `contractId` (`@NotNull`), `month` (`@Min(1) @Max(12)`), `year` (`@Min(2020)`), `oldElec` (`@DecimalMin("0.0")`), `newElec` (`@DecimalMin("0.0")`), `waterUsageOrCost` (`@DecimalMin("0.0")`), `otherCost` (mặc định `0`).
  - **Response `201 Created` (`InvoiceDetailResponse`):** Chi tiết hóa đơn đã tính `elecCost`, `waterCost`, `roomCost`, `otherCost`, `totalAmount`, `status: "UNPAID"`.
- **Các API của Provider được gọi:**
  - `GET /api/v1/contracts/{contractId}` (`contract-service`): Trả về `200 OK` (`ContractSummary`: `id`, `roomId`, `tenantId`, `status`), hoặc `404 Not Found` nếu hợp đồng không tồn tại.
  - `GET /api/v1/rooms/{id}` (`property-service`, hỗ trợ `?slow=true` để test timeout): Trả về `200 OK` (`RoomSummary`: `id`, `roomNumber`, `price`, `status`), hoặc `404 Not Found` nếu phòng không tồn tại.

#### 3) Cấu trúc phản hồi lỗi chuẩn (`ErrorResponse`)
Tất cả các dịch vụ đều dùng `@RestControllerAdvice` (`GlobalExceptionHandler`) trả về định dạng JSON thống nhất:
```json
{
  "timestamp": "2026-11-26T21:15:00",
  "status": 503,
  "error": "Service Unavailable",
  "message": "property-service hiện không khả dụng.",
  "path": "/api/v1/invoices"
}
```

---

### 3.3. Cách Consumer gọi Provider và Kiểm tra dữ liệu
1. **Cấu hình `@LoadBalanced RestClient` (`AppConfig.java`):**
   - Trong `contract-service` và `billing-service` (cùng `tenant-service`, `payment-service`), các bean `RestClient` được tạo từ `@LoadBalanced RestClient.Builder` với `baseUrl` là **Service ID** (`http://property-service`, `http://contract-service`), hoàn toàn không hardcode IP hoặc port.
   - Cấu hình `JdkClientHttpRequestFactory` với `setReadTimeout(Duration.ofSeconds(3))` để tránh treo thread khi Provider phản hồi chậm.
2. **Chuyển tiếp ngữ cảnh bảo mật (JWT Token Relay):**
   - Sử dụng `requestInterceptor` trích xuất `Jwt` từ `SecurityContextHolder` và gắn tự động vào header `Authorization: Bearer <token>` khi Consumer gọi Provider.
3. **Kiểm tra dữ liệu đầu vào và kết quả từ Provider:**
   - **Đầu vào:** Kiểm tra bằng Jakarta Bean Validation (`@Valid`) kết hợp kiểm tra logic (`newElec >= oldElec`, `otherCost >= 0`, chưa lập hóa đơn trùng tháng/năm).
   - **Kết quả từ Provider:** Kiểm tra `null` sau `.body(...)`; trong Check-in kiểm tra `Boolean.TRUE.equals(isAvailable)`; trong Lập hóa đơn kiểm tra `contract.status()` phải là `"ACTIVE"` và `room.price() != null`.

---

### 3.4. Xử lý lỗi tích hợp và Kiểm thử

#### a) Chiến lược xử lý các tình huống lỗi
Tại `ContractService` và `BillingService.fetchExternal(...)`, Consumer bắt và phân loại rõ các ngoại lệ khi gọi Provider:

| Tình huống lỗi | Exception bắt được từ `RestClient` | Xử lý của Consumer & HTTP Status trả về |
| :--- | :--- | :--- |
| **1. Provider không tìm thấy dữ liệu (HTTP 404)** | `RestClientResponseException` (`status == 404`) | `BillingService` ném `ResourceNotFoundException` → trả **`404 Not Found`** (ví dụ: *"Không tìm thấy hợp đồng ID: 9999"*). |
| **2. Provider không khả dụng, dừng hoặc Timeout (> 3s)** | `ResourceAccessException` | Ném `ServiceUnavailableException` → `GlobalExceptionHandler` trả **`503 Service Unavailable`** (ví dụ: *"Dịch vụ quản lý phòng hiện không khả dụng."*). |
| **3. Provider trả lỗi khác (4xx / 5xx)** | `RestClientResponseException` / `RestClientException` | Ném `ExternalServiceException` → trả **`502 Bad Gateway`** (`billing-service`) hoặc **`500`** (`contract-service`). |

#### b) Bảng ca kiểm thử tích hợp & Minh chứng
| Mã TC | Kịch bản kiểm thử | Đầu vào / Điều kiện | Kết quả kỳ vọng | Trạng thái |
| :--- | :--- | :--- | :--- | :--- |
| **IT-01** | Check-in thành công (`contract` → `property`) | `POST /api/v1/contracts/checkin` với `roomId=2` (`AVAILABLE`), `tenantId=1` | Tạo hợp đồng `ACTIVE` (`200 OK`); phòng `2` chuyển sang `OCCUPIED` | Đạt |
| **IT-02** | Lập hóa đơn thành công (`billing` → `contract` + `property`) | `POST /api/v1/invoices` với `contractId=1` (`ACTIVE`), `month=11`, `year=2026` | Trả về **`201 Created`**, tự động lấy `roomNumber` và `roomCost` từ Provider | Đạt |
| **IT-03** | Tình huống lỗi 1 — Provider trả HTTP `404 Not Found` | `POST /api/v1/invoices` với `contractId=9999` (không tồn tại) | `contract-service` trả `404` → `billing-service` trả **`404 Not Found`** | Đạt |
| **IT-04** | Tình huống lỗi 2 — Provider không khả dụng | Dừng container `property-service`, gọi `POST /api/v1/contracts/checkin` hoặc `POST /api/v1/invoices` | Consumer bắt `ResourceAccessException`, trả **`503 Service Unavailable`** | Đạt |
| **IT-05** | Tình huống lỗi 3 — Provider phản hồi chậm vượt Timeout 3s | Gọi `GET /api/v1/rooms/1?slow=true` (delay 10s) từ Consumer | `RestClient` ngắt sau 3s, trả **`503 Service Unavailable`** | Đạt |

> **[CHÈN ẢNH MINH CHỨNG TẠI ĐÂY]**
> - *Ảnh 3.1:* Postman gọi `POST /api/v1/contracts/checkin` hoặc `POST /api/v1/invoices` thành công (kèm giải thích dữ liệu trả về từ Provider).
> - *Ảnh 3.2:* Postman kiểm thử tình huống lỗi 1 — truyền `contractId=9999`, nhận `404 Not Found` từ `billing-service`.
> - *Ảnh 3.3:* Postman kiểm thử tình huống lỗi 2 — dừng `property-service` (hoặc trigger timeout > 3s), nhận `503 Service Unavailable`.

#### c) Nhận xét các vấn đề phát sinh trong quá trình tích hợp
- **Timeout khi Provider xử lý chậm:** Nếu không cấu hình `readTimeout`, khi một Provider bị treo hoặc xử lý lâu, Consumer bị giữ kết nối chờ vô thời hạn. Việc đặt `readTimeout = 3s` trên `JdkClientHttpRequestFactory` giúp Consumer fail-fast và trả mã `503` rõ ràng cho người dùng.
- **Lan truyền lỗi 404 từ Provider:** Mặc định `RestClient` ném `RestClientResponseException` cho mọi mã 4xx; nếu không tách riêng nhánh `HttpStatus.NOT_FOUND`, Consumer sẽ trả nhầm thành `502 Bad Gateway`. Nhờ kiểm tra `e.getStatusCode() == HttpStatus.NOT_FOUND` trong `fetchExternal`, lỗi dữ liệu không tồn tại được ánh xạ đúng về `404 Not Found`.

---

## PHẦN 4. SERVICE REGISTRY

> **Phần bổ sung cho Bài kiểm tra số 2:** Ở Bài kiểm tra số 1 (TX1), hệ thống chưa triển khai Service Registry nên các dịch vụ gọi nhau qua địa chỉ tĩnh. Sang Bài kiểm tra số 2, nhóm đã xây dựng hoàn chỉnh **`eureka-server`** và chuyển toàn bộ `api-gateway` cùng 7 dịch vụ nghiệp vụ sang mô hình đăng ký và khám phá dịch vụ động.

### 4.1. Eureka Server
`eureka-server` đóng vai trò **Service Registry** trung tâm, lưu trữ danh sách các instance đang hoạt động và theo dõi trạng thái sống còn qua cơ chế heartbeat định kỳ:
- **Dependency (`eureka-server/pom.xml`):** `spring-cloud-starter-netflix-eureka-server` (Spring Cloud `2025.1.4`).
- **Kích hoạt (`EurekaServerApplication.java`):** Sử dụng annotation `@EnableEurekaServer`.
- **Cấu hình (`eureka-server/src/main/resources/application.yaml`):**
  - Chạy trên cổng `8761` (`server.port: 8761`), tên ứng dụng `eureka-server`.
  - Đặt `eureka.client.register-with-eureka: false` và `eureka.client.fetch-registry: false` vì đây là máy chủ Registry trung tâm, không tự đăng ký vào chính nó.
- **Triển khai Docker (`docker-compose.yml`):** Expose port `8761:8761` để truy cập Dashboard tại `http://localhost:8761` và cấu hình healthcheck kiểm tra `http://localhost:8761/eureka/apps` trước khi các client khởi động.

---

### 4.2. Đăng ký dịch vụ (Service Registration)
Tất cả **8 dịch vụ còn lại** (`api-gateway`, `identity-service`, `property-service`, `tenant-service`, `contract-service`, `billing-service`, `notification-service`, `payment-service`) đều được tích hợp `spring-cloud-starter-netflix-eureka-client` để tự động đăng ký vào `eureka-server` khi khởi động:

- **Cấu hình phía Client:**
  - `spring.application.name`: Khai báo định danh duy nhất cho từng dịch vụ (trở thành **Service ID** trên Eureka như `PROPERTY-SERVICE`, `CONTRACT-SERVICE`, `BILLING-SERVICE`…).
  - `eureka.client.service-url.defaultZone`: Trỏ tới `http://localhost:8761/eureka/` khi chạy cục bộ, và được ghi đè qua biến môi trường `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka-server:8761/eureka/` trong `docker-compose.yml`.
  - `eureka.instance.prefer-ip-address=true`: Đăng ký bằng địa chỉ IP của container trong mạng `tro-network` để các container khác gọi chính xác, tránh lỗi phân giải hostname giữa các container.

> **[CHÈN ẢNH 4.1 TẠI ĐÂY]**
>
> *Hình 4.1. Giao diện Eureka Dashboard (`http://localhost:8761`) hiển thị đầy đủ 8 dịch vụ đã đăng ký thành công với trạng thái `UP (1)`.*
>
> **Giải thích nội dung và kết quả (Hình 4.1):**
> - **Thông tin hệ thống (System Status):** Máy chủ `eureka-server` hoạt động ổn định (`Uptime: 00:01`, môi trường mặc định `test`, trung tâm dữ liệu `default`).
> - **Danh sách dịch vụ đã đăng ký (Instances currently registered with Eureka):** Toàn bộ **8/8 dịch vụ** đều đã tự động đăng ký thành công vào Registry, mỗi dịch vụ có **1 instance** đang ở trạng thái **`UP (1)`** trên đúng cổng cấu hình:
>   - `API-GATEWAY` (cổng `8888`), `IDENTITY-SERVICE` (`8080`), `PROPERTY-SERVICE` (`8081`), `TENANT-SERVICE` (`8082`), `CONTRACT-SERVICE` (`8083`), `BILLING-SERVICE` (`8084`), `NOTIFICATION-SERVICE` (`8085`), `PAYMENT-SERVICE` (`8086`).
> - **Ý nghĩa & Kết quả:** Định dạng `<container-id>:<service-name>:<port>` ở cột **Status** xác nhận các container trong mạng Docker `tro-network` đã kết nối thành công tới `http://eureka-server:8761/eureka/`. Điều này chứng tỏ Service Registry đã sẵn sàng phục vụ cơ chế Service Discovery cho `api-gateway` (`lb://...`) và các Consumer Services.

---

### 4.3. Service Discovery (Khám phá và gọi dịch vụ qua Service ID)
Hệ thống áp dụng Service Discovery ở cả **API Gateway** và **giao tiếp nội bộ giữa các Business Services**, loại bỏ hoàn toàn việc hardcode địa chỉ IP hoặc port của Provider:

1. **Tại `api-gateway` (`application.yml`):**
   - Các route sử dụng giao thức **`lb://<SERVICE-ID>`** (LoadBalancer) để tự động tra cứu instance từ Eureka Server, ví dụ:
     - `/api/v1/auth/**` → `lb://IDENTITY-SERVICE`
     - `/api/v1/rooms/**` → `lb://PROPERTY-SERVICE`
     - `/api/v1/tenants/**` → `lb://TENANT-SERVICE`
     - `/api/v1/contracts/**` → `lb://CONTRACT-SERVICE`
     - `/api/v1/invoices/**`, `/api/v1/utilities/**` → `lb://BILLING-SERVICE`
     - `/api/v1/payments/**` → `lb://PAYMENT-SERVICE`
2. **Tại các Consumer Services (`AppConfig.java`):**
   - Khai báo bean `@LoadBalanced RestClient.Builder` (Spring Cloud LoadBalancer).
   - Khi khởi tạo `RestClient`, `baseUrl` được cấu hình bằng **Service ID** (ví dụ `property.service.url=http://property-service`, `contract.service.url=http://contract-service`, `billing.service.url=http://billing-service`, `identity.service.url=http://identity-service`).
   - Khi Consumer gọi `.uri("/api/v1/rooms/{id}", id)`, LoadBalancer sẽ tự động phân giải `http://property-service` thành địa chỉ IP và port thực tế của instance `PROPERTY-SERVICE` lấy từ Eureka Registry.

> **[CHÈN ẢNH MINH CHỨNG TẠI ĐÂY]**
> - *Ảnh 4.2:* Đoạn cấu hình `AppConfig.java` (`@LoadBalanced`) + `application.properties` dùng Service ID (`http://property-service`) và kết quả Postman gọi API xuyên qua `api-gateway` (`:8888`) thành công.

---

### 4.4. Kết quả kiểm thử Service Registry & Discovery

#### a) Bảng kịch bản kiểm thử
| Mã TC | Kịch bản kiểm thử | Thao tác thực hiện | Kết quả quan sát được | Trạng thái |
| :--- | :--- | :--- | :--- | :--- |
| **SD-01** | Đăng ký dịch vụ khi khởi động hệ thống | Chạy `docker compose up -d` và mở `http://localhost:8761` | Toàn bộ 8 dịch vụ (`api-gateway` + 7 business services) đăng ký thành công với trạng thái `UP` | Đạt |
| **SD-02** | Consumer gọi Provider qua Service ID | Gửi `POST /api/v1/invoices` qua `api-gateway:8888` | `billing-service` phân giải `http://contract-service` và `http://property-service` từ Eureka, lập hóa đơn `201 Created` | Đạt |
| **SD-03** | Dừng một dịch vụ Provider | Chạy `docker compose stop property-service` | Eureka Dashboard ghi nhận `PROPERTY-SERVICE` mất kết nối/bị gỡ khỏi registry; gọi `POST /api/v1/invoices` trả về `503 Service Unavailable` an toàn (không crash Consumer) | Đạt |
| **SD-04** | Khởi động lại Provider và phục hồi | Chạy `docker compose start property-service`, chờ ~30–40s | `PROPERTY-SERVICE` tự động đăng ký lại trạng thái `UP` trên Eureka; gọi lại `POST /api/v1/invoices` hoạt động bình thường (`201 Created`) | Đạt |

> **[CHÈN ẢNH MINH CHỨNG TẠI ĐÂY]**
> - *Ảnh 4.3:* Trạng thái khi dừng `property-service` (trên Eureka Dashboard / kết quả `503 Service Unavailable` trên Postman).
> - *Ảnh 4.4:* Trạng thái sau khi khởi động lại `property-service` — dịch vụ tự đăng ký lại `UP` trên Eureka và luồng tích hợp hoạt động bình thường trở lại.

#### b) Nhận xét các vấn đề phát sinh khi vận hành Service Registry
- **Độ trễ cập nhật trạng thái khi Provider dừng đột ngột:** Theo cơ chế mặc định của Eureka (heartbeat mỗi 30s, lease expiration 90s và client registry cache mỗi 30s), khi vừa chạy `docker compose stop property-service`, trong vài chục giây đầu Consumer có thể vẫn giữ cache địa chỉ cũ nên khi gọi sẽ gặp lỗi kết nối (`ResourceAccessException` → `503`). Tương tự khi `start` lại, cần chờ một khoảng thời gian ngắn để Eureka Client đăng ký lại và các Consumer làm mới cache.
- **Phân giải IP trong mạng Docker (`prefer-ip-address=true`):** Nếu không bật `eureka.instance.prefer-ip-address=true`, container có thể đăng ký bằng container ID ngẫu nhiên gây khó khăn khi định tuyến giữa các container hoặc từ Gateway. Việc bật cờ này giúp đảm bảo giao tiếp nội bộ trong `tro-network` luôn ổn định.

---

## PHẦN 5. TRIỂN KHAI HỆ THỐNG

> **Phần bổ sung cho Bài kiểm tra số 2:** Ở Bài kiểm tra số 1 (TX1), toàn bộ dịch vụ chạy thủ công trên máy cục bộ. Sang Bài kiểm tra số 2, nhóm đã container hóa hoàn toàn hệ thống bằng Docker và điều phối đồng bộ qua Docker Compose.

### 5.1. Dockerfile
Cả **9 ứng dụng Spring Boot** (`eureka-server`, `api-gateway` và 7 dịch vụ nghiệp vụ) đều có `Dockerfile` riêng áp dụng kỹ thuật **Multi-stage Build** để tối ưu kích thước image và tăng cường bảo mật:
- **Stage 1 (`builder`):** Sử dụng image `maven:3.9-eclipse-temurin-21-alpine`, sao chép `pom.xml` để chạy `mvn -B dependency:go-offline` (tận dụng Docker layer cache cho thư viện Maven), sau đó biên dịch mã nguồn thành file `.jar` bằng `mvn -B clean package -DskipTests`.
- **Stage 2 (`runtime`):** Sử dụng image nhẹ `eclipse-temurin:21-jre-alpine` (chỉ chứa JRE 21), tạo nhóm và người dùng không có quyền root (`appgroup`/`appuser`), sao chép file `.jar` từ stage `builder` sang `/app/app.jar`, mở cổng `EXPOSE` tương ứng từng dịch vụ (`8761`, `8888`, `8080`–`8086`) và khởi chạy qua `ENTRYPOINT ["java", "-jar", "app.jar"]`.

---

### 5.2. Docker Compose
File `docker-compose.yml` tại thư mục gốc điều phối đồng thời **17 containers** (1 `rabbitmq`, 7 MySQL 8.0, `eureka-server`, `api-gateway` và 7 business services):
- **Kiểm soát thứ tự khởi động (`depends_on` + `condition: service_healthy`):**
  1. Các container hạ tầng (`*-db`, `rabbitmq`, `eureka-server`) khởi động và tự kiểm tra sức khỏe trước.
  2. `api-gateway` chỉ khởi động khi `eureka-server` đạt trạng thái `healthy`.
  3. Các dịch vụ nghiệp vụ chỉ khởi động khi database riêng của nó, `eureka-server` (và `rabbitmq` đối với các dịch vụ có dùng message broker) đều đã `healthy`.
- **Các lệnh vận hành chính:**
  - Build image và khởi động toàn hệ thống: `docker compose up -d --build`
  - Kiểm tra trạng thái container: `docker compose ps`
  - Dừng toàn hệ thống (giữ lại dữ liệu volume): `docker compose down`

> **[CHÈN ẢNH 5.1 TẠI ĐÂY]**
> - *Ảnh 5.1:* Kết quả chạy `docker compose ps` hiển thị toàn bộ 17 containers đang ở trạng thái `Up (healthy)`. *(Kèm chú thích giải thích các container và trạng thái healthy).*

---

### 5.3. Network
Toàn bộ 17 containers được kết nối vào một mạng cầu nối riêng tên **`tro-network`** (`driver: bridge`):
- **Phân giải tên nội bộ (Internal DNS):** Các container giao tiếp trực tiếp với nhau qua **tên service** định nghĩa trong `docker-compose.yml` thay vì `localhost` (ví dụ: `http://eureka-server:8761/eureka/`, `rabbitmq:5672`, `jdbc:mysql://identity-db:3306/...`).
- **Cô lập và mở cổng (Port Mapping):** Chỉ các cổng cần thiết cho kiểm thử/truy cập bên ngoài (`8888` cho API Gateway, `8761` cho Eureka, `8080`–`8086` cho business services, `5672`/`15672` cho RabbitMQ) mới được ánh xạ ra máy host; 7 container MySQL không expose cổng ra ngoài host, chỉ cho phép truy cập nội bộ trong `tro-network` để tăng bảo mật.

---

### 5.4. Database
Thay vì dùng chung một MySQL Server như ở TX1, hạ tầng triển khai trên Docker tách riêng **7 container `mysql:8.0`** (`identity-db`, `property-db`, `tenant-db`, `contract-db`, `billing-db`, `notification-db`, `payment-db`):
- **Khởi tạo tự động:** Mỗi container DB nhận `MYSQL_ROOT_PASSWORD=${DB_PASSWORD}` và `MYSQL_DATABASE` tương ứng để tự động tạo database ngay lần đầu khởi chạy.
- **Healthcheck cấp DB:** Cấu hình `mysqladmin ping -h localhost -u root -p${DB_PASSWORD}` (`interval: 10s`, `retries: 10`, `start_period: 30s`) bảo đảm MySQL sẵn sàng nhận kết nối trước khi các ứng dụng Spring Boot khởi chạy.
- **Kết nối từ ứng dụng:** Mỗi service nhận chuỗi `SPRING_DATASOURCE_URL` trỏ đúng tên container DB (ví dụ `jdbc:mysql://billing-db:3306/billing_db?...&allowPublicKeyRetrieval=true`) thông qua biến môi trường, ghi đè cấu hình `localhost` trong `application.properties`.

---

### 5.5. Volume
Để dữ liệu không bị mất khi dừng, xóa hoặc tạo lại container (`docker compose down` / `docker compose up -d`), `docker-compose.yml` khai báo **8 Docker Named Volumes**:
- **7 volume cho MySQL** (`identity_db_data`, `property_db_data`, `tenant_db_data`, `contract_db_data`, `billing_db_data`, `notification_db_data`, `payment_db_data`) gắn vào thư mục `/var/lib/mysql` của từng container DB tương ứng.
- **1 volume cho RabbitMQ** (`rabbitmq_data`) gắn vào `/var/lib/rabbitmq` để lưu trữ cấu hình và hàng đợi bền vững.

---

### 5.6. Biến môi trường
Hệ thống tách biệt hoàn toàn thông tin cấu hình nhạy cảm khỏi mã nguồn thông qua cặp file `.env` và `.env.example`:
- **Bảo mật cấu hình:** File `.env` chứa thông tin mật khẩu/secret thực tế và được khai báo trong `.gitignore`, tuyệt đối không đưa lên Git hay báo cáo; chỉ lưu hành file mẫu **`.env.example`** để hướng dẫn cấu hình.
- **Các nhóm biến môi trường chính trong `.env.example`:**
  - `JWT_SECRET`: Khóa bí mật ký và xác thực JWT dùng chung cho `api-gateway` và các Resource Server.
  - `DB_USERNAME`, `DB_PASSWORD`: Tài khoản và mật khẩu kết nối 7 container MySQL.
  - `RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USERNAME`, `RABBITMQ_PASSWORD`: Thông số kết nối RabbitMQ.
  - `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_APP_PASSWORD`, `MAIL_FROM`, `APP_LOGIN_URL`: Cấu hình SMTP gửi email của `notification-service`.
  - `VNPAY_TMN_CODE`, `VNPAY_HASH_SECRET`, `VNPAY_PAY_URL`, `VNPAY_RETURN_URL`: Thông số tích hợp VNPay Sandbox của `payment-service`.
  - `APP_SEED_LANDLORD_USERNAME`, `APP_SEED_LANDLORD_PASSWORD`, `APP_SEED_LANDLORD_EMAIL`: Thông tin khởi tạo tài khoản Chủ trọ mặc định trong `identity-service`.

#### Nhận xét các vấn đề phát sinh khi triển khai Docker
- **Xung đột địa chỉ `localhost` khi chuyển từ local sang container:** Trong `application.properties` mặc định các service trỏ `localhost:3306` (MySQL) và `localhost:8761` (Eureka). Khi đưa vào Docker, mỗi container có loopback riêng nên bị lỗi `Connection refused` nếu không ghi đè bằng biến môi trường `SPRING_DATASOURCE_URL` (trỏ tới `*-db`) và `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` (`http://eureka-server:8761/eureka/`).
- **Lỗi `Public Key Retrieval is not allowed` trên MySQL 8.0:** Khi Spring Boot kết nối tới container `mysql:8.0` không dùng SSL (`useSSL=false`), driver MySQL từ chối xác thực nếu thiếu tham số `allowPublicKeyRetrieval=true` trong JDBC URL.
- **Tài nguyên và thời gian khởi động đồng loạt:** Chạy cùng lúc 17 container (7 MySQL + 9 JVM) tiêu tốn RAM đáng kể và MySQL mất 15–30s để khởi tạo lần đầu; nhờ cấu hình `start_period` và `depends_on: service_healthy`, các service tránh được tình trạng crash do kết nối DB quá sớm.

---

## PHẦN 6. VẬN HÀNH HỆ THỐNG

> **Phần bổ sung cho Bài kiểm tra số 2:** Ở Bài kiểm tra số 1 (TX1), hệ thống chưa có cơ chế giám sát sức khỏe dịch vụ, kiểm thử dừng/khởi động lại hay kiểm chứng bảo toàn dữ liệu. Sang Bài kiểm tra số 2, nhóm đã tích hợp **Spring Boot Actuator** cho toàn bộ 9 ứng dụng, thiết lập theo dõi log Docker và kiểm thử vận hành thực tế.

### 6.1. Actuator (Giám sát sức khỏe dịch vụ)
Toàn bộ **9 ứng dụng Spring Boot** (`eureka-server`, `api-gateway` và 7 dịch vụ nghiệp vụ) đều được tích hợp `spring-boot-starter-actuator`:
- **Cấu hình expose endpoint:** Trong `application.properties` / `application.yml` của từng dịch vụ:
  - `management.endpoints.web.exposure.include=health,info`
  - `management.endpoint.health.show-details=always` (hiển thị chi tiết trạng thái từng thành phần phụ thuộc như `db`, `rabbit`, `diskSpace`, `discoveryComposite`).
  - Riêng `notification-service` cấu hình thêm `management.health.mail.enabled=false` để tránh endpoint `/actuator/health` báo `DOWN` (HTTP `503`) khi chạy môi trường test chưa cấu hình tài khoản SMTP thật.
- **Mở quyền truy cập bảo mật (`SecurityConfig.java`):** Cho phép `permitAll()` đối với `/actuator/health` và `/actuator/info` trên 6 dịch vụ có Spring Security (`identity`, `property`, `tenant`, `contract`, `billing`, `payment`) để Docker healthcheck và công cụ giám sát truy cập không cần JWT.
- **Tích hợp Docker Healthcheck (`docker-compose.yml`):** Các container kiểm tra sức khỏe định kỳ thông qua `wget -q -O /dev/null http://localhost:<port>/actuator/health || exit 1`.

**Ví dụ kết quả gọi `GET http://localhost:8084/actuator/health` (`billing-service`):**
```json
{
  "status": "UP",
  "components": {
    "db": { "status": "UP", "details": { "database": "MySQL", "validationQuery": "isValid()" } },
    "discoveryComposite": { "status": "UP" },
    "diskSpace": { "status": "UP" },
    "rabbit": { "status": "UP" }
  }
}
```

> **[CHÈN ẢNH 6.1 TẠI ĐÂY]**
>
> *Hình 6.1. Kết quả gọi `GET {{billing_url}}/actuator/health` trên `billing-service` trả về HTTP `200 OK` cùng chi tiết trạng thái các thành phần.*
>
> **Giải thích nội dung và kết quả (Hình 6.1):**
> - Request `GET {{billing_url}}/actuator/health` trả về mã **`200 OK`** (`13 ms`), chứng tỏ endpoint Actuator của `billing-service` đã được mở quyền truy cập và hoạt động bình thường.
> - Trong phần `components`, kết quả hiển thị đầy đủ trạng thái chi tiết của các thành phần phụ thuộc:
>   - `db`: **`"status": "UP"`** với `"database": "MySQL"` và `"validationQuery": "isValid()"` — xác nhận kết nối tới container `billing-db` ổn định.
>   - `livenessState` và `ping`: đều ở trạng thái **`"UP"`** — chứng tỏ ứng dụng đang chạy khỏe mạnh.
>   - Các thành phần hạ tầng khác (`discoveryComposite`, `rabbit`, `diskSpace`, `readinessState`, `refreshScope`, `ssl`) đều được Spring Boot Actuator kiểm tra và tổng hợp trạng thái thành công.

---

### 6.2. Log (Theo dõi và đọc log dịch vụ)
Trong môi trường Docker Compose, nhóm sử dụng lệnh `docker compose logs` để giám sát hoạt động và truy vết lỗi của các dịch vụ theo thời gian thực:
- Theo dõi đồng thời log của nhiều dịch vụ:
  ```bash
  docker compose logs -f --tail=100 billing-service property-service
  ```
- **Các thông tin quan trọng quan sát được trên log:**
  1. **`billing-service`:** Log khởi tạo kết nối MySQL (`HikariPool-1 - Start completed`), kết nối RabbitMQ, đăng ký thành công lên Eureka (`DiscoveryClient_BILLING-SERVICE ... registration status: 204`) và log xử lý HTTP request / ngoại lệ khi gọi `property-service` bị lỗi (`503 Service Unavailable`).
  2. **`property-service`:** Log khởi động Tomcat tại cổng `8081`, đăng ký `PROPERTY-SERVICE` lên `eureka-server`, và log truy vấn Hibernate SQL (`show-sql=true`) khi nhận request từ `contract-service` hoặc `billing-service`.

> **[CHÈN ẢNH 6.2 TẠI ĐÂY]**
> - *Ảnh 6.2:* Log của ít nhất 2 dịch vụ (`billing-service` và `property-service` hoặc `contract-service`) hiển thị quá trình khởi động thành công, đăng ký Eureka và xử lý request / bắt lỗi tích hợp. *(Chú thích rõ các dòng log chính).*

---

### 6.3. Kiểm thử dừng / Khởi động lại dịch vụ và Phân tích sự cố

#### a) Bảng ca kiểm thử vận hành
| Mã TC | Kịch bản kiểm thử | Thao tác thực hiện | Kết quả quan sát được | Trạng thái |
| :--- | :--- | :--- | :--- | :--- |
| **OP-01** | Kiểm tra sức khỏe qua Actuator | Gọi `GET /actuator/health` tới `8888`, `8080`–`8086` | Tất cả dịch vụ trả `200 OK`, `"status": "UP"`, `db: UP`, `rabbit: UP` | Đạt |
| **OP-02** | Theo dõi và đọc log dịch vụ | Chạy `docker compose logs -f billing-service property-service` | Quan sát rõ log khởi động, đăng ký Eureka, SQL query và stacktrace/error log khi có sự cố | Đạt |
| **OP-03** | Dừng và khởi động lại một dịch vụ | Chạy `docker compose stop billing-service`, kiểm tra API → chạy `docker compose start billing-service` | Khi dừng: Gateway trả `503` cho route hóa đơn, các dịch vụ khác (`property`, `contract`, `identity`) vẫn hoạt động bình thường. Khi `start` lại: `/actuator/health` lên `UP` và phục hồi hoàn toàn | Đạt |
| **OP-04** | Kiểm tra bảo toàn dữ liệu sau restart | Tạo hóa đơn/phòng mới → `docker compose down` → `docker compose up -d` → `GET` kiểm tra lại | Dữ liệu mới tạo vẫn còn nguyên vẹn 100% trong MySQL | Đạt |

> **[CHÈN ẢNH 6.3a VÀ 6.3b TẠI ĐÂY]**
>
> *Hình 6.3a. Kết quả dừng dịch vụ `billing-service` bằng `docker compose stop billing-service` (trạng thái chuyển sang `Exited (137)`).*
>
> *Hình 6.3b. Kết quả khởi động lại `billing-service` bằng `docker compose start billing-service` (kiểm tra các dịch vụ phụ thuộc `billing-db`, `rabbitmq`, `eureka-server` đều `Healthy` trước khi `billing-service` chuyển sang `Started` / `Up (healthy)`).*
>
> **Giải thích nội dung và kết quả (Hình 6.3a & 6.3b):**
> - **Khi dừng dịch vụ (`Hình 6.3a`):** Lệnh `docker compose stop billing-service` dừng riêng container `billing-service` (trạng thái `Exited (137)`). Các dịch vụ khác trong hệ thống (`identity-service`, `property-service`, `contract-service`, `eureka-server`, `api-gateway`...) vẫn hoạt động bình thường, chứng tỏ kiến trúc Microservices cô lập lỗi tốt theo từng dịch vụ; chỉ các request liên quan tới hóa đơn qua Gateway tạm thời không phục vụ được (`503 Service Unavailable`).
> - **Khi khởi động lại (`Hình 6.3b`):** Lệnh `docker compose start billing-service` kiểm tra các dịch vụ phụ thuộc (`billing-db`, `rabbitmq`, `eureka-server`) đều ở trạng thái `Healthy`, sau đó khởi động lại `billing-service` thành công. Sau khoảng 20–30 giây, healthcheck `/actuator/health` đạt `UP` (`healthy`) và dịch vụ tự động đăng ký lại vào Eureka để tiếp tục phục vụ bình thường.

#### b) Phân tích tình huống sự cố
- **Tình huống sự cố:** Dịch vụ Provider (`property-service`) bị dừng đột ngột hoặc quá tải gây phản hồi chậm vượt ngưỡng timeout (> 3 giây) trong khi `billing-service` đang thực hiện nghiệp vụ lập hóa đơn.
  - **Nguyên nhân:** Container `property-service` bị tắt (`docker compose stop property-service`), gặp lỗi crash ứng dụng hoặc nghẽn xử lý (mô phỏng qua `?slow=true` delay 10s).
  - **Ảnh hưởng:** Các request cần gọi sang `property-service` (như `POST /api/v1/invoices` hoặc `POST /api/v1/contracts/checkin`) không thể lấy được giá phòng/trạng thái phòng. Tuy nhiên, nhờ kiến trúc Microservices tách biệt và cấu hình `readTimeout = 3s`, lỗi được cô lập: các dịch vụ khác (`identity-service`, `tenant-service` xem danh sách…) vẫn hoạt động bình thường, Consumer không bị treo thread hàng loạt.
  - **Phương án xử lý & khắc phục:**
    1. Consumer (`billing-service`, `contract-service`) bắt `ResourceAccessException` và trả ngay mã `503 Service Unavailable` kèm thông báo rõ ràng cho người dùng.
    2. Người vận hành kiểm tra trạng thái qua `/actuator/health` và `docker compose ps`, đọc log bằng `docker compose logs property-service` để xác định nguyên nhân gốc.
    3. Khởi động lại container (`docker compose start property-service` hoặc cấu hình `restart: unless-stopped`), chờ healthcheck `/actuator/health` đạt `UP` và Eureka cập nhật lại instance trước khi phục vụ bình thường.

---

### 6.4. Bảo toàn dữ liệu (Data Persistence)
Để chứng minh dữ liệu nghiệp vụ không bị mất mát khi dừng hoặc tạo lại container:
1. **Bước 1 (Tạo dữ liệu mới):** Thực hiện tạo mới một bản ghi (ví dụ tạo phòng mới qua `POST /api/v1/rooms` hoặc lập hóa đơn mới qua `POST /api/v1/invoices`) và xác nhận bản ghi đã được lưu bằng lệnh `GET`.
2. **Bước 2 (Khởi động lại toàn bộ container):** Chạy `docker compose down` (lưu ý không kèm cờ `-v` để giữ nguyên Named Volumes) sau đó chạy lại `docker compose up -d`.
3. **Bước 3 (Kiểm tra đối chiếu):** Chờ các container đạt trạng thái `healthy`, gọi lại API `GET /api/v1/rooms` hoặc `GET /api/v1/invoices` và kiểm tra trực tiếp dữ liệu: toàn bộ bản ghi tạo ở Bước 1 vẫn được giữ nguyên vẹn nhờ 7 MySQL Named Volumes (`*_db_data`).

> **[CHÈN ẢNH 6.4 TẠI ĐÂY]**
> - *Ảnh 6.4:* Minh chứng dữ liệu trước khi `docker compose down` và sau khi `docker compose up -d` vẫn giữ nguyên vẹn trên Postman / MySQL. *(Chú thích rõ ID bản ghi trước và sau khi khởi động lại).*

---

## PHẦN 7. ĐÁNH GIÁ VÀ KẾT LUẬN

### 7.1. Kết quả đạt được
Qua quá trình phân tích, thiết kế, tích hợp và triển khai cho Bài kiểm tra số 2, nhóm đã hoàn thiện hệ thống **Quản lý Nhà trọ (QLTro)** với các kết quả chính sau:
1. **Mở rộng và hoàn thiện kiến trúc Microservices:** Từ nền tảng 5 dịch vụ ở TX1, hệ thống đã được nâng cấp thành **9 ứng dụng Spring Boot** (`eureka-server`, `api-gateway` và 7 dịch vụ nghiệp vụ) tuân thủ nghiêm ngặt mô hình *Database-per-Service* với 7 cơ sở dữ liệu MySQL 8.0 độc lập.
2. **Tích hợp dịch vụ đồng bộ và bất đồng bộ ổn định:**
   - Triển khai thành công **Eureka Server** và **Spring Cloud Gateway**, chuyển toàn bộ giao tiếp liên dịch vụ sang `@LoadBalanced RestClient` sử dụng **Service ID** (không hardcode IP/port), tự động chuyển tiếp JWT Token và xử lý rõ ràng các tình huống lỗi tích hợp (`404 Not Found`, timeout 3s → `503 Service Unavailable`).
   - Bổ sung **RabbitMQ** để xử lý bất đồng bộ các sự kiện tạo tài khoản, hợp đồng và thanh toán, đồng thời tích hợp **VNPay Sandbox** (`payment-service`) và gửi email thông báo (`notification-service`).
3. **Container hóa và vận hành hoàn chỉnh:**
   - Đóng gói toàn bộ 9 ứng dụng bằng `Dockerfile` multi-stage và điều phối **17 containers** qua `docker-compose.yml` trong mạng `tro-network`, tách biệt cấu hình nhạy cảm qua `.env` / `.env.example` và lưu trữ dữ liệu bền vững bằng **8 Docker Named Volumes**.
   - Tích hợp **Spring Boot Actuator** (`/actuator/health`, `/actuator/info`) cho toàn bộ dịch vụ, theo dõi log qua Docker và kiểm thử thành công các kịch bản dừng/khởi động lại dịch vụ mà vẫn bảo toàn dữ liệu 100%.

---

### 7.2. Vấn đề còn tồn tại
Bên cạnh các kết quả đạt được, hệ thống vẫn còn một số hạn chế cần khắc phục trong thực tế vận hành:
1. **Chưa có Circuit Breaker cho giao tiếp đồng bộ:** Hiện tại các Consumer mới dừng ở mức cấu hình `readTimeout = 3s` và bắt lỗi trả về `503 Service Unavailable`, chưa tích hợp cơ chế ngắt mạch tự động (Circuit Breaker) hay Fallback khi một Provider bị lỗi liên tục.
2. **Giám sát và truy vết log còn phân tán:** Việc đọc log vẫn thực hiện thủ công qua `docker compose logs` trên từng container; chưa có công cụ gom log tập trung và truy vết phân tán (Distributed Tracing) cho một request đi qua nhiều Microservices.
3. **Chưa có quản lý cấu hình tập trung:** Các tham số cấu hình vẫn quản lý qua biến môi trường trong `.env` và `docker-compose.yml`, cần khởi động lại container khi thay đổi cấu hình.
4. **Chưa có cơ chế Rate Limiting tại API Gateway:** `api-gateway` hiện mới chỉ thực hiện định tuyến (`lb://SERVICE-ID`), chưa cấu hình giới hạn tần suất request (Rate Limit) theo IP hoặc tài khoản nên dễ bị quá tải nếu phát sinh lượng truy cập đột biến.
5. **Tiêu tốn tài nguyên phần cứng khi chạy cục bộ:** Việc triển khai đồng thời 17 containers (9 JVM + 7 MySQL + RabbitMQ) đòi hỏi lượng RAM lớn trên máy cá nhân khi build và vận hành.

---

### 7.3. Hướng cải tiến
Trong giai đoạn phát triển tiếp theo, nhóm định hướng nâng cấp hệ thống theo các hướng sau:
1. **Nâng cao khả năng chịu lỗi (Resilience):** Tích hợp **Resilience4j** (Circuit Breaker, Retry, Rate Limiter) cho `api-gateway` và các Consumer Service (`billing-service`, `contract-service`, `payment-service`) để hạn chế lỗi dây chuyền.
2. **Quan sát hệ thống tập trung (Observability):** Tích hợp **Prometheus + Grafana** thu thập metrics từ Spring Boot Actuator, kết hợp **Micrometer Tracing + Zipkin** để truy vết request liên dịch vụ và **Grafana Loki** để gom log tập trung.
3. **Quản lý cấu hình & Tự động hóa triển khai (CI/CD):** Bổ sung **Spring Cloud Config Server** để quản lý cấu hình tập trung, đồng thời xây dựng pipeline **CI/CD** (GitHub Actions) tự động kiểm thử, build Docker image và triển khai lên môi trường Cloud / Kubernetes.
