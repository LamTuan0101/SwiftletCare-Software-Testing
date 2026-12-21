# Kết quả xác minh cục bộ

Ngày kiểm tra 21/12/2026 trên Windows 11. Công cụ đã chạy gồm Temurin Java 21.0.12.1, Maven 3.10.2, PostgreSQL 17.11 qua Docker Compose, Node 24.16.0 và Microsoft Edge cho Playwright.

## Mốc tham chiếu và xác minh giao diện

- Mốc nguồn ghi nhận 19/19 ca đạt khi chạy Maven trên bản trích xuất gốc với PostgreSQL 18.6 tạm và độc lập. Nhóm đã chạy gồm Alert Engine, Alert Workflow, Zone Configuration và Statistics Controller.
- Docker Compose xác thực cấu hình. Cả hai service PostgreSQL 17 dùng database riêng và đều báo Healthy.
- Backend demo khởi động trên loopback, trả UP qua Health và Readiness. Admin đọc tài khoản, Viewer đọc đúng một nhà và nhận HTTP 403 khi gửi số đo. Kịch bản Owner gửi ba mẫu tạo cảnh báo nhiệt độ cao cho Nhà yến Demo 2. API trả kết quả thống kê cảnh báo và CSV đúng cấu trúc.
- Playwright chạy 8 ca trên Edge. Một lượt kiểm tra Edge với backend thật cũng đăng nhập Owner, chọn Nhà yến Demo 2 và hiển thị cảnh báo nhiệt độ cao đã tạo.
- npm build và lint hoàn tất. Vite cảnh báo một bundle lớn hơn 500 kB. Oxlint còn cảnh báo về hooks React và hot reload. npm audit báo 0 vấn đề sau khi cập nhật lockfile.

- Khởi động lại demo giữ nguyên 3 tài khoản, 2 nhà và 6 mẫu seed. Profile mặc định trả HTTP 404 cho endpoint giả lập với JWT hợp lệ.

## Báo cáo tự động

`mvn -f backend/pom.xml clean compile`, `mvn -f backend/pom.xml test` và `mvn -f backend/pom.xml clean verify` đều trả BUILD SUCCESS ở lượt xác minh tương ứng.

| Suite | Tests run | Passed | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|---:|
| Surefire · Unit và MockMvc | 18 | 18 | 0 | 0 | 0 |
| Failsafe · Integration và regression | 49 | 49 | 0 | 0 | 0 |
| Playwright · Frontend | 8 | 8 | 0 | 0 | 0 |

Một lượt `verify` trước đó phát hiện ca regression vô hiệu hóa thiết bị còn gọi endpoint AI cũ. Ca đó được chuyển sang REST giả lập để giữ kiểm tra thiết bị bị chặn ghi và lịch sử vẫn đọc được. Lượt xác minh trên chạy cả ca đã sửa.

## JaCoCo sau clean verify

| Chỉ số | Covered | Missed | Coverage |
|---|---:|---:|---:|
| Instruction | 7230 | 894 | 89,00% |
| Branch | 494 | 198 | 71,39% |
| Line | 1216 | 146 | 89,28% |
| Complexity | 410 | 195 | 67,77% |
| Method | 239 | 18 | 93,00% |
| Class | 63 | 3 | 95,45% |

HTML ở `backend/target/site/jacoco/index.html` và XML ở `backend/target/site/jacoco/jacoco.xml`. Surefire và Failsafe ghi báo cáo XML tại `backend/target/surefire-reports/` và `backend/target/failsafe-reports/`. Báo cáo JaCoCo đo các test Maven, gồm cả integration. Tỷ lệ demo chạy ngoài Maven không được tính vào báo cáo.

Workflow GitHub Actions đã được cấu hình. Việc xác minh trực tiếp trên GitHub chờ quyền phân phối lại mã nguồn và một lần push được phép.
