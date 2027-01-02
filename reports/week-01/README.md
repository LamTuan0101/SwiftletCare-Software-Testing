# BÁO CÁO TIẾN ĐỘ TUẦN 1 — PTS SPRINT 1 (SwiftletCare)

- **Thời gian Sprint 1:** 31/12/2026 17:08 → 02/01/2027 16:59 (mục tiêu tuần: 23/12/2026 – 02/01/2027)
- **Ngày lập báo cáo:** 02/01/2027
- **Phạm vi:** Chốt SRS, Test Plan, bảng truy vết 4 luồng MF01–MF04 + NFR-01; build gốc & chuẩn bị dữ liệu/Postman/endpoint cho 4 luồng.
- **Tài liệu tham chiếu:**
  - Jira Board 35: https://nguyenngoclamtuan2000.atlassian.net/jira/software/projects/PTS/boards/35/backlog
  - GitHub Repo: https://github.com/LamTuan0101/SwiftletCare-Software-Testing
  - SRS / Requirements: https://github.com/LamTuan0101/SwiftletCare-Software-Testing/blob/practice/from-scratch/docs/requirements/REQUIREMENTS.md

---

## 1. Tỉ lệ hoàn thành

### 1.1. Tỉ lệ theo trạng thái Jira (Sprint 1)
- **3/5 nhiệm vụ Done (60%):** `PTS-1`, `PTS-2`, `PTS-5`
- **2/5 nhiệm vụ In Progress (40%):** `PTS-3`, `PTS-4`
- **0/5 To Do**
- **Toàn dự án (PTS-1..PTS-35):** 3/35 Done (8,57%), 2/35 In Progress (5,71%), 30/35 To Do (85,71% — thuộc Sprint 2–7).

### 1.2. Tỉ lệ hoàn thành thực tế theo minh chứng (Jira ↔ GitHub)
> Lưu ý: 3 task đã được chuyển `Done` trên Jira nhưng **chưa task nào đủ 100% điều kiện Done** (chưa merge vào `main`, thiếu comment/minh chứng/Build Version/log/commit đúng format trên Jira).

| Task | Trạng thái Jira | Sản phẩm trên GitHub | Test case / thực thi | Đạt điều kiện Done? |
|---|---|---|---|---|
| **PTS-1** (P1) | Done | Chưa có nhánh/commit/file mã `PTS-1` | Chưa có bảng truy vết FR–TC–Bug / test case riêng | ❌ (comment còn nhiều placeholder, thiếu link log/SRS/commit, thiếu xác nhận P5) |
| **PTS-2** (P2) | Done | Nhánh `feature/PTS-2-postman-mf01` (`748598f`), PR #1 **Draft** | 10 TC MF01: **10 Pass / 0 Fail**, có bằng chứng compile inline (chưa có ảnh minh chứng) | ❌ (PR chưa merge, Jira 0 comment/0 attachment, thiếu Build Version/link log trên Jira) |
| **PTS-3** (P3) | In Progress | Nhánh `feature/PTS-3-telemetry` (`086819d`), PR #2 **Open** | 7 TC MF02: **6 Pass / 1 Blocked / 0 Fail** (lỗi `MF02-ISSUE-01`: `POST /api/simulation/telemetry` trả 404 local); link thư mục bằng chứng `testing/evidence/PTS-3-MF02/` chưa có trên nhánh | ❌ (chờ P2 review, chờ SRS & Build Version, chưa có bug report chính thức) |
| **PTS-4** (P4) | In Progress | Bản nháp MF03 đẩy ké vào nhánh `feature/PTS-3-telemetry` (`ddbf1d0`), chưa có nhánh/PR riêng | 12 TC MF03: **0 Pass / 0 Fail / 12 Not Run**; đã bổ sung folder MF03 vào Postman | ❌ (chưa chạy runtime, sai nhánh/commit format, Jira 0 comment/0 link) |
| **PTS-5** (P5) | Done | Nhánh `feature/MF04-environment-report` (`fd4abb9`), PR #3 **Open** | 7 TC MF04: **7 Pass / 0 Fail**, có 7 ảnh PNG trong `test-evidence/MF04/`, Postman folder MF04 | ❌ (PR chưa merge, commit sai format `PTS-5`, Jira 0 comment/0 link/0 attachment) |

- **Tổng test case thủ công đã ghi nhận trên các nhánh:** 36 TC (PTS-2: 10 Pass · PTS-3: 6 Pass + 1 Blocked · PTS-4: 12 Not Run · PTS-5: 7 Pass).
- **Test tự động:** **0 test** trên `main` và các nhánh hiện tại (bộ test cũ đã xoá ở commit `ae5e219` ngày 22/12); **21/21 workflow CI `SwiftletCare tests` đều xanh** nhưng chỉ xác nhận biên dịch (chưa sinh artifact surefire/failsafe/jacoco).
- **PR đã merge vào `main`:** **0/3** (`main` vẫn ở `ae5e219` từ 22/12/2026).
- **Version / Tag / Release Tuần 1:** **Chưa tạo** (0 Fix Version Jira, 0 Git tag, 0 GitHub Release) → **chưa đạt quy tắc “mỗi tuần 1 version”**.
- **Báo cáo meeting/kết quả nhóm trước buổi học:** Chưa có file biên bản/meeting trong repo hoặc Jira.

---

## 2. 1 báo cáo liên quan đến kiểm thử (Test Report)

### 2.1. Báo cáo kiểm thử cá nhân của P1 (Tuấn Lâm) — trạng thái hiện tại & mẫu kiểm chứng
- **Tình trạng:** Trên Jira PTS-1 (comment ngày 30/12), mục *“1 báo cáo kiểm thử cụ thể của P1”* vẫn đang để trống placeholder `[...]`; trên GitHub chưa có nhánh/file test riêng của P1.
- **Đề xuất ghi nhận ngay (kiểm chứng trên bản build chuẩn `practice/from-scratch` / `main` SHA `ae5e219262df7d64aafd1e96326926b1bcfad123`, Build Version `0.0.1-SNAPSHOT`):**

| Trường | Nội dung |
|---|---|
| **Mã TC / Luồng** | `PTS-1-TC01` — Kiểm tra tổng hợp đầu ra tài liệu & biên dịch nền (MF01–MF04, NFR-01) |
| **Input thực dùng** | Nhánh `practice/from-scratch` @ `ae5e219`; danh mục 16 mã FR trong `docs/requirements/REQUIREMENTS.md`; lệnh `mvn -B -f backend/pom.xml clean test` (không DB) và CI workflow `.github/workflows/maven-test.yml` (run #2/#3 ngày 22/12). |
| **Output kỳ vọng** | Đủ 16 mã FR (`AUTH-01→03`, `HOUSE-01→02`, `ZONE-01→02`, `TELEMETRY-01→03`, `ALERT-01→03`, `STAT-01→02`, `NFR-01`); build biên dịch thành công; có Test Plan + bảng truy vết + log compile `maven-compile.log`. |
| **Output thực tế** | `REQUIREMENTS.md` có đủ 16 mã FR ở mức yêu cầu nghiệp vụ, nhưng chưa có bảng truy vết FR–TC–Bug và chưa có file `maven-compile.log`; `TEST_PLAN.md` vẫn là bản khung chung; CI xanh nhưng báo *“No files were found … surefire/failsafe/jacoco”* do 0 test. |
| **Kết luận** | **Fail / Not Complete** đối với điều kiện Done của PTS-1; **Pass** ở mức biên dịch Maven cơ bản. |
| **Bug / Tồn đọng** | Chưa có file bảng truy vết, chưa có `maven-compile.log`; cần tạo nhánh `feature/PTS-1-...` và commit đúng format `PTS-1 [S01-P1] Chốt SRS, Test Plan và bảng truy vết 4 luồng`. |
| **Minh chứng** | Link `REQUIREMENTS.md`: https://github.com/LamTuan0101/SwiftletCare-Software-Testing/blob/practice/from-scratch/docs/requirements/REQUIREMENTS.md · CI run #2/#3: https://github.com/LamTuan0101/SwiftletCare-Software-Testing/actions |

> Nếu bạn muốn dùng 1 test report thực thi API có sẵn trong nhóm để minh họa, có thể trích dẫn:
> - **MF04_TC04 (P5):** `from >= to` → kỳ vọng lỗi validation; thực tế `VALIDATION_ERROR from must precede to` → **PASS**, ảnh `test-evidence/MF04/MF04_TC04_Invalid_Time_Range.png` (nhánh `feature/MF04-environment-report`).
> - **MF02-ISSUE-01 (P3):** `POST /api/simulation/telemetry` ở profile local trả **HTTP 404** → **BLOCKED** (cần P3 tạo chính thức file bug report trong `testing/bug-reports/`).

---

## 3. Thành viên nhóm (Member?)

| Vai trò | Họ tên | Jira Assignee | Tài khoản GitHub | Nhiệm vụ Tuần 1 | Nhánh / PR / Commit |
|---|---|---|---|---|---|
| **P1** (Điều phối, rà soát P5) | Tuấn Lâm | Tuấn Lâm | `LamTuan0101` | `PTS-1` — Chốt SRS, Test Plan và bảng truy vết 4 luồng | Chưa có nhánh/commit PTS-1; đang quản lý `main` & `practice/from-scratch` @ `ae5e219` |
| **P2** (MF01) | Tuấn Nguyễn Huy | Tuấn Nguyễn Huy | `ODIN13579` | `PTS-2` — Import Postman và cấu hình đăng nhập MF01 | Nhánh `feature/PTS-2-postman-mf01` · commit `748598f` · PR #1 (Draft) |
| **P3** (MF02) | Tuấn Phạm Văn | Tuấn Phạm Văn | `phamtuan77` | `PTS-3` — Chuẩn bị dữ liệu và endpoint MF02 | Nhánh `feature/PTS-3-telemetry` · commit `086819d` · PR #2 (Open) |
| **P4** (MF03, rà soát P3) | Pháp Lê Quang | Pháp Lê Quang | `Phap625` | `PTS-4` — Khai báo quy tắc và endpoint MF03 | Commit `ddbf1d0` đẩy ké vào nhánh `feature/PTS-3-telemetry` (chưa tách nhánh/PR riêng) |
| **P5** (MF04, xác nhận P1) | Nguyễn Minh Thư | Nguyễn Minh Thư | `minhthw1605` | `PTS-5` — Chuẩn bị dữ liệu và endpoint MF04 | Nhánh `feature/MF04-environment-report` · commit `fd4abb9` · PR #3 (Open) |

---

## 4. Chi tiết mở được từ Git (Link kiểm chứng)

| Hạng mục | Đường dẫn mở trực tiếp |
|---|---|
| **Repo chính (Public)** | https://github.com/LamTuan0101/SwiftletCare-Software-Testing |
| **Nhánh nền `main` / `practice/from-scratch`** | https://github.com/LamTuan0101/SwiftletCare-Software-Testing/tree/practice/from-scratch · commit `ae5e219`: https://github.com/LamTuan0101/SwiftletCare-Software-Testing/commit/ae5e219262df7d64aafd1e96326926b1bcfad123 |
| **PTS-1** | Hiện **chưa có link Git riêng** (cần tạo nhánh/PR ngay) |
| **PTS-2** | Nhánh: https://github.com/LamTuan0101/SwiftletCare-Software-Testing/tree/feature/PTS-2-postman-mf01 · PR #1: https://github.com/LamTuan0101/SwiftletCare-Software-Testing/pull/1 · commit `748598f` · File: `testing/test-cases/PTS-2-MF01.md`, `PTS-2-MF01.csv` |
| **PTS-3** | Nhánh: https://github.com/LamTuan0101/SwiftletCare-Software-Testing/tree/feature/PTS-3-telemetry · PR #2: https://github.com/LamTuan0101/SwiftletCare-Software-Testing/pull/2 · commit `086819d` · File: `testing/test-cases/PTS-3_MF02.md`, `PTS-3_MF02.csv` |
| **PTS-4 (MF03)** | Nằm trong commit `ddbf1d0` trên nhánh PTS-3 / PR #2 · File: `docs/sprint-1/MF03_P4_SPRINT1_REPORT.md`, `testing/test-cases/MF03_SPRINT1_TEST_CASES.csv`, Postman folder MF03 |
| **PTS-5 (MF04)** | Nhánh: https://github.com/LamTuan0101/SwiftletCare-Software-Testing/tree/feature/MF04-environment-report · PR #3: https://github.com/LamTuan0101/SwiftletCare-Software-Testing/pull/3 · commit `fd4abb9` · File: `testing/test-cases/MF04_Test_Cases.csv`, 7 PNG trong `test-evidence/MF04/`, Postman folder MF04 |
| **CI Actions (21 run xanh)** | https://github.com/LamTuan0101/SwiftletCare-Software-Testing/actions |
| **Jira task tương ứng** | https://nguyenngoclamtuan2000.atlassian.net/browse/PTS-1 (đổi số 1→5 cho từng task) |

> **Cảnh báo về chi tiết Git:** 3 PR (#1 Draft, #2 Open, #3 Open) **chưa được merge vào `main`**, nên hiện tại khi mở từ Jira Development panel chỉ PTS-2 và PTS-3 có liên kết tự động; PTS-1, PTS-4, PTS-5 chưa hiện liên kết trên Jira. Cần review + merge và gắn link commit/PR vào Jira để đáp ứng yêu cầu “phải mở được chi tiết → Git”.

---

## 5. Plan cho Sprint tiếp theo & Version (Mỗi tuần 1 version)

### 5.1. Chốt Version Tuần 1 (cần hoàn tất trước 16:59 hôm nay — 02/01/2027)
- **Version đề xuất Tuần 1:** `v0.1.0-sprint1` (khớp Build Version nền hiện tại `0.0.1-SNAPSHOT`).
- **Việc bắt buộc để chốt version Tuần 1:**
  1. Hoàn thiện PR #1 (chuyển khỏi Draft, sửa tiêu đề `PTS-2 [S01-P2] ...`), PR #2 (review, bổ sung link minh chứng + bug report MF02-ISSUE-01), PR #3 (bổ sung mô tả, sửa commit/nhãn `PTS-5 [S01-P5] ...`) và tách nhánh/PR riêng cho `PTS-4 [S01-P4] ...` → **merge vào `main`**.
  2. Tạo **Git Tag + GitHub Release `v0.1.0-sprint1`** trên `main` kèm changelog ngắn (danh sách file/PR đưa vào tuần 1).
  3. Cập nhật comment/report từng task Jira: điền các ô `Input thực dùng`, `Output thực tế`, `Kết luận`, `Bug`, `Minh chứng`, `Build Version` (`0.0.1-SNAPSHOT` + SHA `v0.1.0-sprint1` + link log build/CI), tỉ lệ hoàn thành, xác nhận chéo (P5 ↔ P1, P4 ↔ P3, P3 ↔ P2), ghi rõ **Version chốt tuần 1: `v0.1.0-sprint1`**.
  4. **Nguyên tắc “cuối cùng chỉnh sửa ít”:** sau khi tạo tag `v0.1.0-sprint1`, đóng băng tài liệu tuần 1; mọi sửa đổi tiếp theo mở ở Sprint 2/version mới, hạn chế tối đa sửa lại tag cũ.

### 5.2. Plan Sprint 2 — `PTS Sprint 2` (02/01/2027 17:00 → 08/01/2027 12:00)
- **Mục tiêu Sprint 2 (theo Jira):** Review SRS, API và nhánh xử lý trên giao diện cho 4 luồng; chốt tiêu chí mong đợi; P1 tổng hợp Input, Output kỳ vọng, Output thực tế, Bug và minh chứng; Done cần Build Version, SHA và commit khớp mã + tên task Jira.
- **Phân công 5 task Sprint 2 (`PTS-6` → `PTS-10`, hiện đang `To Do` / chưa assign):**

| Task | Vai trò | Nội dung |
|---|---|---|
| `PTS-6 [S02-P1]` | P1 — Tuấn Lâm | Rà soát SRS và ma trận mức kiểm thử |
| `PTS-7 [S02-P2]` | P2 — Tuấn Nguyễn Huy | Review quyền và nhánh đăng nhập giao diện |
| `PTS-8 [S02-P3]` | P3 — Tuấn Phạm Văn | Review dữ liệu từ API tới Dashboard |
| `PTS-9 [S02-P4]` | P4 — Pháp Lê Quang | Vẽ luồng AlertRules và nhánh giao diện Alerts |
| `PTS-10 [S02-P5]` | P5 — Nguyễn Minh Thư | Review nhánh xử lý báo cáo và CSV |

- **Version dự kiến cho Sprint 2 (Tuần 2):** `v0.2.0-sprint2` (tạo Git tag + GitHub Release cuối Sprint 2, sau khi merge đầy đủ; ghi Fix Version/Version trong báo cáo và comment Jira).
- **Cam kết mỗi tuần 1 version:** Tuần 1 chốt `v0.1.0-sprint1` → Tuần 2 `v0.2.0-sprint2` → ... → Tuần 7 `v1.0.0-final`. Mỗi version chỉ được chỉnh sửa tối thiểu sau khi phát hành; mọi thay đổi lớn đưa vào version kế tiếp.
- **Đầu Sprint 2 (trước khi làm):**
  - Gán assignee cho `PTS-6`..`PTS-10`, đưa trạng thái sang `In Progress` khi bắt đầu.
  - Mỗi thành viên tạo nhánh `feature/PTS-X-...` riêng, commit đúng cú pháp `PTS-X [S02-PX] <tên task Jira>` và mở PR có mô tả + link Jira.
  - Tạo sẵn mục báo cáo `reports/week-02/` trả lời đủ 5 câu hỏi (tỉ lệ hoàn thành, 1 test report, member, link Git chi tiết, plan/version) để có kết quả nhóm trước buổi meeting/đi học.

---

## 6. Checklist hành động ngay (việc còn tồn của Tuần 1)

1. **P1 (Tuấn Lâm):** tạo nhánh `feature/PTS-1-...`, commit đúng `PTS-1 [S01-P1] Chốt SRS, Test Plan và bảng truy vết 4 luồng`, bổ sung file SRS-PTS-1 + bảng truy vết 16 mã + `maven-compile.log` + cập nhật `TEST_PLAN.md`, mở PR; cập nhật comment PTS-1 thay hết `[...]`; xin P5 xác nhận.
2. **P2 (Tuấn Nguyễn Huy):** chuyển PR #1 Ready + sửa tiêu đề `PTS-2 [S01-P2] ...`; bổ sung ảnh minh chứng, comment và Build Version trên Jira PTS-2.
3. **P3 (Tuấn Phạm Văn):** bổ sung thư mục minh chứng MF02 thật (hoặc sửa link `testing/evidence/PTS-3-MF02/`), mở bug report chính thức cho `MF02-ISSUE-01`, điền Build Version/commit/PR vào báo cáo.
4. **P4 (Pháp Lê Quang):** tách nhánh/PR riêng đúng format `PTS-4 [S01-P4] Khai báo quy tắc và endpoint MF03`; thực thi 12 TC MF03 hoặc cập nhật kết quả thực tế (không để toàn bộ `Not Run`), comment + gắn bằng chứng/Build Version lên Jira PTS-4.
5. **P5 (Nguyễn Minh Thư):** bổ sung báo cáo `.md` MF04, sửa commit/PR có mã `PTS-5 [S01-P5] ...`, bổ sung mô tả PR #3, comment + minh chứng + Build Version trên Jira PTS-5, xác nhận PTS-1 của P1.
6. **Cả nhóm:** merge PR vào `main`, tạo tag/release **`v0.1.0-sprint1`**, ghi version vào báo cáo tuần 1, che mật khẩu/JWT trong mọi ảnh/log minh chứng.
