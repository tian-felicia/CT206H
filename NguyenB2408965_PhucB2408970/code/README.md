# Cafeteria Management System (CT237)

Đồ án môn học **Thực hành Nguyên lý Hệ quản trị CSDL (CT237)** — Hệ thống quản lý đặt đồ ăn Canteen xây dựng bằng **Java (JDBC)** kết nối **MySQL 8.0**.

## Cấu trúc thư mục
- `src/main/java/com/cafeteria/`: Mã nguồn Java theo kiến trúc phân lớp (`cli`, `service`, `dao`, `model`, `database`, `util`).
- `database/cafeteria_management.sql`: Toàn bộ script tạo CSDL (9 bảng, Index, View, Function, 3 Trigger, 2 Stored Procedure + Transaction, Event Scheduler và dữ liệu mẫu).
- `docs/BAO_CAO_DO_AN_CT237.md`: Báo cáo đồ án môn học (gồm 14 chức năng, ER Diagram, Workflow và kết quả kiểm thử).
- `docs/GIAI_THICH_SOURCE_CODE.md`: Tài liệu giải thích chi tiết từng lớp và phương thức trong mã nguồn.
- `pom.xml`: Khai báo Maven và thư viện `mysql-connector-j:9.7.0`.
- `lib/mysql-connector-j-9.7.0.jar`: Thư viện MySQL Connector/J đóng gói sẵn (dự phòng khi chạy không dùng Maven).

## Hướng dẫn cài đặt và chạy chương trình
1. **Khởi tạo Cơ sở dữ liệu:**
   - Mở MySQL Workbench (hoặc MySQL CLI) và chạy toàn bộ file `database/cafeteria_management.sql`.
2. **Cấu hình kết nối MySQL:**
   - Mở `src/main/java/com/cafeteria/database/DatabaseConnection.java` và cập nhật `USER`, `PASSWORD` phù hợp với MySQL Server trên máy.
3. **Import & chạy trên Eclipse:**
   - Chọn **File → Import → Maven → Existing Maven Projects** → chọn thư mục `CafeteriaManagement`.
   - Mở `src/main/java/com/cafeteria/Main.java` → chuột phải → **Run As → Java Application**.

## Tài khoản mẫu
| Vai trò | Email | Mật khẩu |
| :--- | :--- | :--- |
| `STUDENT` | `an.b2101234@student.edu.vn` | `hashed_pw_1` |
| `STAFF` | `ngan.staff@canteen.edu.vn` | `hashed_pw_2` |
| `ADMIN` | `admin@canteen.edu.vn` | `admin123` |
