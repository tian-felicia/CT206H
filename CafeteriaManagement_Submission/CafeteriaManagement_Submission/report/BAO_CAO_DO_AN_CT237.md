# BÁO CÁO ĐỒ ÁN MÔN HỌC
## THỰC HÀNH NGUYÊN LÝ HỆ QUẢN TRỊ CSDL (CT237)

- **Đề tài:** Hệ thống Quản lý Đặt đồ ăn Canteen (*Cafeteria Management System*)
- **Sinh viên thực hiện:** [Điền Họ tên] — **MSSV:** [Điền MSSV] — **Lớp:** [Điền Lớp]
- **Giảng viên hướng dẫn:** TS. Trần Công Án
- **Công nghệ:** Java (JDK 21, Eclipse, Maven), JDBC (`mysql-connector-j 9.7.0`), MySQL Server 8.0
- **CSDL:** `cafeteria_management`

---

## 1. Phân tích yêu cầu & 14 chức năng hệ thống

Hệ thống phục vụ 3 vai trò (`STUDENT`, `STAFF`, `ADMIN`), gồm **14 chức năng cốt lõi** chia thành **4 nhóm**:

| Nhóm | STT | Tên chức năng | Vai trò | Kỹ thuật CSDL / Java áp dụng |
| :--- | :---: | :--- | :--- | :--- |
| **1. Tài khoản** | 1 | Đăng nhập & phân quyền | Tất cả | `PreparedStatement`, kiểm tra `ACTIVE`/`LOCKED` |
| | 2 | Đăng ký tài khoản Sinh viên | Sinh viên | **JDBC Transaction**: tạo `Users` + `Cart` cùng lúc |
| | 3 | Quản lý tài khoản (khóa/mở/tạo mới) | Admin | CRUD bảng `Users` |
| **2. Thực đơn & Giỏ hàng** | 4 | Xem thực đơn & tìm kiếm / lọc món | Sinh viên | Lọc `AVAILABLE`, **Index `idx_food_name`** |
| | 5 | Thêm món vào giỏ hàng | Sinh viên | `ON DUPLICATE KEY UPDATE` cộng dồn số lượng |
| | 6 | Xem giỏ hàng & tính tổng tiền | Sinh viên | **MySQL Function `fn_GetCartTotal(?)`** |
| | 7 | Cập nhật / xóa món trong giỏ | Sinh viên | `UPDATE` / `DELETE` bảng `Cart_Details` |
| | 8 | Đặt hàng & thanh toán (Checkout) | Sinh viên | **SP + Transaction `sp_Checkout_Cart`** (`CallableStatement`) + Trigger |
| **3. Đơn hàng & Hoàn tiền** | 9 | Xem danh sách đơn, chi tiết & lịch sử thanh toán | SV / NV | **View `vw_Order_Summary`** + 1-N `Payments` |
| | 10 | Hủy đơn hàng chưa thanh toán | SV / NV | **JDBC Transaction** (`Orders -> CANCELLED`, `Payments -> FAILED`) + Trigger log |
| | 11 | Cập nhật trạng thái & xác nhận thanh toán | Nhân viên | **SP + Transaction `sp_Confirm_Payment_And_Complete`** (kèm mã GD) |
| | 12 | Hoàn tiền đơn hàng (toàn bộ / 1 phần) | Nhân viên | **SP + Transaction `sp_Refund_Order`** (chống hoàn lố, `FOR UPDATE`) |
| **4. Quản trị & Thống kê** | 13 | Quản lý danh mục & trạng thái món ăn | NV / Admin | CRUD `Categories`, `Foods` (`AVAILABLE` / `SOLD_OUT` / `DISCONTINUED`) |
| | 14 | Xem nhật ký giao dịch & doanh thu thực tế | NV / Admin | Xem `Transactions_Log`, **Doanh thu thực tế = Tổng thu − Tổng hoàn** & Top 5 món |

---

## 2. Cấu trúc Cơ sở dữ liệu (9 bảng + 2 Index + 1 View)

1. **`Users`**: `user_id (PK)`, `student_code (UK)`, `full_name`, `email (UK)`, `password`, `phone`, `role (STUDENT|STAFF|ADMIN)`, `status (ACTIVE|LOCKED)`, `created_at`, `updated_at`.
2. **`Categories`**: `category_id (PK)`, `category_name (UK)`.
3. **`Foods`**: `food_id (PK)`, `category_id (FK)`, `food_name`, `price (>=0)`, `status (AVAILABLE|SOLD_OUT|DISCONTINUED)`, `created_at`, `updated_at`.
4. **`Cart`**: `cart_id (PK)`, `user_id (FK, UK)`, `created_at`.
5. **`Cart_Details`**: `cart_detail_id (PK)`, `cart_id (FK)`, `food_id (FK)`, `quantity (>0)`, `UNIQUE(cart_id, food_id)`.
6. **`Orders`**: `order_id (PK)`, `user_id (FK)`, `staff_id (FK)`, `order_date`, `total_amount (>=0)`, `status (PENDING|CONFIRMED|PREPARING|COMPLETED|CANCELLED)`, `updated_at`.
7. **`Order_Details`**: `detail_id (PK)`, `order_id (FK)`, `food_id (FK)`, `quantity (>0)`, `price (>=0)`, `subtotal (GENERATED STORED = quantity * price)`.
8. **`Payments`**: `payment_id (PK)`, `order_id (FK)`, `transaction_type (PAYMENT|REFUND)`, `payment_method (CASH|MOMO|BANK_TRANSFER)`, `amount`, `payment_status (PENDING|SUCCESS|FAILED)`, `transaction_code`, `refund_reason`, `processed_by (FK)`, `payment_date`, `created_at`.
9. **`Transactions_Log`**: `log_id (PK)`, `order_id (FK)`, `action`, `description`, `created_at`.

- **Index:** `idx_food_name` trên `Foods(food_name)` và `idx_order_status_date` trên `Orders(status, order_date)`.
- **View `vw_Order_Summary`:** Tổng hợp `Orders` + `Users` + `Payments`, tự động phân loại trạng thái thanh toán: `PAID`, `PARTIAL_REFUND`, `REFUNDED`, `FAILED`, `UNPAID`.

---

## 3. Stored Procedures, Function, Triggers, Transactions & Event Scheduler

| Loại | Tên đối tượng | Mô tả ngắn gọn |
| :--- | :--- | :--- |
| **Function** | `fn_GetCartTotal(p_user_id)` | Tính tổng tiền giỏ hàng hiện tại của user. |
| **Stored Procedure** | `sp_Checkout_Cart(p_user_id, p_payment_method)` | Chốt đơn toàn vẹn (All-or-Nothing): kiểm tra user & giỏ, tạo `Orders`, duyệt `CURSOR` chèn `Order_Details`, tạo `Payments`, ghi log, xóa giỏ; lỗi tự `ROLLBACK`. |
| **Stored Procedure** | `sp_Confirm_Payment_And_Complete(p_order_id, p_staff_id, p_txn_code)` | Kiểm tra nhân viên hợp lệ, khóa `Orders FOR UPDATE`, cập nhật đồng thời `Payments -> SUCCESS` (lưu mã GD) và `Orders -> COMPLETED`. |
| **Stored Procedure** | `sp_Refund_Order(p_order_id, p_staff_id, p_refund_amount, p_reason)` | Hoàn tiền toàn bộ hoặc nhiều phần có khóa `FOR UPDATE`, kiểm tra không hoàn vượt quá số tiền còn lại, thêm dòng `REFUND` mới và tự đổi đơn sang `CANCELLED` khi hoàn đủ 100%. |
| **Trigger (5)** | `trg_Before_Insert_Order_Detail` | Chặn chèn chi tiết đơn nếu món `<> 'AVAILABLE'` (`SIGNAL 45000`). |
| | `trg_After_Insert / Update / Delete_Order_Detail` | Tự động cộng/đồng bộ `Orders.total_amount` theo `subtotal`. |
| | `trg_After_Update_Order_Status` | Tự ghi `Transactions_Log` khi trạng thái đơn thay đổi. |
| **JDBC Transaction** | `UserDAO.addUserWithCart`, `OrderDAO.cancelOrderWithTransaction` | Dùng `setAutoCommit(false)` đảm bảo tạo User+Cart hoặc Hủy đơn+Failed Payment nguyên tử. |
| **Event Scheduler** | `evt_Auto_Cancel_Unpaid_Orders` | Chạy mỗi 5 phút, tự hủy đơn online (`MOMO`/`BANK_TRANSFER`) quá 30 phút chưa trả và đánh dấu `Payments -> FAILED`. |

---

## 4. Tài khoản mẫu & Kết quả kiểm thử
- `STUDENT`: `an.b2101234@student.edu.vn` / `hashed_pw_1`
- `STAFF`: `ngan.staff@canteen.edu.vn` / `hashed_pw_2`
- `ADMIN`: `admin@canteen.edu.vn` / `admin123`
- Toàn bộ 36 file Java biên dịch 0 lỗi, chạy kiểm thử thành công trên MySQL `8.0.46`.
