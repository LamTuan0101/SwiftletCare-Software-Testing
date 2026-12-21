# Yêu cầu nghiệp vụ SwiftletCare

**Xác nhận** là yêu cầu của đề bài. **Suy ra** là hành vi đọc từ code và các ca regression của commit nguồn.

| ID | Trạng thái | Điều kiện có thể kiểm thử | Vị trí |
|---|---|---|---|
| FR-AUTH-01 | Xác nhận | Người dùng hoạt động đăng nhập bằng email và mật khẩu. API yêu cầu JWT hợp lệ. Có đổi mật khẩu, đăng xuất, vô hiệu hóa và cấp quyền. | `AuthController`, `AccountController`, `SecurityConfig` |
| FR-AUTH-02 | Suy ra | Backend kiểm tra `token_version`. Đổi mật khẩu, đăng xuất hoặc thay đổi trạng thái tài khoản làm JWT trước đó mất hiệu lực. Không thể vô hiệu hóa Admin cuối cùng. | `SecurityConfig`, `AccountController` |
| FR-AUTH-03 | Xác nhận | Ghi nhật ký tạo tài khoản, thay đổi trạng thái, đổi mật khẩu và đăng xuất trong giao dịch cập nhật. | `AccountController`, `audit_logs` |
| FR-HOUSE-01 | Xác nhận | Quản lý Nhà, Zone, thiết bị cảm biến và thành viên mà vẫn giữ lịch sử khi vô hiệu hóa. | `ManagementController`, `HouseMembershipController` |
| FR-HOUSE-02 | Suy ra | Global Admin quản lý mọi nhà. Quyền Viewer, Admin và Owner cấp nhà nằm trong `house_memberships`. Viewer có quyền đọc. Quyền ghi dành cho Owner và Admin theo phạm vi. | `Access` |
| FR-ZONE-01 | Xác nhận | Lưu ngưỡng nhiệt độ, độ ẩm, CO₂ và ánh sáng. Từ chối giá trị ngoài miền hoặc cặp ngưỡng sai thứ tự. | `ZoneConfigController` |
| FR-ZONE-02 | Suy ra | Bản cấu hình cũ trả HTTP 409. Gửi lại giá trị giống hệt giữ nguyên version. | `ZoneConfigController` |
| FR-TELEMETRY-01 | Xác nhận | Biên bao gồm −10–60 °C, 0–100 %, 0–5000 ppm, 0–100000 lux. Số hữu hạn. Bốn giá trị có mặt là `OK`, tất cả null là `ERROR`, còn lại là `PARTIAL_ERROR`. | `TelemetryValidator` |
| FR-TELEMETRY-02 | Suy ra | Timestamp được phép cũ và có thể đi trước thời điểm nhận tối đa 300 giây. Trùng cặp thiết bị và event ID cùng payload trả bản ghi cũ. Payload khác trả 409. | `Ingestion`, unique constraint của `telemetry` |
| FR-TELEMETRY-03 | Xác nhận | REST giả lập chỉ đăng ký trong profile `demo` hoặc `test`, yêu cầu quyền ghi trên thiết bị, suy ra nhà và zone từ mã thiết bị. | `SimulationController` |
| FR-ALERT-01 | Suy ra | Ba mẫu mới nhất theo thời gian nhận, cùng nguyên nhân vi phạm, sinh một `ENV_THRESHOLD`. Mức ưu tiên bắt đầu từ ẩm thấp, rồi đến nhiệt độ, CO₂ và ánh sáng. | `AlertEngine`, `AlertRules` |
| FR-ALERT-02 | Suy ra | Cảnh báo môi trường phục hồi khi mỗi thiết bị đang bật trong zone có ba mẫu khỏe. Ngưỡng nhiệt phục hồi có hysteresis. Sự kiện chẩn đoán từ endpoint cảm biến hoặc mất heartbeat tạo cảnh báo riêng. | `AlertEngine` |
| FR-ALERT-03 | Xác nhận | Cảnh báo có lịch sử. Owner/Admin có quyền xử lý theo phạm vi. Chuyển trạng thái xử lý theo `NEW → IN_PROGRESS → RESOLVED`. Thời điểm môi trường phục hồi được ghi riêng bằng `cleared_at`. | `AlertController` |
| FR-STAT-01 | Xác nhận | Xem số mẫu, trung bình, min và max của bốn loại dữ liệu theo giờ hoặc ngày, giờ Việt Nam. Dùng khoảng `[from,to)`. Xuất CSV cùng bộ lọc. | `StatisticsController` |
| FR-STAT-02 | Xác nhận | Đếm cảnh báo theo loại và trạng thái theo zone, với biên thời gian `[from,to)` và quyền đọc. | `GET /api/v1/reports/alerts` |
| NFR-01 | Xác nhận | `mvn test` dùng được khi không có DB. `mvn verify` dùng đúng PostgreSQL test, chạy test tích hợp và sinh JaCoCo HTML/XML. | `backend/pom.xml`, workflow Maven |
