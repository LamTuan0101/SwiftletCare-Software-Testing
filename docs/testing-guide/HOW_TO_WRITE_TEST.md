# Tự viết kiểm thử đầu tiên

1. Chọn một yêu cầu trong [đặc tả](../requirements/REQUIREMENTS.md). Ghi mã yêu cầu, dữ liệu đầu vào và kết quả mong đợi vào [mẫu CSV](../../testing/test-cases/TEST_CASE_TEMPLATE.csv) trước khi chạy.
2. Tạo lớp Java dưới `backend/src/test/java`, cùng package với lớp nghiệp vụ. Ví dụ, đặt `TelemetryValidatorTest.java` trong `com/swiftletcare/iot/` và khai báo `package com.swiftletcare.iot;`.
3. Viết một phương thức JUnit 5 có `@Test`. Chuẩn bị dữ liệu, gọi phương thức thật và so sánh kết quả với dự đoán. Với logic thời gian, dùng đồng hồ cố định.
4. Chạy `mvn -f backend/pom.xml test`. Kiểm tra số ca thực thi và số ca bị bỏ qua. Ghi kết quả thực tế vào CSV. Nếu sai, kiểm tra lại đặc tả, dữ liệu và mã nguồn trước khi kết luận.
5. Khi cần PostgreSQL, đặt tên lớp kết thúc bằng `IntegrationTest`, dùng profile `test` và làm theo [README](../../README.md). Chạy lại sau khi sửa lỗi và đối chiếu báo cáo JaCoCo.
