-- ============================================================================
-- HỆ THỐNG QUẢN LÝ ĐẶT MÓN CĂN TIN (CAFETERIA MANAGEMENT)
-- Phiên bản đã chuẩn hóa nghiệp vụ thực tế & xử lý triệt để các lỗi biên
-- ============================================================================
DROP DATABASE IF EXISTS cafeteria_management;
CREATE DATABASE cafeteria_management 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE cafeteria_management;

-- ============================================================================
-- PHẦN 1: TẠO CẤU TRÚC CÁC BẢNG (TABLES)
-- ============================================================================

-- 1. USERS
CREATE TABLE Users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    student_code VARCHAR(20) UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(15),
    role ENUM('STUDENT', 'STAFF', 'ADMIN') DEFAULT 'STUDENT',
    status ENUM('ACTIVE', 'LOCKED') DEFAULT 'ACTIVE',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 2. CATEGORIES
CREATE TABLE Categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL UNIQUE
);

-- 3. FOODS (Quản lý theo trạng thái thực tế quán ăn, không dùng tồn kho số lượng)
CREATE TABLE Foods (
    food_id INT AUTO_INCREMENT PRIMARY KEY,
    category_id INT NOT NULL,
    food_name VARCHAR(150) NOT NULL,
    price DECIMAL(12, 2) NOT NULL CHECK (price >= 0),
    status ENUM('AVAILABLE', 'SOLD_OUT', 'DISCONTINUED') DEFAULT 'AVAILABLE',
    -- AVAILABLE: Đang bán | SOLD_OUT: Tạm hết món hôm nay | DISCONTINUED: Ngừng bán hẳn
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES Categories(category_id) ON DELETE RESTRICT
);

-- 4. ORDERS
CREATE TABLE Orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    staff_id INT NULL, -- Nhân viên tiếp nhận / xử lý đơn
    order_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(12, 2) DEFAULT 0 CHECK (total_amount >= 0),
    status ENUM('PENDING', 'CONFIRMED', 'PREPARING', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE RESTRICT,
    FOREIGN KEY (staff_id) REFERENCES Users(user_id) ON DELETE SET NULL
);

-- 5. ORDER DETAILS
CREATE TABLE Order_Details (
    detail_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    food_id INT NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    price DECIMAL(12, 2) NOT NULL CHECK (price >= 0),
    subtotal DECIMAL(12, 2) GENERATED ALWAYS AS (quantity * price) STORED,
    FOREIGN KEY (order_id) REFERENCES Orders(order_id) ON DELETE CASCADE,
    FOREIGN KEY (food_id) REFERENCES Foods(food_id) ON DELETE RESTRICT
);

-- 6. PAYMENTS (Hỗ trợ 1 Order - N Payments và lưu chi tiết hoàn tiền)
CREATE TABLE Payments (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    transaction_type ENUM('PAYMENT', 'REFUND') NOT NULL DEFAULT 'PAYMENT',
    payment_method ENUM('CASH', 'MOMO', 'BANK_TRANSFER') NOT NULL DEFAULT 'CASH',
    amount DECIMAL(12, 2) NOT NULL CHECK (amount >= 0),
    payment_status ENUM('PENDING', 'SUCCESS', 'FAILED') NOT NULL DEFAULT 'PENDING',
    transaction_code VARCHAR(100) NULL, -- Mã tham chiếu ví điện tử / ngân hàng
    refund_reason VARCHAR(255) NULL,    -- Lý do hoàn tiền (nếu transaction_type = 'REFUND')
    processed_by INT NULL,              -- Nhân viên xác nhận thu tiền hoặc duyệt hoàn tiền
    payment_date DATETIME NULL,         -- Thời điểm giao dịch hoàn tất
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES Orders(order_id) ON DELETE CASCADE,
    FOREIGN KEY (processed_by) REFERENCES Users(user_id) ON DELETE SET NULL
);

-- 7. CART
CREATE TABLE Cart (
    cart_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE
);

-- 8. CART DETAILS
CREATE TABLE Cart_Details (
    cart_detail_id INT AUTO_INCREMENT PRIMARY KEY,
    cart_id INT NOT NULL,
    food_id INT NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    FOREIGN KEY (cart_id) REFERENCES Cart(cart_id) ON DELETE CASCADE,
    FOREIGN KEY (food_id) REFERENCES Foods(food_id) ON DELETE CASCADE,
    UNIQUE(cart_id, food_id)
);

-- 9. TRANSACTIONS LOG
CREATE TABLE Transactions_Log (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NULL,
    action VARCHAR(100) NOT NULL,
    description TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES Orders(order_id) ON DELETE SET NULL
);

-- ============================================================================
-- PHẦN 2: INDEX & VIEW (TỐI ƯU TRUY VẤN & BÁO CÁO)
-- ============================================================================
CREATE INDEX idx_food_name ON Foods(food_name);
CREATE INDEX idx_order_status_date ON Orders(status, order_date);

CREATE OR REPLACE VIEW vw_Order_Summary AS
SELECT 
    o.order_id,
    u.student_code,
    u.full_name AS customer_name,
    IFNULL(s.full_name, 'Chưa phân công') AS staff_name,
    o.total_amount,
    o.status AS order_status,
    IFNULL(p.payment_method, 'Chưa chọn') AS payment_method,
    CASE 
        WHEN p.payment_status = 'SUCCESS' AND (
            SELECT IFNULL(SUM(r.amount), 0) FROM Payments r 
            WHERE r.order_id = o.order_id 
              AND r.transaction_type = 'REFUND' 
              AND r.payment_status = 'SUCCESS'
        ) >= p.amount THEN 'REFUNDED'
        WHEN p.payment_status = 'SUCCESS' AND (
            SELECT IFNULL(SUM(r.amount), 0) FROM Payments r 
            WHERE r.order_id = o.order_id 
              AND r.transaction_type = 'REFUND' 
              AND r.payment_status = 'SUCCESS'
        ) > 0 THEN 'PARTIAL_REFUND'
        WHEN p.payment_status = 'SUCCESS' THEN 'PAID'
        WHEN p.payment_status = 'FAILED' THEN 'FAILED'
        ELSE 'UNPAID'
    END AS payment_status,
    o.order_date
FROM Orders o
JOIN Users u ON o.user_id = u.user_id
LEFT JOIN Users s ON o.staff_id = s.user_id
LEFT JOIN Payments p ON p.payment_id = (
    SELECT payment_id FROM Payments 
    WHERE order_id = o.order_id AND transaction_type = 'PAYMENT'
    ORDER BY payment_id DESC LIMIT 1
);

-- ============================================================================
-- PHẦN 3: FUNCTION, TRIGGER, STORED PROCEDURE & TRANSACTION
-- ============================================================================
DELIMITER //

-- 1. FUNCTION: Tính tổng tiền hiện tại trong giỏ hàng của một user
CREATE FUNCTION fn_GetCartTotal(p_user_id INT)
RETURNS DECIMAL(12, 2)
READS SQL DATA
BEGIN
    DECLARE v_total DECIMAL(12, 2);
    SELECT IFNULL(SUM(cd.quantity * f.price), 0) INTO v_total
    FROM Cart c
    JOIN Cart_Details cd ON c.cart_id = cd.cart_id
    JOIN Foods f ON cd.food_id = f.food_id
    WHERE c.user_id = p_user_id;
    
    RETURN v_total;
END //

-- 2. TRIGGER (BEFORE INSERT): Kiểm tra món ăn có đang mở bán hay không
CREATE TRIGGER trg_Before_Insert_Order_Detail
BEFORE INSERT ON Order_Details
FOR EACH ROW
BEGIN
    DECLARE v_status VARCHAR(20);
    
    SELECT status INTO v_status 
    FROM Foods WHERE food_id = NEW.food_id;
    
    IF v_status IS NULL OR v_status <> 'AVAILABLE' THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = 'Loi: Mon an nay hien dang tam het hoac ngung phuc vu!';
    END IF;
END //

-- 3. TRIGGER (AFTER INSERT): Tự động cộng tổng tiền vào Orders
CREATE TRIGGER trg_After_Insert_Order_Detail
AFTER INSERT ON Order_Details
FOR EACH ROW
BEGIN
    UPDATE Orders 
    SET total_amount = total_amount + NEW.subtotal 
    WHERE order_id = NEW.order_id;
END //

-- 4. TRIGGER (AFTER UPDATE & AFTER DELETE): Đồng bộ tổng tiền khi sửa/xóa món trong đơn
CREATE TRIGGER trg_After_Update_Order_Detail
AFTER UPDATE ON Order_Details
FOR EACH ROW
BEGIN
    UPDATE Orders 
    SET total_amount = total_amount - OLD.subtotal + NEW.subtotal 
    WHERE order_id = NEW.order_id;
END //

CREATE TRIGGER trg_After_Delete_Order_Detail
AFTER DELETE ON Order_Details
FOR EACH ROW
BEGIN
    UPDATE Orders 
    SET total_amount = GREATEST(0, total_amount - OLD.subtotal)
    WHERE order_id = OLD.order_id;
END //

-- 5. TRIGGER (AFTER UPDATE trên Orders): Ghi log lịch sử đổi trạng thái đơn hàng
CREATE TRIGGER trg_After_Update_Order_Status
AFTER UPDATE ON Orders
FOR EACH ROW
BEGIN
    IF OLD.status <> NEW.status THEN
        INSERT INTO Transactions_Log (order_id, action, description)
        VALUES (
            NEW.order_id, 
            'STATUS_CHANGED', 
            CONCAT('Đơn hàng #', NEW.order_id, ' chuyển từ ', OLD.status, ' sang ', NEW.status)
        );
    END IF;
END //

-- 6. STORED PROCEDURE: Chốt đơn từ Giỏ hàng (All-or-Nothing)
CREATE PROCEDURE sp_Checkout_Cart(
    IN p_user_id INT,
    IN p_payment_method ENUM('CASH', 'MOMO', 'BANK_TRANSFER')
)
BEGIN
    DECLARE v_cart_id INT;
    DECLARE v_new_order_id INT;
    DECLARE v_item_count INT;
    DECLARE v_user_status VARCHAR(20);
    
    DECLARE v_done INT DEFAULT FALSE;
    DECLARE v_food_id INT;
    DECLARE v_quantity INT;
    DECLARE v_price DECIMAL(12, 2);

    DECLARE cur_cart CURSOR FOR 
        SELECT cd.food_id, cd.quantity, f.price
        FROM Cart_Details cd
        JOIN Foods f ON cd.food_id = f.food_id
        WHERE cd.cart_id = v_cart_id;

    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = TRUE;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;
        -- Kiểm tra tài khoản người dùng
        SELECT status INTO v_user_status FROM Users WHERE user_id = p_user_id;
        IF v_user_status IS NULL OR v_user_status = 'LOCKED' THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Loi: Tai khoan khong ton tai hoac da bi khoa!';
        END IF;

        SELECT cart_id INTO v_cart_id FROM Cart WHERE user_id = p_user_id;
        SELECT COUNT(*) INTO v_item_count FROM Cart_Details WHERE cart_id = v_cart_id;

        IF v_cart_id IS NULL OR v_item_count = 0 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Loi: Gio hang dang trong!';
        END IF;

        -- Bước 1: Tạo đơn hàng mới
        INSERT INTO Orders (user_id, status) VALUES (p_user_id, 'PENDING');
        SET v_new_order_id = LAST_INSERT_ID();

        -- Bước 2: Duyệt từng món và thêm vào chi tiết đơn hàng
        OPEN cur_cart;
        read_loop: LOOP
            FETCH cur_cart INTO v_food_id, v_quantity, v_price;
            IF v_done THEN
                LEAVE read_loop;
            END IF;

            INSERT INTO Order_Details (order_id, food_id, quantity, price)
            VALUES (v_new_order_id, v_food_id, v_quantity, v_price);
        END LOOP;
        CLOSE cur_cart;

        -- Bước 3: Tạo thông tin thanh toán khởi tạo
        INSERT INTO Payments (order_id, transaction_type, payment_method, amount, payment_status)
        SELECT v_new_order_id, 'PAYMENT', p_payment_method, total_amount, 'PENDING'
        FROM Orders WHERE order_id = v_new_order_id;

        -- Bước 4: Ghi nhật ký khởi tạo đơn
        INSERT INTO Transactions_Log (order_id, action, description)
        VALUES (v_new_order_id, 'ORDER_CREATED', 'Tạo đơn hàng thành công từ giỏ hàng');

        -- Bước 5: Làm trống giỏ hàng
        DELETE FROM Cart_Details WHERE cart_id = v_cart_id;
    COMMIT;
END //

-- 7. STORED PROCEDURE: Nhân viên xác nhận thanh toán và hoàn tất đơn hàng
CREATE PROCEDURE sp_Confirm_Payment_And_Complete(
    IN p_order_id INT,
    IN p_staff_id INT,
    IN p_transaction_code VARCHAR(100)
)
BEGIN
    DECLARE v_order_status VARCHAR(20);
    DECLARE v_staff_role VARCHAR(20);
    DECLARE v_payment_id INT;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;
        -- Kiểm tra quyền nhân viên (có kiểm tra IS NULL)
        SELECT role INTO v_staff_role FROM Users WHERE user_id = p_staff_id AND status = 'ACTIVE';
        IF v_staff_role IS NULL OR v_staff_role NOT IN ('STAFF', 'ADMIN') THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Loi: Nguoi xac nhan khong phai la nhan vien hop le!';
        END IF;

        -- Khóa và kiểm tra trạng thái đơn hàng
        SELECT status INTO v_order_status FROM Orders WHERE order_id = p_order_id FOR UPDATE;
        IF v_order_status IS NULL THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Loi: Don hang khong ton tai!';
        ELSEIF v_order_status IN ('CANCELLED', 'COMPLETED') THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Loi: Khong the xac nhan don hang da huy hoac da hoan tat!';
        END IF;

        -- Lấy giao dịch thanh toán gần nhất của đơn hàng
        SELECT payment_id INTO v_payment_id
        FROM Payments
        WHERE order_id = p_order_id AND transaction_type = 'PAYMENT'
        ORDER BY payment_id DESC LIMIT 1;

        IF v_payment_id IS NULL THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Loi: Khong tim thay giao dich thanh toan cua don hang!';
        END IF;

        UPDATE Payments 
        SET payment_status = 'SUCCESS', 
            payment_date = NOW(),
            transaction_code = p_transaction_code,
            processed_by = p_staff_id
        WHERE payment_id = v_payment_id;

        UPDATE Orders 
        SET status = 'COMPLETED', staff_id = p_staff_id 
        WHERE order_id = p_order_id;
    COMMIT;
END //

-- 8. STORED PROCEDURE: Hoàn tiền đơn hàng (Hỗ trợ hoàn toàn bộ hoặc hoàn nhiều phần, chống hoàn lố)
CREATE PROCEDURE sp_Refund_Order(
    IN p_order_id INT,
    IN p_staff_id INT,
    IN p_refund_amount DECIMAL(12, 2),
    IN p_refund_reason VARCHAR(255)
)
BEGIN
    DECLARE v_paid_amount DECIMAL(12, 2);
    DECLARE v_total_refunded DECIMAL(12, 2) DEFAULT 0;
    DECLARE v_remaining_amount DECIMAL(12, 2);
    DECLARE v_payment_method VARCHAR(20);
    DECLARE v_staff_role VARCHAR(20);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;
        -- Kiểm tra quyền nhân viên (có kiểm tra IS NULL)
        SELECT role INTO v_staff_role FROM Users WHERE user_id = p_staff_id AND status = 'ACTIVE';
        IF v_staff_role IS NULL OR v_staff_role NOT IN ('STAFF', 'ADMIN') THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Loi: Chi nhan vien/quan tri moi co quyen hoan tien!';
        END IF;

        -- Khóa đơn hàng để chống hoàn tiền trùng lặp đồng thời
        SELECT order_id INTO @lock_order FROM Orders WHERE order_id = p_order_id FOR UPDATE;

        SELECT amount, payment_method INTO v_paid_amount, v_payment_method
        FROM Payments
        WHERE order_id = p_order_id 
          AND transaction_type = 'PAYMENT' 
          AND payment_status = 'SUCCESS'
        ORDER BY payment_id DESC
        LIMIT 1;

        IF v_paid_amount IS NULL THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Loi: Don hang chua thanh toan thanh cong, khong the hoan tien!';
        END IF;

        -- Tính tổng số tiền đã hoàn trước đó để tránh hoàn vượt quá số tiền đã thu
        SELECT IFNULL(SUM(amount), 0) INTO v_total_refunded
        FROM Payments
        WHERE order_id = p_order_id
          AND transaction_type = 'REFUND'
          AND payment_status = 'SUCCESS';

        SET v_remaining_amount = v_paid_amount - v_total_refunded;

        IF v_remaining_amount <= 0 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Loi: Don hang nay da duoc hoan du 100% tien truoc do!';
        END IF;

        IF p_refund_amount <= 0 OR p_refund_amount > v_remaining_amount THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Loi: So tien hoan khong hop le hoac vuot qua so tien con lai co the hoan!';
        END IF;

        -- Tạo giao dịch hoàn tiền mới (Giữ nguyên giao dịch thu tiền cũ để đối soát)
        INSERT INTO Payments (
            order_id, transaction_type, payment_method, amount, 
            payment_status, refund_reason, processed_by, payment_date
        )
        VALUES (
            p_order_id, 'REFUND', v_payment_method, p_refund_amount, 
            'SUCCESS', p_refund_reason, p_staff_id, NOW()
        );

        -- Nếu tổng hoàn đã đạt 100% giá trị đơn thì chuyển trạng thái đơn sang CANCELLED
        IF (v_total_refunded + p_refund_amount) >= v_paid_amount THEN
            UPDATE Orders SET status = 'CANCELLED', staff_id = p_staff_id WHERE order_id = p_order_id;
        END IF;

        INSERT INTO Transactions_Log (order_id, action, description)
        VALUES (
            p_order_id, 
            'ORDER_REFUNDED', 
            CONCAT('Hoàn tiền ', FORMAT(p_refund_amount, 0), 'đ. Lý do: ', p_refund_reason)
        );
    COMMIT;
END //

DELIMITER ;

-- ============================================================================
-- PHẦN 4: EVENT SCHEDULER (TỰ ĐỘNG HỦY ĐƠN THANH TOÁN ONLINE QUÁ HẠN)
-- ============================================================================
SET GLOBAL event_scheduler = ON;

CREATE EVENT evt_Auto_Cancel_Unpaid_Orders
ON SCHEDULE EVERY 5 MINUTE
DO
    UPDATE Orders o
    JOIN Payments p ON o.order_id = p.order_id
    SET o.status = 'CANCELLED',
        p.payment_status = 'FAILED'
    WHERE o.status = 'PENDING' 
      AND p.transaction_type = 'PAYMENT'
      AND p.payment_status = 'PENDING'
      AND p.payment_method IN ('MOMO', 'BANK_TRANSFER')
      AND o.order_date < NOW() - INTERVAL 30 MINUTE;

-- ============================================================================
-- PHẦN 5: DỮ LIỆU MẪU & KỊCH BẢN CHẠY DEMO
-- ============================================================================
INSERT INTO Users (student_code, full_name, email, password, phone, role) VALUES
('B2101234', 'Nguyễn Văn An', 'an.b2101234@student.edu.vn', 'hashed_pw_1', '0901234567', 'STUDENT'),
(NULL, 'Trần Thu Ngân', 'ngan.staff@canteen.edu.vn', 'hashed_pw_2', '0909888777', 'STAFF'),
(NULL, 'Quản Trị Viên', 'admin@canteen.edu.vn', 'admin123', '0900000001', 'ADMIN');

INSERT INTO Categories (category_name) VALUES ('Cơm & Mì'), ('Đồ uống');

INSERT INTO Foods (category_id, food_name, price, status) VALUES
(1, 'Cơm sườn bì chả', 35000, 'AVAILABLE'),
(2, 'Trà đào cam sả', 20000, 'AVAILABLE');

-- Tạo giỏ hàng cho sinh viên số 1 và thêm món
INSERT INTO Cart (user_id) VALUES (1);
INSERT INTO Cart_Details (cart_id, food_id, quantity) VALUES (1, 1, 2), (1, 2, 1);

-- Kiểm tra tổng tiền giỏ hàng bằng Function (Kết quả: 90.000đ)
SELECT fn_GetCartTotal(1) AS tong_tien_gio_hang;

-- Chốt đơn từ giỏ hàng bằng Transaction
CALL sp_Checkout_Cart(1, 'MOMO');

-- Nhân viên số 2 xác nhận thanh toán và hoàn tất đơn hàng số 1
CALL sp_Confirm_Payment_And_Complete(1, 2, 'MOMO_TXN_998877');

-- Xem kết quả tổng hợp qua View và Nhật ký Log
SELECT * FROM vw_Order_Summary;
SELECT * FROM Transactions_Log;
