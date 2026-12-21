# Kiến trúc

```mermaid
flowchart LR
    UI["React · Dashboard, nhà yến, cảnh báo"] -->|"REST + JWT"| API["Spring MVC + Spring Security"]
    UI <-->|"WebSocket theo thiết bị / nhà"| WS["Realtime"]
    Demo["PowerShell hoặc Postman · dữ liệu giả lập"] -->|"REST + JWT"| API
    API -->|"quyền nhà / zone / thiết bị"| Access
    API --> Ingestion
    Ingestion -->|"giao dịch ghi mẫu"| PG[("PostgreSQL · schema swiftletcare")]
    Ingestion -->|"mẫu mới đã commit"| Engine["AlertEngine + AlertRules"]
    Engine -->|"giao dịch cảnh báo và lịch sử"| PG
    Engine --> WS
    API -->|"JPA / JdbcTemplate / Flyway"| PG
```

Nhà yến có nhiều Zone và thành viên. Mỗi Zone có một cấu hình ngưỡng, nhiều thiết bị và nhiều cảnh báo. Telemetry thuộc một thiết bị. Mỗi cặp `(device_id, event_id)` là duy nhất. Lịch sử xử lý thuộc từng cảnh báo. Nhật ký tài khoản lưu ID người thao tác và tài khoản đích.
