-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: cafeteria_management
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `cafeteria_management`
--

/*!40000 DROP DATABASE IF EXISTS `cafeteria_management`*/;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `cafeteria_management` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `cafeteria_management`;

--
-- Table structure for table `cart`
--

DROP TABLE IF EXISTS `cart`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cart` (
  `cart_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`cart_id`),
  UNIQUE KEY `user_id` (`user_id`),
  CONSTRAINT `cart_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cart`
--

LOCK TABLES `cart` WRITE;
/*!40000 ALTER TABLE `cart` DISABLE KEYS */;
INSERT INTO `cart` VALUES (1,1,'2026-12-03 18:03:29');
/*!40000 ALTER TABLE `cart` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cart_details`
--

DROP TABLE IF EXISTS `cart_details`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cart_details` (
  `cart_detail_id` int NOT NULL AUTO_INCREMENT,
  `cart_id` int NOT NULL,
  `food_id` int NOT NULL,
  `quantity` int NOT NULL,
  PRIMARY KEY (`cart_detail_id`),
  UNIQUE KEY `cart_id` (`cart_id`,`food_id`),
  KEY `food_id` (`food_id`),
  CONSTRAINT `cart_details_ibfk_1` FOREIGN KEY (`cart_id`) REFERENCES `cart` (`cart_id`) ON DELETE CASCADE,
  CONSTRAINT `cart_details_ibfk_2` FOREIGN KEY (`food_id`) REFERENCES `foods` (`food_id`) ON DELETE CASCADE,
  CONSTRAINT `cart_details_chk_1` CHECK ((`quantity` > 0))
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cart_details`
--

LOCK TABLES `cart_details` WRITE;
/*!40000 ALTER TABLE `cart_details` DISABLE KEYS */;
/*!40000 ALTER TABLE `cart_details` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `categories`
--

DROP TABLE IF EXISTS `categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categories` (
  `category_id` int NOT NULL AUTO_INCREMENT,
  `category_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`category_id`),
  UNIQUE KEY `category_name` (`category_name`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categories`
--

LOCK TABLES `categories` WRITE;
/*!40000 ALTER TABLE `categories` DISABLE KEYS */;
INSERT INTO `categories` VALUES (1,'Cơm & Mì'),(2,'Đồ uống');
/*!40000 ALTER TABLE `categories` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `foods`
--

DROP TABLE IF EXISTS `foods`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `foods` (
  `food_id` int NOT NULL AUTO_INCREMENT,
  `category_id` int NOT NULL,
  `food_name` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `price` decimal(12,2) NOT NULL,
  `status` enum('AVAILABLE','SOLD_OUT','DISCONTINUED') COLLATE utf8mb4_unicode_ci DEFAULT 'AVAILABLE',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`food_id`),
  KEY `category_id` (`category_id`),
  KEY `idx_food_name` (`food_name`),
  CONSTRAINT `foods_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `categories` (`category_id`) ON DELETE RESTRICT,
  CONSTRAINT `foods_chk_1` CHECK ((`price` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `foods`
--

LOCK TABLES `foods` WRITE;
/*!40000 ALTER TABLE `foods` DISABLE KEYS */;
INSERT INTO `foods` VALUES (1,1,'Cơm sườn bì chả',35000.00,'AVAILABLE','2026-12-03 18:03:29','2026-12-03 18:03:29'),(2,2,'Trà đào cam sả',20000.00,'AVAILABLE','2026-12-03 18:03:29','2026-12-03 18:03:29');
/*!40000 ALTER TABLE `foods` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_details`
--

DROP TABLE IF EXISTS `order_details`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_details` (
  `detail_id` int NOT NULL AUTO_INCREMENT,
  `order_id` int NOT NULL,
  `food_id` int NOT NULL,
  `quantity` int NOT NULL,
  `price` decimal(12,2) NOT NULL,
  `subtotal` decimal(12,2) GENERATED ALWAYS AS ((`quantity` * `price`)) STORED,
  PRIMARY KEY (`detail_id`),
  KEY `order_id` (`order_id`),
  KEY `food_id` (`food_id`),
  CONSTRAINT `order_details_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE CASCADE,
  CONSTRAINT `order_details_ibfk_2` FOREIGN KEY (`food_id`) REFERENCES `foods` (`food_id`) ON DELETE RESTRICT,
  CONSTRAINT `order_details_chk_1` CHECK ((`quantity` > 0)),
  CONSTRAINT `order_details_chk_2` CHECK ((`price` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_details`
--

LOCK TABLES `order_details` WRITE;
/*!40000 ALTER TABLE `order_details` DISABLE KEYS */;
INSERT INTO `order_details` (`detail_id`, `order_id`, `food_id`, `quantity`, `price`) VALUES (1,1,1,2,35000.00),(2,1,2,1,20000.00);
/*!40000 ALTER TABLE `order_details` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_Before_Insert_Order_Detail` BEFORE INSERT ON `order_details` FOR EACH ROW BEGIN
    DECLARE v_status VARCHAR(20);
    
    SELECT status INTO v_status 
    FROM Foods WHERE food_id = NEW.food_id;
    
    IF v_status IS NULL OR v_status <> 'AVAILABLE' THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = 'Loi: Mon an nay hien dang tam het hoac ngung phuc vu!';
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_After_Insert_Order_Detail` AFTER INSERT ON `order_details` FOR EACH ROW BEGIN
    UPDATE Orders 
    SET total_amount = total_amount + NEW.subtotal 
    WHERE order_id = NEW.order_id;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_After_Update_Order_Detail` AFTER UPDATE ON `order_details` FOR EACH ROW BEGIN
    UPDATE Orders 
    SET total_amount = total_amount - OLD.subtotal + NEW.subtotal 
    WHERE order_id = NEW.order_id;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_After_Delete_Order_Detail` AFTER DELETE ON `order_details` FOR EACH ROW BEGIN
    UPDATE Orders 
    SET total_amount = GREATEST(0, total_amount - OLD.subtotal)
    WHERE order_id = OLD.order_id;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `order_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `staff_id` int DEFAULT NULL,
  `order_date` datetime DEFAULT CURRENT_TIMESTAMP,
  `total_amount` decimal(12,2) DEFAULT '0.00',
  `status` enum('PENDING','CONFIRMED','PREPARING','COMPLETED','CANCELLED') COLLATE utf8mb4_unicode_ci DEFAULT 'PENDING',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`order_id`),
  KEY `user_id` (`user_id`),
  KEY `staff_id` (`staff_id`),
  KEY `idx_order_status_date` (`status`,`order_date`),
  CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT,
  CONSTRAINT `orders_ibfk_2` FOREIGN KEY (`staff_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL,
  CONSTRAINT `orders_chk_1` CHECK ((`total_amount` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (1,1,2,'2026-12-03 18:03:29',90000.00,'COMPLETED','2026-12-03 18:03:29');
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_After_Update_Order_Status` AFTER UPDATE ON `orders` FOR EACH ROW BEGIN
    IF OLD.status <> NEW.status THEN
        INSERT INTO Transactions_Log (order_id, action, description)
        VALUES (
            NEW.order_id, 
            'STATUS_CHANGED', 
            CONCAT('Đơn hàng #', NEW.order_id, ' chuyển từ ', OLD.status, ' sang ', NEW.status)
        );
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `payments`
--

DROP TABLE IF EXISTS `payments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payments` (
  `payment_id` int NOT NULL AUTO_INCREMENT,
  `order_id` int NOT NULL,
  `transaction_type` enum('PAYMENT','REFUND') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PAYMENT',
  `payment_method` enum('CASH','MOMO','BANK_TRANSFER') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'CASH',
  `amount` decimal(12,2) NOT NULL,
  `payment_status` enum('PENDING','SUCCESS','FAILED') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PENDING',
  `transaction_code` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `refund_reason` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `processed_by` int DEFAULT NULL,
  `payment_date` datetime DEFAULT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`payment_id`),
  KEY `order_id` (`order_id`),
  KEY `processed_by` (`processed_by`),
  CONSTRAINT `payments_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE CASCADE,
  CONSTRAINT `payments_ibfk_2` FOREIGN KEY (`processed_by`) REFERENCES `users` (`user_id`) ON DELETE SET NULL,
  CONSTRAINT `payments_chk_1` CHECK ((`amount` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `payments`
--

LOCK TABLES `payments` WRITE;
/*!40000 ALTER TABLE `payments` DISABLE KEYS */;
INSERT INTO `payments` VALUES (1,1,'PAYMENT','MOMO',90000.00,'SUCCESS','MOMO_TXN_998877',NULL,2,'2026-12-03 18:03:29','2026-12-03 18:03:29');
/*!40000 ALTER TABLE `payments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `transactions_log`
--

DROP TABLE IF EXISTS `transactions_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `transactions_log` (
  `log_id` int NOT NULL AUTO_INCREMENT,
  `order_id` int DEFAULT NULL,
  `action` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text COLLATE utf8mb4_unicode_ci,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`log_id`),
  KEY `order_id` (`order_id`),
  CONSTRAINT `transactions_log_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `transactions_log`
--

LOCK TABLES `transactions_log` WRITE;
/*!40000 ALTER TABLE `transactions_log` DISABLE KEYS */;
INSERT INTO `transactions_log` VALUES (1,1,'ORDER_CREATED','Tạo đơn hàng thành công từ giỏ hàng','2026-12-03 18:03:29'),(2,1,'STATUS_CHANGED','Đơn hàng #1 chuyển từ PENDING sang COMPLETED','2026-12-03 18:03:29');
/*!40000 ALTER TABLE `transactions_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `user_id` int NOT NULL AUTO_INCREMENT,
  `student_code` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `full_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `phone` varchar(15) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `role` enum('STUDENT','STAFF','ADMIN') COLLATE utf8mb4_unicode_ci DEFAULT 'STUDENT',
  `status` enum('ACTIVE','LOCKED') COLLATE utf8mb4_unicode_ci DEFAULT 'ACTIVE',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `email` (`email`),
  UNIQUE KEY `student_code` (`student_code`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'B2101234','Nguyễn Văn An','an.b2101234@student.edu.vn','hashed_pw_1','0901234567','STUDENT','ACTIVE','2026-12-03 18:03:29','2026-12-03 18:03:29'),(2,NULL,'Trần Thu Ngân','ngan.staff@canteen.edu.vn','hashed_pw_2','0909888777','STAFF','ACTIVE','2026-12-03 18:03:29','2026-12-03 18:03:29'),(3,NULL,'Quản Trị Viên','admin@canteen.edu.vn','admin123','0900000001','ADMIN','ACTIVE','2026-12-03 18:03:29','2026-12-03 18:03:29');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Temporary view structure for view `vw_order_summary`
--

DROP TABLE IF EXISTS `vw_order_summary`;
/*!50001 DROP VIEW IF EXISTS `vw_order_summary`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `vw_order_summary` AS SELECT 
 1 AS `order_id`,
 1 AS `student_code`,
 1 AS `customer_name`,
 1 AS `staff_name`,
 1 AS `total_amount`,
 1 AS `order_status`,
 1 AS `payment_method`,
 1 AS `payment_status`,
 1 AS `order_date`*/;
SET character_set_client = @saved_cs_client;

--
-- Dumping events for database 'cafeteria_management'
--
/*!50106 SET @save_time_zone= @@TIME_ZONE */ ;
/*!50106 DROP EVENT IF EXISTS `evt_Auto_Cancel_Unpaid_Orders` */;
DELIMITER ;;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;;
/*!50003 SET character_set_client  = utf8mb4 */ ;;
/*!50003 SET character_set_results = utf8mb4 */ ;;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;;
/*!50003 SET @saved_time_zone      = @@time_zone */ ;;
/*!50003 SET time_zone             = 'SYSTEM' */ ;;
/*!50106 CREATE*/ /*!50117 DEFINER=`root`@`localhost`*/ /*!50106 EVENT `evt_Auto_Cancel_Unpaid_Orders` ON SCHEDULE EVERY 5 MINUTE STARTS '2026-12-03 18:03:29' ON COMPLETION NOT PRESERVE ENABLE DO UPDATE Orders o
    JOIN Payments p ON o.order_id = p.order_id
    SET o.status = 'CANCELLED',
        p.payment_status = 'FAILED'
    WHERE o.status = 'PENDING' 
      AND p.transaction_type = 'PAYMENT'
      AND p.payment_status = 'PENDING'
      AND p.payment_method IN ('MOMO', 'BANK_TRANSFER')
      AND o.order_date < NOW() - INTERVAL 30 MINUTE */ ;;
/*!50003 SET time_zone             = @saved_time_zone */ ;;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;;
/*!50003 SET character_set_client  = @saved_cs_client */ ;;
/*!50003 SET character_set_results = @saved_cs_results */ ;;
/*!50003 SET collation_connection  = @saved_col_connection */ ;;
DELIMITER ;
/*!50106 SET TIME_ZONE= @save_time_zone */ ;

--
-- Dumping routines for database 'cafeteria_management'
--
/*!50003 DROP FUNCTION IF EXISTS `fn_GetCartTotal` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` FUNCTION `fn_GetCartTotal`(p_user_id INT) RETURNS decimal(12,2)
    READS SQL DATA
BEGIN
    DECLARE v_total DECIMAL(12, 2);
    SELECT IFNULL(SUM(cd.quantity * f.price), 0) INTO v_total
    FROM Cart c
    JOIN Cart_Details cd ON c.cart_id = cd.cart_id
    JOIN Foods f ON cd.food_id = f.food_id
    WHERE c.user_id = p_user_id;
    
    RETURN v_total;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_Checkout_Cart` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_Checkout_Cart`(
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

        INSERT INTO Payments (order_id, transaction_type, payment_method, amount, payment_status)
        SELECT v_new_order_id, 'PAYMENT', p_payment_method, total_amount, 'PENDING'
        FROM Orders WHERE order_id = v_new_order_id;

        INSERT INTO Transactions_Log (order_id, action, description)
        VALUES (v_new_order_id, 'ORDER_CREATED', 'Tạo đơn hàng thành công từ giỏ hàng');

        DELETE FROM Cart_Details WHERE cart_id = v_cart_id;
    COMMIT;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_Confirm_Payment_And_Complete` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_Confirm_Payment_And_Complete`(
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
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_Refund_Order` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_Refund_Order`(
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
        SELECT role INTO v_staff_role FROM Users WHERE user_id = p_staff_id AND status = 'ACTIVE';
        IF v_staff_role IS NULL OR v_staff_role NOT IN ('STAFF', 'ADMIN') THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Loi: Chi nhan vien/quan tri moi co quyen hoan tien!';
        END IF;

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
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Current Database: `cafeteria_management`
--

USE `cafeteria_management`;

--
-- Final view structure for view `vw_order_summary`
--

/*!50001 DROP VIEW IF EXISTS `vw_order_summary`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `vw_order_summary` AS select `o`.`order_id` AS `order_id`,`u`.`student_code` AS `student_code`,`u`.`full_name` AS `customer_name`,ifnull(`s`.`full_name`,'Chưa phân công') AS `staff_name`,`o`.`total_amount` AS `total_amount`,`o`.`status` AS `order_status`,ifnull(`p`.`payment_method`,'Chưa chọn') AS `payment_method`,(case when ((`p`.`payment_status` = 'SUCCESS') and ((select ifnull(sum(`r`.`amount`),0) from `payments` `r` where ((`r`.`order_id` = `o`.`order_id`) and (`r`.`transaction_type` = 'REFUND') and (`r`.`payment_status` = 'SUCCESS'))) >= `p`.`amount`)) then 'REFUNDED' when ((`p`.`payment_status` = 'SUCCESS') and ((select ifnull(sum(`r`.`amount`),0) from `payments` `r` where ((`r`.`order_id` = `o`.`order_id`) and (`r`.`transaction_type` = 'REFUND') and (`r`.`payment_status` = 'SUCCESS'))) > 0)) then 'PARTIAL_REFUND' when (`p`.`payment_status` = 'SUCCESS') then 'PAID' when (`p`.`payment_status` = 'FAILED') then 'FAILED' else 'UNPAID' end) AS `payment_status`,`o`.`order_date` AS `order_date` from (((`orders` `o` join `users` `u` on((`o`.`user_id` = `u`.`user_id`))) left join `users` `s` on((`o`.`staff_id` = `s`.`user_id`))) left join `payments` `p` on((`p`.`payment_id` = (select `payments`.`payment_id` from `payments` where ((`payments`.`order_id` = `o`.`order_id`) and (`payments`.`transaction_type` = 'PAYMENT')) order by `payments`.`payment_id` desc limit 1)))) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-03 22:09:58
