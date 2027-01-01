# PTS-3 [S01-P3] – BÁO CÁO KIỂM THỬ MF02

## 1. Thông tin chung

| Hạng mục | Nội dung |
|---|---|
| Dự án | SwiftletCare |
| Sprint | PTS Sprint 1 |
| Jira Task | PTS-3 [S01-P3] Chuẩn bị dữ liệu và endpoint MF02 |
| Người thực hiện | Tuấn Phạm Văn |
| Module | MF02 – Ghi và đọc dữ liệu cảm biến |
| Requirement ID | FR-TELEMETRY-01 |
| Môi trường | Local |
| Backend | Spring Boot – localhost:8080 |
| Database | PostgreSQL |
| MQTT Broker | localhost:1883 |

## 2. Mục tiêu kiểm thử

Kiểm tra chức năng ghi và đọc dữ liệu cảm biến, bao gồm:

- Gửi dữ liệu cảm biến qua MQTT.
- Lấy dữ liệu cảm biến mới nhất bằng API GET.
- Kiểm tra ba trạng thái OK, PARTIAL_ERROR và ERROR.
- Kiểm tra xác thực JWT.
- Quan sát dữ liệu hiển thị trên Dashboard.

## 3. Phạm vi và dữ liệu kiểm thử

**Các endpoint liên quan:**

| Phương thức | Endpoint | Mục đích |
|---|---|---|
| POST | `/api/simulation/telemetry` | Gửi dữ liệu cảm biến mô phỏng |
| GET | `/api/v1/devices/{id}/telemetry/latest` | Lấy dữ liệu cảm biến mới nhất |

**Thông tin thiết bị:**

- Device Code: `ESP32-LOCAL`
- Device ID: `1`
- MQTT Topic: `swiftletcare/1/1/ESP32-LOCAL/telemetry`

**Các thông số cảm biến:**

| Thông số | Đơn vị | Phạm vi hợp lệ |
|---|---|---|
| Nhiệt độ | °C | -10 đến 60 |
| Độ ẩm | % | 0 đến 100 |
| CO2 | ppm | 0 đến 5000 |
| Ánh sáng | lux | 0 đến 100000 |

**Quy tắc trạng thái:**

- OK: Cả 4 thông số đều có dữ liệu.
- PARTIAL_ERROR: Có từ 1 đến 3 thông số có dữ liệu.
- ERROR: Cả 4 thông số đều null.

## 4. Kết quả kiểm thử

Đã thực hiện 7 test case theo file `PTS-3_MF02.csv`.

| Trạng thái | Số lượng |
|---|---:|
| Pass | 6 |
| Fail | 0 |
| Blocked | 1 |
| Not Run | 0 |
| **Tổng cộng** | **7** |

Các kết quả chính:

- API GET latest trả về HTTP 200 khi có JWT hợp lệ.
- API từ chối request không có JWT bằng HTTP 401.
- Dữ liệu OK được ghi nhận và đọc lại chính xác.
- Dữ liệu PARTIAL_ERROR được lưu với Record ID 667.
- Dữ liệu ERROR được lưu với Record ID 668.
- Dashboard hiển thị 24°C, 40%, 400 ppm và 1001 lux.

## 5. Vấn đề phát hiện

**MF02-ISSUE-01 – POST simulation trả về HTTP 404**

- Endpoint: `POST /api/simulation/telemetry`
- Môi trường: Local profile.
- Kết quả thực tế: HTTP 404 Not Found.
- Trạng thái kiểm thử: Blocked.

Cần kiểm tra cấu hình profile và xác minh endpoint trong demo/test profile. Chưa đủ cơ sở kết luận endpoint lỗi trên tất cả môi trường.

Ngoài ra, log MQTT ghi nhận `sessions=0`, do đó chưa xác nhận được client WebSocket đã nhận sự kiện.

## 6. Minh chứng kiểm thử

Lưu ảnh tại thư mục:

`testing/evidence/PTS-3-MF02/`

Các minh chứng cần bổ sung:

1. Kết quả GET latest.
2. Kết quả request không có JWT.
3. Dữ liệu trạng thái OK.
4. Dữ liệu trạng thái PARTIAL_ERROR.
5. Dữ liệu trạng thái ERROR.
6. Kết quả POST HTTP 404.
7. Giao diện Dashboard.

Che JWT và thông tin đăng nhập trước khi đưa ảnh vào báo cáo.

## 7. Kết luận

Module MF02 đã kiểm thử được các chức năng ghi nhận và đọc dữ liệu cảm biến với ba trạng thái OK, PARTIAL_ERROR và ERROR. API GET và xác thực JWT hoạt động đúng theo kết quả kiểm thử.

Hiện có 6 test case Pass và 1 test case Blocked. Cần xác minh endpoint POST trong demo/test profile và hoàn thiện minh chứng trước khi kết thúc nhiệm vụ.

## 8. Thông tin bàn giao

| Hạng mục | Nội dung |
|---|---|
| Branch | `feature/PTS-3-telemetry` |
| Commit | Chờ thực hiện |
| Git SHA | Chờ cập nhật sau khi commit |
| Pull Request | Chờ tạo sau khi push branch |
| P2 Review | Chờ P2 review sau khi tạo PR |
| Build Version | Chưa xác định – chờ xác nhận phiên bản backend được kiểm thử |

## 4.1. Cách tạo dữ liệu kiểm thử

- `event_id`: tạo bằng Python `uuid.uuid4()` để bảo đảm mỗi sự kiện có mã định danh riêng.
- `timestamp`: tạo bằng `datetime.now(timezone.utc).isoformat()` theo múi giờ UTC.
- Device Code `ESP32-LOCAL` được ánh xạ tới Device ID `1`.
- Dữ liệu được gửi qua MQTT topic `swiftletcare/1/1/ESP32-LOCAL/telemetry`.

## 4.2. Đối chiếu SRS và bàn giao

- Requirement đối chiếu: `FR-TELEMETRY-01`.
- Trạng thái đối chiếu SRS: Chưa hoàn tất đối chiếu toàn bộ tài liệu SRS; cần P2/P1 xác nhận trước khi kết luận có hoặc không thay đổi yêu cầu.
- Bàn giao P1: Chờ gửi kết quả kiểm thử và vấn đề POST simulation HTTP 404 để xác minh demo/test profile.
- WebSocket: Chưa xác nhận client nhận sự kiện do log ghi nhận `sessions=0`.
- Build Version: Chưa xác định, cần xác nhận phiên bản backend thực tế đã kiểm thử.
