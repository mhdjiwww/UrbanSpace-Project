-- ==========================================================
-- Database: urbanspace
-- Hasil migrasi skema & seeder dari proyek Laravel nugas-space
-- Siap di-import langsung di phpMyAdmin (MySQL / MariaDB)
-- ==========================================================

CREATE DATABASE IF NOT EXISTS `urbanspace`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `urbanspace`;

-- ----------------------------------------------------------
-- 1. Tabel users
-- ----------------------------------------------------------
DROP TABLE IF EXISTS `booking_notifications`;
DROP TABLE IF EXISTS `bookings`;
DROP TABLE IF EXISTS `spaces`;
DROP TABLE IF EXISTS `users`;

CREATE TABLE `users` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(255) NOT NULL,
  `email` VARCHAR(255) NOT NULL,
  `email_verified_at` TIMESTAMP NULL DEFAULT NULL,
  `password` VARCHAR(255) NOT NULL,
  `role` VARCHAR(50) NOT NULL DEFAULT 'customer', -- 'customer' / 'staff'
  `phone` VARCHAR(50) NULL DEFAULT NULL,
  `points` INT UNSIGNED NOT NULL DEFAULT 0,
  `remember_token` VARCHAR(100) NULL DEFAULT NULL,
  `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `users_email_unique` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------
-- 2. Tabel spaces
-- ----------------------------------------------------------
CREATE TABLE `spaces` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `unit_id` VARCHAR(50) NOT NULL,     -- '1'..'85', 'MR-1'..'MR-3'
  `code` VARCHAR(50) NOT NULL,        -- 'M-01'..'M-85', 'MR-1'..'MR-3'
  `name` VARCHAR(255) NOT NULL,
  `category` VARCHAR(100) NOT NULL,   -- 'Individual Desk' / 'Meeting Room'
  `floor` VARCHAR(100) NOT NULL,      -- 'Lantai 1 - Non-Smoking', dll.
  `price` INT UNSIGNED NOT NULL,
  `status` VARCHAR(50) NOT NULL DEFAULT 'available', -- available / occupied / maintenance
  `facilities` TEXT NULL,
  `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `spaces_unit_id_unique` (`unit_id`),
  UNIQUE KEY `spaces_code_unique` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------
-- 3. Tabel bookings
-- ----------------------------------------------------------
CREATE TABLE `bookings` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `booking_code` VARCHAR(100) NOT NULL,
  `user_id` BIGINT UNSIGNED NULL DEFAULT NULL,
  `space_id` BIGINT UNSIGNED NOT NULL,
  `customer_name` VARCHAR(255) NOT NULL,
  `customer_phone` VARCHAR(50) NOT NULL,
  `customer_email` VARCHAR(255) NULL DEFAULT NULL,
  `booking_date` DATE NOT NULL,
  `start_time` TIME NOT NULL,
  `end_time` TIME NOT NULL,
  `duration` INT UNSIGNED NOT NULL,
  `unit_price` INT UNSIGNED NOT NULL DEFAULT 0,
  `total_price` INT UNSIGNED NOT NULL,
  `points_used` INT UNSIGNED NOT NULL DEFAULT 0,
  `points_refunded` TINYINT(1) NOT NULL DEFAULT 0,
  `points_earned` INT UNSIGNED NOT NULL DEFAULT 0,
  `payment_method` VARCHAR(50) NOT NULL,            -- 'cash' / 'noncash'
  `payment_provider` VARCHAR(100) NULL DEFAULT NULL,
  `snap_token` VARCHAR(255) NULL DEFAULT NULL,
  `status` VARCHAR(50) NOT NULL DEFAULT 'pending_payment', -- pending_payment, waiting_verification, verified, cancelled
  `expires_at` TIMESTAMP NULL DEFAULT NULL,
  `verified_at` TIMESTAMP NULL DEFAULT NULL,
  `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `bookings_booking_code_unique` (`booking_code`),
  KEY `bookings_user_id_foreign` (`user_id`),
  KEY `bookings_space_id_foreign` (`space_id`),
  CONSTRAINT `bookings_user_id_foreign`
    FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL,
  CONSTRAINT `bookings_space_id_foreign`
    FOREIGN KEY (`space_id`) REFERENCES `spaces` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------
-- 4. Tabel booking_notifications
-- ----------------------------------------------------------
CREATE TABLE `booking_notifications` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `booking_id` BIGINT UNSIGNED NULL DEFAULT NULL,
  `type` VARCHAR(50) NOT NULL,        -- 'info' / 'warning' / 'success'
  `title` VARCHAR(255) NOT NULL,
  `description` TEXT NOT NULL,
  `is_read` TINYINT(1) NOT NULL DEFAULT 0,
  `read_at` TIMESTAMP NULL DEFAULT NULL,
  `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `booking_notifications_user_id_foreign` (`user_id`),
  KEY `booking_notifications_booking_id_foreign` (`booking_id`),
  CONSTRAINT `booking_notifications_user_id_foreign`
    FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `booking_notifications_booking_id_foreign`
    FOREIGN KEY (`booking_id`) REFERENCES `bookings` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------
-- 5. Data Awal: users (dari UserSeeder.php)
-- Catatan: password di bawah masih plain-text agar mudah dites;
-- nanti akan kita sesuaikan dengan hashing di AuthServlet (jBCrypt / SHA-256).
-- ----------------------------------------------------------
INSERT INTO `users` (`name`, `email`, `password`, `role`, `phone`, `points`) VALUES
('Admin Urban Space', 'admin@gmail.com', 'AdminUrban#2026', 'staff', '081234567890', 0),
('Demo Customer Urban Space', 'customer@urbanspace.test', 'Customer12345!', 'customer', '081234567891', 0);

-- ----------------------------------------------------------
-- 6. Data Awal: spaces (88 unit, dari SpaceSeeder.php)
-- ----------------------------------------------------------
INSERT INTO `spaces` (`unit_id`, `code`, `name`, `category`, `floor`, `price`, `status`, `facilities`) VALUES
-- Lantai 1 - Non-Smoking (Meja 1 - 39)
('1', 'M-01', 'Meja 1', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('2', 'M-02', 'Meja 2', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('3', 'M-03', 'Meja 3', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('4', 'M-04', 'Meja 4', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('5', 'M-05', 'Meja 5', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('6', 'M-06', 'Meja 6', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('7', 'M-07', 'Meja 7', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('8', 'M-08', 'Meja 8', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('9', 'M-09', 'Meja 9', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('10', 'M-10', 'Meja 10', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('11', 'M-11', 'Meja 11', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('12', 'M-12', 'Meja 12', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('13', 'M-13', 'Meja 13', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('14', 'M-14', 'Meja 14', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('15', 'M-15', 'Meja 15', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('16', 'M-16', 'Meja 16', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('17', 'M-17', 'Meja 17', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('18', 'M-18', 'Meja 18', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('19', 'M-19', 'Meja 19', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('20', 'M-20', 'Meja 20', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('21', 'M-21', 'Meja 21', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('22', 'M-22', 'Meja 22', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('23', 'M-23', 'Meja 23', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('24', 'M-24', 'Meja 24', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('25', 'M-25', 'Meja 25', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('26', 'M-26', 'Meja 26', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('27', 'M-27', 'Meja 27', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('28', 'M-28', 'Meja 28', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('29', 'M-29', 'Meja 29', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('30', 'M-30', 'Meja 30', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('31', 'M-31', 'Meja 31', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('32', 'M-32', 'Meja 32', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('33', 'M-33', 'Meja 33', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('34', 'M-34', 'Meja 34', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('35', 'M-35', 'Meja 35', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('36', 'M-36', 'Meja 36', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('37', 'M-37', 'Meja 37', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('38', 'M-38', 'Meja 38', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),
('39', 'M-39', 'Meja 39', 'Individual Desk', 'Lantai 1 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Lampu Baca'),

-- Lantai 1 - Non-Smoking (Meeting Room MR-1 s/d MR-3)
('MR-1', 'MR-1', 'Meeting Room 1', 'Meeting Room', 'Lantai 1 - Non-Smoking', 40000, 'available', 'Wi-Fi Cepat, Smart TV/Proyektor, Whiteboard, Stop Kontak, AC, Kapasitas 6-8 Orang'),
('MR-2', 'MR-2', 'Meeting Room 2', 'Meeting Room', 'Lantai 1 - Non-Smoking', 40000, 'available', 'Wi-Fi Cepat, Smart TV/Proyektor, Whiteboard, Stop Kontak, AC, Kapasitas 6-8 Orang'),
('MR-3', 'MR-3', 'Meeting Room 3', 'Meeting Room', 'Lantai 1 - Non-Smoking', 40000, 'available', 'Wi-Fi Cepat, Smart TV/Proyektor, Whiteboard, Stop Kontak, AC, Kapasitas 6-8 Orang'),

-- Lantai 2 - Non-Smoking (Meja 40 - 62)
('40', 'M-40', 'Meja 40', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),
('41', 'M-41', 'Meja 41', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),
('42', 'M-42', 'Meja 42', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),
('43', 'M-43', 'Meja 43', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),
('44', 'M-44', 'Meja 44', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),
('45', 'M-45', 'Meja 45', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),
('46', 'M-46', 'Meja 46', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),
('47', 'M-47', 'Meja 47', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),
('48', 'M-48', 'Meja 48', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),
('49', 'M-49', 'Meja 49', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),
('50', 'M-50', 'Meja 50', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),
('51', 'M-51', 'Meja 51', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),
('52', 'M-52', 'Meja 52', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),
('53', 'M-53', 'Meja 53', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),
('54', 'M-54', 'Meja 54', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),
('55', 'M-55', 'Meja 55', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),
('56', 'M-56', 'Meja 56', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),
('57', 'M-57', 'Meja 57', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),
('58', 'M-58', 'Meja 58', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),
('59', 'M-59', 'Meja 59', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),
('60', 'M-60', 'Meja 60', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),
('61', 'M-61', 'Meja 61', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),
('62', 'M-62', 'Meja 62', 'Individual Desk', 'Lantai 2 - Non-Smoking', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Quiet Zone'),

-- Lantai 2 - Smoking Indoor (Meja 63 - 85)
('63', 'M-63', 'Meja 63', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor'),
('64', 'M-64', 'Meja 64', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor'),
('65', 'M-65', 'Meja 65', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor'),
('66', 'M-66', 'Meja 66', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor'),
('67', 'M-67', 'Meja 67', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor'),
('68', 'M-68', 'Meja 68', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor'),
('69', 'M-69', 'Meja 69', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor'),
('70', 'M-70', 'Meja 70', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor'),
('71', 'M-71', 'Meja 71', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor'),
('72', 'M-72', 'Meja 72', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor'),
('73', 'M-73', 'Meja 73', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor'),
('74', 'M-74', 'Meja 74', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor'),
('75', 'M-75', 'Meja 75', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor'),
('76', 'M-76', 'Meja 76', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor'),
('77', 'M-77', 'Meja 77', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor'),
('78', 'M-78', 'Meja 78', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor'),
('79', 'M-79', 'Meja 79', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor'),
('80', 'M-80', 'Meja 80', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor'),
('81', 'M-81', 'Meja 81', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor'),
('82', 'M-82', 'Meja 82', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor'),
('83', 'M-83', 'Meja 83', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor'),
('84', 'M-84', 'Meja 84', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor'),
('85', 'M-85', 'Meja 85', 'Individual Desk', 'Lantai 2 - Smoking Indoor', 15000, 'available', 'Wi-Fi Cepat, Stop Kontak, AC, Exhaust Fan, Area Merokok Indoor');
