# Ứng dụng Lịch Vạn Niên trên Android

Bài tập lớn môn Lập trình di động — Ứng dụng offline chạy trên thiết bị Android thật, hỗ trợ xem lịch âm dương, quản lý sự kiện cá nhân, tiện ích ngày lễ và cài đặt thông báo nhắc nhở.

## 1. Công nghệ sử dụng
- **Ngôn ngữ & Giao diện:** Java, XML
- **IDE & Môi trường:** Android Studio, Android SDK
- **Lưu trữ cục bộ:** SQLite, SharedPreferences
- **Thiết kế & Quản lý mã nguồn:** Figma, GitHub

## 2. Phân công thành viên & 24 Chức năng
- **TV1 (Vũ Minh Hiếu):** Module 1 — Lịch vạn niên (CN01–CN09: Xem lịch ngày/tháng/năm, đổi âm dương, can chi, chọn ngày, hôm nay, ngày lễ); quản lý Figma chung.
- **TV2 (Vũ Trọng Hiếu):** Module 2 — Quản lý sự kiện (CN10–CN17: Danh sách, thêm, sửa, xóa, tìm kiếm, màu sắc, ghi chú theo ngày, nhắc sự kiện); thiết kế SQLite/ERD; quản lý GitHub repository.
- **TV3 (Trần Tiến Đạt):** Module 3 & 4 — Tiện ích và Cài đặt (CN18–CN24: Nhắc ngày rằm, nhắc mùng 1, đếm ngược Tết, tra cứu ngày lễ, Dark/Light theme, bật/tắt thông báo, cài giờ nhắc); điều hướng 4 tab và tích hợp hệ thống.

## 3. Quy ước tích hợp & Cơ sở dữ liệu
- **Định dạng thời gian thống nhất:** Ngày ISO yyyy-MM-dd, giờ HH:mm.
- **SQLite Database:** 2 bảng độc lập events và 
otes sử dụng truy vấn tham số.

## 4. Quy trình GitHub
- main: Nhánh ổn định để đóng gói APK và nộp bài.
- develop: Nhánh tích hợp chung (merge thông qua Pull Request và review chéo).
- eature/calendar (TV1), eature/events (TV2), eature/utilities-settings (TV3): Nhánh phát triển tính năng riêng.

## 5. Hướng dẫn Build & Cài đặt
1. Clone repository: git clone https://github.com/tronghieu1812/LichVanNien-Android.git
2. Mở dự án bằng **Android Studio**, chờ Gradle đồng bộ hoàn tất.
3. Kết nối thiết bị Android thật (bật USB Debugging) hoặc chọn máy ảo AVD, nhấn **Run** (Shift + F10).

## 6. Giới hạn kỹ thuật
- Thông báo nhắc nhở phụ thuộc vào quyền cấp thông báo (Android 13+) và chế độ tiết kiệm pin của từng hãng thiết bị; có thể không chính xác tuyệt đối từng phút nếu hệ thống hạn chế báo thức chính xác.
