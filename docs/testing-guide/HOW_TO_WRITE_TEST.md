# Cách viết và đọc kiểm thử

1. Mở `Ingestion.store` rồi lần theo `TelemetryValidator`, ghi mẫu bằng JDBC và gọi `AlertEngine`. Liệt kê đầu vào, kết quả và tác dụng phụ ở mỗi bước. Chọn điều kiện quan trọng như nhiệt độ sát ngưỡng, lỗi khi ghi DB hoặc gửi lại một event.
2. Chọn dữ liệu theo kỹ thuật. Dùng giá trị đúng biên và sát ngoài biên cho giới hạn nhiệt. Chia lớp tương đương theo số cảm biến trả null. Lập bảng hai điều kiện độ ẩm/nhiệt độ và ghi nguyên nhân ưu tiên. Dùng đồ thị trạng thái để thử `NEW → IN_PROGRESS → RESOLVED`.
3. Viết Arrange, Act, Assert. `TelemetryValidatorTest` minh họa `@ParameterizedTest`, `assertEquals`, `assertTrue`, `assertFalse` và `assertThrows`. `AlertRulesTest` kiểm tra nhánh hồi phục bằng số đo vừa trong khoảng và số đo đã qua hysteresis.
4. Dùng Mockito để thay các phụ thuộc ngoài đối tượng đang kiểm thử. `StatisticsControllerTest` thay Access và JDBC để kiểm tra rằng yêu cầu sai bị từ chối trước khi truy vấn. `SimulationControllerTest` dùng MockMvc để kiểm tra status, JSON và thứ tự validation. `IngestionIntegrationTest` dùng MockMvc với JWT và Access thật để kiểm tra phân quyền trên PostgreSQL.
5. Đọc báo cáo trong `backend/target/surefire-reports` và `backend/target/failsafe-reports`. Với test FAIL, phân biệt sai kỳ vọng, setup thiếu, lỗi dependency và lỗi nghiệp vụ. Chạy lại nhóm nhỏ, ghi lại test data và kiểm tra dòng gây lỗi trong báo cáo.
6. Mở `backend/target/site/jacoco/index.html`. Instruction đếm bytecode đã đi qua, Line đếm dòng, Branch phản ánh các đường đi ở điều kiện, Method đếm phương thức được thực thi và Complexity ước lượng đường đi độc lập. Mở lớp đang học để xem nhánh còn thiếu rồi bổ sung một ca với kỳ vọng cụ thể.

Lệnh PowerShell cho một lớp Unit Test:

```powershell
mvn -f backend/pom.xml '-Dtest=TelemetryValidatorTest' test
```

Lệnh cho một lớp integration, sau khi cấu hình PostgreSQL test:

```powershell
mvn -f backend/pom.xml '-Dit.test=AlertWorkflowIntegrationTest' verify
```
