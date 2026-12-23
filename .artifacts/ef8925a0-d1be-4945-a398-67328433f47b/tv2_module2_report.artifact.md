# BÁO CÁO THIẾT KẾ & TRIỂN KHAI MODULE 2: QUẢN LÝ SỰ KIỆN & GHI CHÚ
**Thành viên phụ trách:** TV2 (Vũ Trọng Hiếu)
**Dự án:** Ứng dụng Lịch Vạn Niên Android (Java + XML + SQLite)

---

## 1. Thiết kế Cơ sở Dữ liệu & ERD (SQLite)

Module 2 sử dụng 2 bảng chính trong cơ sở dữ liệu SQLite cục bộ: `events` (Quản lý sự kiện) và `notes` (Quản lý ghi chú theo ngày).

### Sơ đồ ERD (Entity Relationship Diagram)
```mermaid
erDiagram
    EVENTS {
        integer id PK "Auto Increment"
        text title "Tiêu đề sự kiện (NOT NULL)"
        text description "Mô tả / Chi tiết sự kiện"
        text event_date "Ngày diễn ra (yyyy-MM-dd)"
        text event_time "Giờ diễn ra (HH:mm)"
        text color "Mã màu thẻ sự kiện (#Hex)"
        integer is_reminder "Trạng thái nhắc nhở (0 hoặc 1)"
        text reminder_time "Thời gian báo thức"
    }

    NOTES {
        integer id PK "Auto Increment"
        text note_date "Ngày ghi chú (yyyy-MM-dd, UNIQUE)"
        text content "Nội dung ghi chú chi tiết"
        text updated_at "Thời điểm cập nhật cuối"
    }
```

### Chi tiết cấu trúc bảng

#### Bảng `events`
| Tên cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
| :--- | :--- | :--- | :--- |
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT | Mã định danh sự kiện |
| `title` | TEXT | NOT NULL | Tiêu đề sự kiện |
| `description` | TEXT | NULLABLE | Nội dung chi tiết |
| `event_date` | TEXT | NOT NULL | Ngày sự kiện (`yyyy-MM-dd`) |
| `event_time` | TEXT | NULLABLE | Giờ sự kiện (`HH:mm`) |
| `color` | TEXT | NOT NULL | Mã màu phân loại (`#2563EB`, `#DC2626`, v.v.) |
| `is_reminder` | INTEGER | NOT NULL | Bật/tắt thông báo nhắc nhở (1: Bật, 0: Tắt) |
| `reminder_time` | TEXT | NULLABLE | Thời điểm kích hoạt báo thức |

#### Bảng `notes`
| Tên cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
| :--- | :--- | :--- | :--- |
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT | Mã định danh ghi chú |
| `note_date` | TEXT | NOT NULL UNIQUE | Ngày áp dụng ghi chú (`yyyy-MM-dd`) |
| `content` | TEXT | NOT NULL | Nội dung ghi chú |
| `updated_at` | TEXT | NOT NULL | Thời gian lưu (`yyyy-MM-dd HH:mm:ss`) |

---

## 2. Các Chức năng Đã Triển Khai (Module 2)

1. **Danh sách Sự kiện (`EventListActivity`):**
   - Hiển thị danh sách sự kiện theo thứ tự thời gian (`ASC`).
   - Hỗ trợ cuộn mượt mà với `RecyclerView` và thẻ `CardView` bo góc 16px.
   - Màu sắc phân biệt theo danh mục sự kiện.

2. **Tìm kiếm Sự kiện (`SearchView` / `EditText`):**
   - Tìm kiếm thời gian thực theo tiêu đề hoặc nội dung mô tả (`LIKE ?`).

3. **Thêm / Sửa Sự kiện (`AddEditEventActivity`):**
   - Giao diện nhập liệu với tiêu đề, mô tả, chọn ngày (`DatePickerDialog`) và giờ (`TimePickerDialog`).
   - Lựa chọn màu sắc trực quan (Xanh dương chủ đạo `#2563EB`, Đỏ, Xanh lá, Cam, Tím).
   - Bật/tắt nhắc nhở thông báo qua `AlarmManager` và `BroadcastReceiver`.

4. **Xóa Sự kiện:**
   - Hộp thoại xác nhận trước khi xóa vĩnh viễn khỏi SQLite database.

5. **Ghi chú Theo Ngày (`DailyNoteActivity`):**
   - Cho phép chọn bất kỳ ngày nào trong lịch để xem và chỉnh sửa ghi chú cá nhân.
   - Cơ chế Upsert (Insert or Replace) lưu trữ hiệu quả.

---

## 3. Tuân thủ Quy chuẩn Giao diện (Material Design 3 & Figma)
- **Màu chủ đạo:** Xanh dương (`#2563EB`).
- **Màu nền ứng dụng:** `#F8FAFC`.
- **Màu nền Card:** `#FFFFFF`.
- **Màu chữ chính / phụ:** `#0F172A` / `#64748B`.
- **Bo góc Card:** 16px (`app:cardCornerRadius="16dp"`).
- **Bo góc Button / Search Box:** 12px.
- **Chiều cao Button:** 48dp.
- **Hỗ trợ Light Mode & Dark Mode** đầy đủ thông qua hệ thống `DayNight` themes.
