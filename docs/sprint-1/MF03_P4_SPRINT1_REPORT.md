# PTS Sprint 1 — MF03: Tạo và xử lý cảnh báo

- **Phụ trách:** P4
- **Rà soát:** P3
- **Yêu cầu:** FR-ALERT-01, FR-ALERT-02, FR-ALERT-03
- **Dự án:** SwiftletCare – Software Testing
- **Trạng thái thực thi trong gói bàn giao này:** Chưa chạy tích hợp với database/demo runtime; các test case được để `Not Run`. Không coi việc đọc source là kết quả Pass.

## 1. Phạm vi và hiện trạng source

| Thành phần | Vị trí | Kết quả rà soát tĩnh |
|---|---|---|
| Liệt kê cảnh báo | `backend/src/main/java/com/swiftletcare/alert/AlertController.java` | Đã có `GET /api/v1/alerts`; `houseId` là query parameter bắt buộc, hỗ trợ `zoneId`, `status`, `level`, `page`, `size`. |
| Cập nhật trạng thái | `AlertController.java` | Đã có `PATCH /api/v1/alerts/{id}/status`, body gồm `status`, `note`; chỉ cho phép NEW → IN_PROGRESS → RESOLVED. |
| Lịch sử | `AlertController.java` | Đã có `GET /api/v1/alerts/{id}/history`; sắp xếp tăng dần theo thời gian và ID. |
| Sinh/phục hồi Alert | `AlertEngine.java`, `AlertRules.java` | Đã có đánh giá 3 mẫu gần nhất, chống trùng, phục hồi theo điều kiện sức khỏe. |
| UI | `frontend/src/pages/Alerts.tsx` | Đã có danh sách, chi tiết, tải lịch sử và nút tiếp nhận/đánh dấu đã xử lý. |
| Postman | `testing/postman/SwiftletCare-Demo.postman_collection.json` | Đã bổ sung folder MF03 gồm lấy danh sách/capture alertId, hai PATCH và GET history. |

## 2. Sơ đồ luồng

```mermaid
flowchart TD
 A[MF02 telemetry event] --> B[Ingestion.store]
 B --> C[AlertEngine.telemetry]
 C --> D[Load 3 newest samples by received_at]
 D --> E{3 samples have same violation?}
 E -- No --> F[No new ENV_THRESHOLD alert]
 E -- Yes --> G[Create or deduplicate Alert NEW]
 G --> H[GET /api/v1/alerts?houseId=...]
 H --> I[PATCH NEW to IN_PROGRESS]
 I --> J[PATCH IN_PROGRESS to RESOLVED]
 J --> K[GET /api/v1/alerts/{id}/history]
 C --> L{All enabled sensors have 3 healthy samples?}
 L -- Yes --> M[Set cleared_at; keep status independent]
 L -- No --> N[Keep environment condition uncleared]
```

## 3. Zone demo và dữ liệu MF02

`DemoData.java` tạo hai nhà demo, mỗi nhà có một Zone tên `Khu cảm biến` và một thiết bị: `SIM-001` / `SIM-002`. Zone config được seed như sau:

| Thuộc tính | Giá trị thực trong DemoData |
|---|---:|
| humidity_on | 65 |
| humidity_off | 70 |
| temp_min | 24 °C |
| temp_max | 32 °C |
| temp_hysteresis | 1 °C |
| co2_max | 1000 ppm |
| light_max | 400 lux |
| co2_min, light_min | null (không cấu hình) |

Ba mẫu được tạo qua `Ingestion.store` với event ID riêng `DEMO-0`, `DEMO-1`, `DEMO-2` cho từng thiết bị. Mỗi thiết bị có bộ event ID riêng; unique constraint trong DB là `(device_id,event_id)`.

| Thiết bị | Nhiệt độ | Độ ẩm | CO₂ | Lux | Kỳ vọng theo code hiện tại |
|---|---:|---:|---:|---:|---|
| SIM-001 / Nhà yến Demo 1 | 38 °C | 75% | 500 | 100 | Ba mẫu mới nhất cùng HIGH_TEMPERATURE → sinh ENV_THRESHOLD mức WARNING. |
| SIM-002 / Nhà yến Demo 2 | 28 °C | 75% | 500 | 100 | Không vi phạm cấu hình → không sinh ENV_THRESHOLD. |

**Lưu ý:** `houseId`, `zoneId`, `deviceId` dạng số và `alertId` được sinh theo database; không hardcode các ID này trong báo cáo/Postman. Lấy `houseId` qua GET Houses và `alertId` qua GET Alerts. Dùng Nhà yến Demo 1 (SIM-001) để kiểm thử lifecycle cảnh báo môi trường.

## 4. Quy tắc đã xác nhận / suy ra / cần xác nhận

### 4.1. Có trong SRS và được xác nhận
- FR-ALERT-03: Alert có lịch sử; Owner/Admin xử lý trong phạm vi quyền; luồng trạng thái NEW → IN_PROGRESS → RESOLVED.
- Thời điểm phục hồi môi trường được lưu riêng bằng `cleared_at`, không đồng nghĩa với trạng thái RESOLVED.

### 4.2. SRS đánh dấu “Suy ra” từ code
- FR-ALERT-01: Ba mẫu mới nhất theo `received_at` của cùng thiết bị, cùng nguyên nhân vi phạm, sinh một `ENV_THRESHOLD`. Ưu tiên kiểm tra: độ ẩm thấp, nhiệt độ, CO₂, ánh sáng.
- FR-ALERT-02: Cảnh báo môi trường được clear khi mỗi thiết bị SENSOR đang bật trong Zone có đủ ba mẫu khỏe gần nhất. Ngưỡng nhiệt độ có hysteresis.
- Alert Engine chống tạo trùng theo Zone + type trong cửa sổ dedup cấu hình.

### 4.3. Cần nhóm xác nhận trước khi chốt nghiệp vụ
- Ba mẫu phải là ba mẫu liên tiếp theo thời gian nhận hay ba mẫu cuối cùng; code hiện tại dùng ba mẫu gần nhất theo `received_at`.
- Khi nhiều loại cảm biến cùng vi phạm, thứ tự ưu tiên trong `AlertRules.violation` có đúng SRS nghiệp vụ không.
- Có yêu cầu gắn từng `event_id` vào Alert/History hay không; schema Alert hiện không có cột event_id.
- Quy tắc dedup 300000 ms có đúng yêu cầu nhóm không (mặc định trong `application.yml`).
- Vai trò Viewer chỉ đọc; Owner/Admin có quyền PATCH theo Access. Xác nhận tài khoản demo và vai trò cần dùng cho buổi test.

## 5. Điều kiện phục hồi riêng theo code hiện tại

Đối với `ENV_THRESHOLD`, hàm `healthy()` kiểm tra từng mẫu theo cấu hình Zone. Với cấu hình demo hiện tại, một mẫu được xem là khỏe khi:
- Độ ẩm ≥ 70% (dùng `humidity_off`, không phải `humidity_on=65`).
- Nhiệt độ nằm trong khoảng 25–31 °C (24+1 đến 32−1).
- CO₂ ≤ 1000 ppm.
- Ánh sáng ≤ 400 lux.
- Các giá trị cảm biến được cấu hình không bị null.

Ngoài ra, `zoneHealthy()` yêu cầu **mọi thiết bị SENSOR đang bật trong Zone** có đủ ba mẫu gần nhất và cả ba mẫu đều khỏe. Khi đạt, engine đặt `cleared_at`; engine không tự chuyển status sang RESOLVED. Người dùng vẫn xử lý status theo PATCH.

Đối với `SENSOR_FAULT`, code yêu cầu ba mẫu OK mới hơn thời điểm lỗi để xóa bản ghi fault. `DEVICE_OFFLINE` được clear khi không còn thiết bị bật nào quá hạn heartbeat. Đây là các loại cảnh báo riêng, không gộp với ENV_THRESHOLD.

## 6. Postman — thứ tự chạy

1. Import `testing/postman/SwiftletCare-Demo.postman_collection.json`.
2. Điền `ownerPassword` bằng mật khẩu demo do nhóm thiết lập; không commit mật khẩu/JWT.
3. Chạy `Login` để collection tự lưu `jwt`.
4. Chạy `Houses`, lấy `houseId` của Nhà yến Demo 1 (nếu request chưa tự lưu, nhập ID trả về vào biến `houseId`).
5. Chạy `MF03 - Get Alerts (capture alertId)`. API yêu cầu query `houseId`; request tự lưu Alert ID ưu tiên type `ENV_THRESHOLD`, status NEW.
6. Chạy `MF03 - PATCH NEW to IN_PROGRESS`.
7. Chạy `MF03 - PATCH IN_PROGRESS to RESOLVED`.
8. Chạy `MF03 - GET Alert History`; xác nhận có bản ghi tạo NEW, NEW → IN_PROGRESS và IN_PROGRESS → RESOLVED.

Request PATCH cần tài khoản có quyền WRITE trong nhà/Zone. Viewer chỉ dùng để kiểm tra quyền đọc và bị từ chối khi PATCH. Không gửi token/mật khẩu vào ảnh minh chứng.

## 7. Test case và kết quả

Chi tiết nằm trong `testing/test-cases/MF03_SPRINT1_TEST_CASES.csv`. Tất cả trạng thái khởi tạo là `Not Run` vì chưa thực thi backend + PostgreSQL + Postman/Browser trong phiên làm việc này. Điền Input thực dùng, Output thực tế, kết luận, Bug và minh chứng sau khi chạy.

## 8. Build / Git / bàn giao

- Build Version: **Chưa xác minh**.
- Build SHA: **Chưa tạo**.
- Build URL/log: **Chưa có**.
- GitHub commit link: **Chưa push**.
- P3 review: **Rà soát tĩnh source đã thực hiện; chưa có xác nhận của người phụ trách P3**.

Không chuyển Jira sang Done cho đến khi nhóm chạy build/test thực tế, ghi SHA và link build/log, bổ sung minh chứng, và P3 xác nhận kết quả rà soát SRS.
