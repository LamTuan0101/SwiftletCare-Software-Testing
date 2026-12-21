# Dữ liệu demo

Hai mã `SIM-001` và `SIM-002` được tạo khi khởi động profile demo với database mới. `viewer@demo.test` chỉ đọc Nhà yến Demo 1. `owner@demo.test` có quyền ghi ở cả hai nhà. Hãy tạo timestamp UTC lúc chạy và dùng event ID riêng cho mỗi số đo mới.

| Kịch bản | Nhiệt độ | Ẩm | CO₂ | Lux | Trạng thái |
|---|---:|---:|---:|---:|---|
| Mẫu bình thường | 28 | 75 | 500 | 100 | OK |
| Nhiệt cao | 38 | 75 | 500 | 100 | OK |
| Độ ẩm thấp | 28 | 60 | 500 | 100 | OK |
| Cảm biến nhiệt thiếu | null | 75 | 500 | 100 | PARTIAL_ERROR |
| Tất cả số đo thiếu | null | null | null | null | ERROR |
