# PTS-2 — Hồ sơ MF01

## Phiên bản

- Commit nguồn: ae5e219
- Nhánh: feature/PTS-2-postman-mf01
- Backend: compile thành công với JDK 24, release 21
- Kết quả kiểm thử MF01: chưa chạy

## Tài liệu tham chiếu

- docs/requirements/REQUIREMENTS.md
- FR-AUTH-01: Xác nhận.
- FR-HOUSE-02: Suy ra.
- testing/postman/SwiftletCare-Demo.postman_collection.json

## Hồ sơ bàn giao

- [ ] Bảng đối chiếu vai trò, nhà và thao tác
- [ ] Danh mục request MF01–MF04
- [ ] Danh sách request còn thiếu
- [ ] Bằng chứng đã che thông tin đăng nhập
- [ ] Kết quả thực thi và phiên bản tương ứng
- [ ] P1 rà soát

## Phạm vi P2

- Task: PTS-2 [S01-P2]
- Luồng: MF01 — Đăng nhập và phân quyền
- SRS: FR-AUTH-01, FR-HOUSE-02
- Giao diện tham chiếu: Login.tsx
- Người rà soát: P1

## Bảng vai trò × nhà × thao tác

Phạm vi theo tài liệu demo, chưa phải kết quả thực thi.

| Vai trò | Nhà Demo 1 | Nhà Demo 2 |
|---|---|---|
| Owner | Đọc và ghi | Đọc và ghi |
| Viewer | Chỉ đọc | Ngoài phạm vi theo tài liệu demo |
| Admin | Cần xác nhận | Cần xác nhận |

Nguồn: testing/test-data/README.md và docs/requirements/REQUIREMENTS.md.

FR-HOUSE-02 là yêu cầu suy ra, cần P1 xác nhận khi chốt SRS.

## Trạng thái rà soát

- Kết quả thực thi: Not Run.
- Minh chứng: Chưa có.
- Bug: Chưa đánh giá.
- Thay đổi SRS: Chờ P1 rà soát.
