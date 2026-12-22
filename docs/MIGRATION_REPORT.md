# Báo cáo chuyển đổi SwiftletCare

Repository đích là [LamTuan0101/SwiftletCare-Software-Testing](https://github.com/LamTuan0101/SwiftletCare-Software-Testing). Nhánh làm việc `feature/testing-migration` được tạo từ `main` tại `0b7b49f`. Repository nguồn [ODIN13579/System-for-Swiftlet-Farming](https://github.com/ODIN13579/System-for-Swiftlet-Farming) được đọc tại `b2cd3f6639796ada4017860f1e74689f90e511fb`.

Quá trình nhập dùng `git archive` từ bản clone nguồn có sẵn ra thư mục tạm. SHA có trong lịch sử ref cục bộ `origin/main` của bản clone. Cây làm việc nguồn có thể ở phiên bản khác nên chỉ lấy nội dung từ đối tượng commit đã xác định. Chi tiết quyền phân phối ở [SOURCE_ATTRIBUTION.md](../SOURCE_ATTRIBUTION.md).

## Phạm vi và phụ thuộc

| Hướng xử lý | Thành phần | Thay đổi |
|---|---|---|
| Giữ | Auth, tài khoản và phân quyền | Giữ login, token version, logout, đổi mật khẩu, vô hiệu hóa và quyền theo nhà. `SecurityConfig` bỏ route công khai dành riêng cho AI. `AccountController` ghi audit tài khoản. |
| Giữ | House, Zone, thành viên và thiết bị | Giữ `ManagementController`, `HouseMembershipController`, JPA và Access. Kiểu thiết bị của schema mới là `SENSOR`. |
| Tinh giản | Cấu hình Zone | `ZoneConfigController` giữ validation, version, phát hiện ghi đồng thời và hysteresis. Khoảng lấy mẫu và heartbeat còn là trường cấu hình để giữ hợp đồng nhập liệu. Bỏ `syncStatus`, publish/ACK và bảng đồng bộ thiết bị. |
| Chuyển luồng | Telemetry và heartbeat | `SimulationController` chỉ bật demo/test. `TelemetryValidator` được gọi bởi `Ingestion`. Giữ lược đồ gốc cho mẫu đã lưu, khóa theo phạm vi, upsert và xử lý sau commit. WebSocket phát trạng thái thiết bị và mẫu mới. |
| Tinh giản | Alert Engine và workflow | `AlertRules` chứa các phép kiểm tra độc lập DB. PostgreSQL vẫn lưu trạng thái lỗi, chống trùng và ghi lịch sử. Alert Engine ghi log nếu bước đánh giá cảnh báo gặp lỗi sau khi mẫu đã commit. |
| Giữ và bổ sung | Thống kê | `StatisticsController` giữ min/max/avg, CSV, UTC+7 và phạm vi đọc. Có thêm nhóm cảnh báo theo loại và trạng thái trong khoảng thời gian. |
| Loại bỏ | MQTT, điều khiển, AI và camera | Không nhập `MqttGateway`, `TelemetryAckPublisher`, `DeviceConfigSync`, `ControlCommands`, `CountController`, `AiPredatorController`, `SnapshotCleanup`, `CameraHeartbeat` và `DailyEntryAudit`. Cảnh báo `MANUAL_OUT_OF_RANGE` phụ thuộc chế độ actuator, nên thuộc phần phần cứng đã bỏ. |
| Tinh giản | React | Giữ Login, Dashboard, Alerts, Devices, Houses, Zones, Configuration, Profile, Admin và Reports. Bỏ fan control, đếm chim, snapshot và API tương ứng. Giữ cấu hình Playwright để sinh viên tự viết kịch bản. |
| Phụ thuộc | Maven và npm | Giữ Java 21, Boot 4.0.8, PostgreSQL 17 và Flyway. Bỏ Paho. Thêm starter MVC test, Failsafe và JaCoCo 0.8.14. npm cập nhật lockfile trong phạm vi phiên bản tương thích qua `npm audit fix`. |

## Database

Flyway dùng `V1__testing_schema.sql` cho hai database mới. Dựa trên DDL gốc của `users`, `houses`, `house_memberships`, `zones`, `zone_configs`, `devices`, `telemetry`, `alerts`, `alert_histories` và `alert_sensor_faults`. Vai trò toàn cục và vai trò cấp nhà được lưu trong cột enum logic có CHECK như mã gốc. Index `telemetry_device_time`, tính duy nhất của cặp event/thiết bị và email không phân biệt hoa thường vẫn áp dụng. Thêm `audit_logs` ghi người thao tác, tài khoản đích, hành động và thời điểm.

Bỏ bảng AI/camera, snapshot, actuator, lệnh điều khiển và đồng bộ. PostgreSQL phát triển dùng volume riêng. DB test tên `swiftletcare_testing_test`, cổng 55433, dùng bộ nhớ tạm của container. Demo dùng các tài khoản và số đo giả lập với mật khẩu riêng ở môi trường cục bộ.

## Nhánh thực hành

Bắt đầu từ commit `2012a105` của `feature/testing-migration`. Nhánh thực hành giữ ứng dụng và môi trường, bỏ bộ kiểm thử tự động, các dòng ví dụ trong CSV và báo cáo kết quả cũ. Postman giữ yêu cầu mẫu và bước lấy JWT để chạy demo. Mọi kết quả cần được đo lại trên bài làm của sinh viên.
