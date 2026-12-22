# SwiftletCare · Thực hành từ đầu

Nhánh này bắt đầu với **0 ca kiểm thử tự động**. Ứng dụng, dữ liệu demo và các công cụ kiểm thử vẫn được giữ. Hãy tự viết ca kiểm thử theo [yêu cầu](docs/requirements/REQUIREMENTS.md). Khi chưa có test, build thành công chỉ xác nhận quá trình build hoàn tất.

**Đề tài** — Kiểm chứng và kiểm thử hệ thống quản lý, giám sát môi trường nhà yến sử dụng Java Spring Boot.

Dự án dùng lại mã SwiftletCare để thực hành kiểm chứng tĩnh, xác nhận nghiệp vụ, kiểm thử hộp đen và hộp trắng, unit test, tích hợp, REST API, regression và độ bao phủ. Luồng chính là gửi số đo giả lập, theo dõi cảnh báo từ ba mẫu liên tiếp, xử lý cảnh báo và đối chiếu thống kê.

Java 21, Spring Boot 4.0.8, Spring MVC, Security/JWT, Validation, JPA, JdbcTemplate, Flyway và PostgreSQL 17. Giao diện React, TypeScript và Vite dùng REST và WebSocket. Kiểm thử dùng JUnit, Mockito, AssertJ, MockMvc, Surefire, Failsafe, JaCoCo và Playwright. Xem [kiến trúc](docs/diagrams/ARCHITECTURE.md) và [yêu cầu đã đối chiếu với mã](docs/requirements/REQUIREMENTS.md).

Bản học tập giữ tài khoản, phân quyền theo nhà, quản lý nhà và khu vực, dữ liệu thiết bị, cấu hình ngưỡng, telemetry, Alert Engine và báo cáo môi trường CSV. Hệ thống đã bỏ AI/Python, camera, ảnh và video, firmware, MQTT, cấu hình qua ACK và điều khiển phần cứng.

## Cài đặt trên Windows 11

Cài JDK 21, Maven 3.9 trở lên, Docker Desktop ở chế độ Linux containers và Node.js 24 LTS. Đặt `JAVA_HOME` về thư mục JDK, đưa `%JAVA_HOME%\bin` và thư mục `bin` của Maven vào `PATH`. Mở PowerShell mới rồi kiểm tra.

```powershell
java -version
mvn -version
docker version
node --version
npm.cmd --version
code .
```

Trong VS Code, mở thư mục gốc, cài **Extension Pack for Java** và chọn JDK 21 qua **Java: Configure Java Runtime**. Mở terminal PowerShell tích hợp. Các lệnh bên dưới chạy từ thư mục gốc.

## Chạy demo

Lần đầu, tạo `.env` từ `.env.example`, đặt hai mật khẩu PostgreSQL và ba mật khẩu demo riêng, rồi khởi động service. Chọn mật khẩu demo dài ít nhất 12 ký tự và dùng mật khẩu không có dấu cách để tiện đọc lại bằng PowerShell.

```powershell
if (!(Test-Path .env)) { Copy-Item .env.example .env }
code .env
docker compose config --quiet
docker compose up -d --wait postgres
$local = Get-Content .env -Raw | ConvertFrom-StringData
$env:DB_URL = "jdbc:postgresql://127.0.0.1:$($local.POSTGRES_PORT)/swiftletcare_testing"
$env:DB_PASSWORD = $local.POSTGRES_PASSWORD
$env:JWT_SECRET = [guid]::NewGuid().ToString('N') + [guid]::NewGuid().ToString('N')
$env:DEMO_ADMIN_PASSWORD = $local.DEMO_ADMIN_PASSWORD
$env:DEMO_OWNER_PASSWORD = $local.DEMO_OWNER_PASSWORD
$env:DEMO_VIEWER_PASSWORD = $local.DEMO_VIEWER_PASSWORD
mvn -f backend/pom.xml '-Dspring-boot.run.profiles=demo' spring-boot:run
```

Lưu riêng các mật khẩu demo đã tạo ở lần khởi tạo đầu để đăng nhập lại sau khi khởi động lại. Profile `demo` chỉ gieo tài khoản khi database chưa có Admin demo. Các tài khoản là `admin@demo.test`, `owner@demo.test`, `viewer@demo.test`. Viewer có quyền đọc Nhà yến Demo 1, Owner quản lý cả hai nhà.

Trong terminal khác, kiểm tra Backend và chạy Frontend.

```powershell
Invoke-RestMethod http://localhost:8080/actuator/health
Set-Location frontend
npm.cmd ci
npm.cmd run dev
```

Mở [http://localhost:5173](http://localhost:5173). Để mở ở phiên PowerShell khác, đặt `DEMO_OWNER_PASSWORD` bằng mật khẩu Owner đã sử dụng, rồi chạy kịch bản từ thư mục gốc.

```powershell
$local = Get-Content .env -Raw | ConvertFrom-StringData
$env:DEMO_OWNER_PASSWORD = $local.DEMO_OWNER_PASSWORD
& .\testing\test-data\Invoke-Demo.ps1
```

Kịch bản gửi ba mẫu nóng cho `SIM-002` qua `POST /api/simulation/telemetry` rồi đọc cảnh báo. Trong giao diện, chọn Nhà yến Demo 2 và mở Cảnh báo. Dùng Postman để kiểm tra gửi lại cùng event ID hoặc gửi heartbeat và lỗi cảm biến qua hai endpoint còn lại. Hãy dùng [dữ liệu thực hành](testing/test-data/README.md) và [collection Postman](testing/postman/SwiftletCare-Demo.postman_collection.json).

Để chạy Backend bình thường với DB phát triển, thiết lập `DB_URL`, `DB_PASSWORD` và `JWT_SECRET` như trên rồi bỏ tham số profile trong lệnh Spring Boot. Endpoint giả lập chỉ đăng ký trong profile `demo` hoặc `test`.

## Chạy kiểm thử

```powershell
# Unit test và MockMvc độc lập với database
mvn -f backend/pom.xml test


# Integration, regression và JaCoCo
docker compose up -d --wait postgres-test
$local = Get-Content .env -Raw | ConvertFrom-StringData
$env:TEST_DB_PORT = $local.POSTGRES_TEST_PORT
$env:TEST_DB_PASSWORD = $local.POSTGRES_TEST_PASSWORD
mvn -f backend/pom.xml clean verify


# Frontend, trong thư mục frontend
npm.cmd run build
npm.cmd run lint
$env:PLAYWRIGHT_CHANNEL = 'msedge'
# Chỉ chạy sau khi tự tạo frontend/tests/*.spec.ts
npm.cmd test
```

Failsafe chạy toàn bộ `*IntegrationTest` ở phase `verify`. Profile `test` cố định DB là `swiftletcare_testing_test` trên loopback. DB test dùng `tmpfs` và được tạo mới khi container khởi động lại. Surefire và Failsafe ghi báo cáo tại `backend/target/surefire-reports` và `backend/target/failsafe-reports`.

Khi đã chạy ít nhất một test có dữ liệu JaCoCo, mở báo cáo sau `verify`. Nếu chưa có test, báo cáo có thể chưa được tạo.

```powershell
Invoke-Item .\backend\target\site\jacoco\index.html
```

Báo cáo XML nằm ở `backend/target/site/jacoco/jacoco.xml`. Có số liệu Instruction, Line, Branch, Method và Complexity. CI khởi tạo PostgreSQL 17 và lưu báo cáo làm artifact.

## Tài liệu thực hành

- [Kế hoạch kiểm thử](testing/test-plan/TEST_PLAN.md) và [mẫu test case](testing/test-cases/TEST_CASE_TEMPLATE.csv).
- [Hướng dẫn viết kiểm thử](docs/testing-guide/HOW_TO_WRITE_TEST.md) và [bài tập tự thực hiện](docs/testing-guide/PRACTICE_TASKS.md).
- [Báo cáo chuyển đổi](docs/MIGRATION_REPORT.md), [nguồn gốc mã](SOURCE_ATTRIBUTION.md).
