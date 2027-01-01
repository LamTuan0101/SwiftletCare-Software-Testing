# PTS-2 — Hồ sơ kiểm thử MF01



## 1. Thông tin chung



- Task: PTS-2 [S01-P2]

- Phụ trách: P2

- Module: MF01 — Đăng nhập và phân quyền

- Requirements: FR-AUTH-01, FR-HOUSE-02

- API chính: `POST /api/v1/auth/login`, `GET /api/v1/houses`

- API kiểm tra quyền bổ sung: `GET /api/v1/houses/1/zones`, `PATCH /api/v1/houses/1/members/1`, `PATCH /api/v1/zones/1`

- Giao diện tham chiếu: `Login.tsx`

- Nhánh Git: `feature/PTS-2-postman-mf01`



## 2. Tài liệu tham chiếu



- `docs/requirements/REQUIREMENTS.md`

- `testing/postman/SwiftletCare-Demo.postman_collection.json`

- `testing/test-data/README.md`



Trạng thái yêu cầu:



- FR-AUTH-01: Đã xác nhận theo tài liệu yêu cầu.

- FR-HOUSE-02: Phạm vi quyền được đối chiếu với mã nguồn và dữ liệu demo; vẫn cần P1 xác nhận chính thức trong SRS.



## 3. Phạm vi kiểm thử



Kiểm tra các nội dung:



1. Đăng nhập bằng tài khoản Owner và Viewer.

2. Truy cập danh sách Houses theo vai trò.

3. Từ chối truy cập khi thiếu JWT hoặc JWT hết hạn.

4. Kiểm tra quyền đọc Zones của Viewer.

5. Kiểm tra Viewer không được thực hiện thao tác yêu cầu quyền Owner.

6. Kiểm tra quyền WRITE của Viewer và Owner trên Zone.



Không xem các kết quả này là bằng chứng đã kiểm thử toàn bộ chức năng MF01 hoặc toàn bộ hệ thống.



## 4. Ma trận vai trò và phạm vi



|Vai trò|Nhà yến Demo 1|Nhà yến Demo 2|
|-|-|-|
|Owner|Đọc và ghi|Đọc và ghi|
|Viewer|Chỉ đọc|Ngoài phạm vi theo tài liệu demo|
|Admin|Theo quyền quản trị toàn cục trong mã nguồn|Theo quyền quản trị toàn cục trong mã nguồn|



Nguồn đối chiếu:



- `testing/test-data/README.md`: Owner có quyền ghi ở cả hai nhà; Viewer chỉ đọc Nhà yến Demo 1.

- `backend/src/main/java/com/swiftletcare/security/Access.java`: READ áp dụng cho OWNER, ADMIN, VIEWER; WRITE áp dụng cho OWNER, ADMIN; OWNER chỉ áp dụng cho OWNER. Global ADMIN có phạm vi toàn cục theo logic trong mã nguồn.



Lưu ý: Quyền Admin được xác định qua rà soát mã nguồn, chưa có kết quả kiểm thử API Admin trong hồ sơ này.



## 5. Kết quả kiểm thử



Tổng số test case: 10.



- Pass: 10.

- Fail: 0.

- Not Run: 0.



|Test Case|Nội dung|Kết quả|
|-|-|-|
|PTS-2-TC01|Rà soát danh mục request Postman|Pass|
|PTS-2-TC02|Owner đăng nhập thành công|Pass|
|PTS-2-TC03|Owner xem danh sách Houses|Pass|
|PTS-2-TC04|Viewer đăng nhập thành công|Pass|
|PTS-2-TC05|Viewer chỉ xem Nhà Demo 1|Pass|
|PTS-2-TC06|Truy cập không có JWT|Pass|
|PTS-2-TC07|Truy cập bằng JWT hết hạn|Pass|
|PTS-2-TC08|Viewer không được đổi vai trò thành viên|Pass|
|PTS-2-TC09|Viewer không được cập nhật Zone|Pass|
|PTS-2-TC10|Owner được phép cập nhật Zone|Pass|



### 5.1. Chi tiết kết quả quan sát



**TC01 — Rà soát collection**



- Tìm thấy các request: Health, Login, Generate telemetry, Heartbeat, Sensor fault, Houses, Alerts.

- Tìm thấy Login và Houses.

- Đây là kiểm tra tên request, không phải kiểm thử thực thi API.



**TC02 — Owner Login**



- HTTP 200.

- `expiresIn`: 900.

- `tokenType`: Bearer.



**TC03 — Owner GET Houses**



- HTTP 200.

- `totalElements`: 2.

- Trả về Nhà yến Demo 1 và Nhà yến Demo 2.



**TC04 — Viewer Login**



- HTTP 200.

- `expiresIn`: 900.

- `tokenType`: Bearer.



**TC05 — Viewer GET Houses**



- HTTP 200.

- `totalElements`: 1.

- Chỉ trả về Nhà yến Demo 1.



**TC06 — Không có JWT**



- HTTP 401.

- Thông báo: `Valid JWT required`.



**TC07 — JWT hết hạn**



- HTTP 401 sau khi JWT hết thời hạn 900 giây.



**TC08 — Viewer PATCH Membership**



- Endpoint: `PATCH /api/v1/houses/1/members/1`.

- HTTP 403.

- Code: `ACCESS_DENIED`.

- Message: `No active house membership`.

- Kết luận: Viewer bị từ chối thao tác yêu cầu quyền Owner. Không suy diễn nội dung thông báo lỗi thành việc Viewer không có membership.



**TC09 — Viewer PATCH Zone**



- Endpoint: `PATCH /api/v1/zones/1`.

- Body: `{}`.

- HTTP 403.

- Code: `ACCESS_DENIED`.

- Message: `No active house membership`.

- Kết luận: Viewer đọc được danh sách Zones nhưng không được phép thực hiện thao tác WRITE trên Zone.



**TC10 — Owner PATCH Zone**



- Endpoint: `PATCH /api/v1/zones/1`.

- Body: `{}`.

- HTTP 200.

- Zone trả về có ID 1, tên `Khu cảm biến`, thuộc House ID 1.

- Kết luận: Owner được phép đi qua kiểm tra quyền WRITE của endpoint.

- Body rỗng nên không chủ đích thay đổi dữ liệu Zone.



## 6. Rà soát mã nguồn phân quyền



File đã rà soát:



`backend/src/main/java/com/swiftletcare/security/Access.java`



Kết quả:



- READ: OWNER, ADMIN, VIEWER.

- WRITE: OWNER, ADMIN.

- OWNER: chỉ OWNER.

- Global ADMIN có quyền truy cập phạm vi toàn cục theo logic trong mã nguồn.



File đã rà soát:



`backend/src/main/java/com/swiftletcare/management/HouseMembershipController.java`



- Endpoint cập nhật vai trò thành viên yêu cầu quyền Owner.

- Có kiểm tra bổ sung để bảo vệ thao tác thay đổi vai trò.



Đây là kết quả kiểm tra mã nguồn, không thay thế kiểm thử API cho mọi vai trò và mọi endpoint.



## 7. Rà soát Postman collection



File đầu vào:



`testing/postman/SwiftletCare-Demo.postman_collection.json`



Các request tìm thấy:



1. Health

2. Login

3. Generate telemetry

4. Heartbeat

5. Sensor fault

6. Houses

7. Alerts



## 8. Bằng chứng biên dịch backend



- Commit tại thời điểm biên dịch: `abb525d`.

- JDK: 24.0.1.

- Java release: 21.

- Số file Java biên dịch: 37.

- Kết quả: BUILD SUCCESS.

- Thời gian: 8.132 giây.

- Thời điểm: 2026-12-25 02:01:59 +07:00.



Đây là bằng chứng biên dịch backend, không phải bằng chứng thực thi kiểm thử MF01.



## 9. Minh chứng kiểm thử



Nguồn kết quả: Response thực tế được quan sát trong Postman và báo cáo trong quá trình kiểm thử.



Không đưa JWT, mật khẩu hoặc thông tin xác thực vào tài liệu bàn giao.



## 10. Bug và giới hạn



- Chưa ghi nhận sai lệch trong 10 test case đã thực hiện.

- Chưa kiểm thử API Admin bằng tài khoản thực tế.

- Chưa kiểm tra đầy đủ quyền Owner/Viewer trên tất cả endpoint.

- Chưa kiểm thử toàn bộ chức năng MF01.

- FR-HOUSE-02 vẫn cần P1 xác nhận chính thức.

- Chưa có xác nhận cuối cùng của P1.

- Chưa có xác nhận phân chia request MF02–MF04 từ P3–P5.

- Chưa đính kèm ảnh minh chứng Postman đã che thông tin nhạy cảm.



## 11. Checklist bàn giao

- [x] Rà soát Login và Houses trong collection.
- [x] Kiểm tra Owner đăng nhập.
- [x] Kiểm tra Viewer đăng nhập.
- [x] Kiểm tra quyền xem Houses.
- [x] Kiểm tra JWT thiếu và hết hạn.
- [x] Kiểm tra Viewer bị từ chối thao tác Owner-only.
- [x] Kiểm tra Viewer không có quyền WRITE trên Zone.
- [x] Kiểm tra Owner có quyền WRITE trên Zone.
- [x] Ghi nhận kết quả TC01–TC10 trong CSV.
- [ ] Bổ sung ảnh minh chứng đã che thông tin nhạy cảm.
- [ ] P1 xác nhận FR-HOUSE-02 và rà soát hồ sơ.
- [ ] P3–P5 xác nhận danh mục request MF02–MF04.

---



**Kết luận:** P2 đã hoàn thành 10 test case thuộc phạm vi kiểm tra MF01 được ghi nhận trong hồ sơ. Kết quả cho thấy đăng nhập, truy cập Houses và một số kiểm tra phân quyền hoạt động đúng theo kết quả mong đợi. Hồ sơ vẫn cần minh chứng hình ảnh và xác nhận của các thành viên phụ trách trước khi bàn giao cuối cùng.
