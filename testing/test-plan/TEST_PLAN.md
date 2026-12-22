# Kế hoạch kiểm thử

| Mục | Nội dung |
|---|---|
| Mục tiêu | Xác minh backend giữ hành vi nghiệp vụ cốt lõi và xác nhận qua thao tác giả lập trên một nhà yến demo. |
| Phạm vi | Auth, quyền cấp nhà, CRUD dữ liệu nhà/zone/thiết bị, ngưỡng, telemetry, cảnh báo, thống kê, API và frontend được giữ. |
| Đối tượng | Luồng Spring MVC, rule Java, giao dịch JDBC, JPA, Flyway, PostgreSQL, React/WebSocket. |
| Môi trường | Windows 11 hoặc CI, Java 21, Maven, PostgreSQL 17 trên cổng test 55433 theo mặc định. |
| Chiến lược | Kiểm thử tĩnh schema và quyền, kiểm thử hộp đen qua HTTP, kiểm thử hộp trắng dựa trên branch coverage, kiểm thử hồi quy bằng các ca tự viết và kiểm thử khám phá bằng demo. |
| Rủi ro | Sai múi giờ, cạnh tranh khi gửi lại, dữ liệu một nhà xuất hiện ở nhà khác, phụ thuộc thời gian làm test dao động. Dùng Clock cố định khi có thể và dữ liệu riêng từng ca. |
| Entry criteria | Build compile chạy, Flyway áp dụng được trên DB test mới, tài khoản và mã thiết bị kiểm thử đã chuẩn bị. |
| Exit criteria | Có kết quả thực thi cho đường đi cốt lõi, lỗi có bằng chứng, kết quả phân biệt ca lỗi/skip/chưa chạy, có báo cáo JaCoCo. |
| Deliverables | Test Plan, CSV Test Case, báo cáo lỗi, kết quả Maven và Playwright, báo cáo JaCoCo, Postman và dữ liệu mẫu. |
