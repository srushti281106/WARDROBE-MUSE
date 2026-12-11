-- =============================================================================
-- WARDROBE MUSE — SMART LOCAL FASHION MARKETPLACE
-- Master Consolidated MySQL / MariaDB Database Setup Script
-- =============================================================================
-- Authoritative Single SQL File: D:\UDP\wardrobe_muse\wardrobe_muse.sql
-- Compatible with: XAMPP MariaDB 10.4+ / MySQL 8.0+ & phpMyAdmin
-- Safe & Non-Destructive:
--   * Does NOT contain DROP DATABASE or DROP TABLE statements.
--   * Uses CREATE DATABASE IF NOT EXISTS, CREATE TABLE IF NOT EXISTS, and
--     INSERT IGNORE so it executes cleanly on a fresh database AND safely on an
--     existing database without destroying live records.
-- Contains All 23 Application Tables:
--   1.  local_store           13. order_item
--   2.  users                 14. order_tracking
--   3.  address               15. delivery
--   4.  category              16. payments (UPI Demo PAID_DEMO + COD PENDING/PAID)
--   5.  product               17. invoice  (Tax / Demo UPI / COD Bills)
--   6.  store_product         18. offers   (Coupons & Promo Offers)
--   7.  delivery_partner      19. coupon_usage
--   8.  wishlist              20. style_recommendation
--   9.  wishlist_item         21. size_recommendation
--   10. cart                  22. virtual_try_on
--   11. cart_item             23. contact_message
--   12. orders
-- Default Password for all seeded demo accounts: password123 (BCrypt secured)
-- =============================================================================

-- =============================================================================
-- SECTION 1: DATABASE CREATION & SELECTION
-- =============================================================================
CREATE DATABASE IF NOT EXISTS `wardrobe_muse`
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE `wardrobe_muse`;

SET NAMES utf8mb4;

-- =============================================================================
-- SECTION 2: CORE REFERENCE, BOUTIQUE, USER & CATALOG TABLES (Tables 1–7)
-- =============================================================================

-- 1. LOCAL_STORE (Partner Boutiques)
CREATE TABLE IF NOT EXISTS `local_store` (
    `id` INT(11) NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(150) NOT NULL,
    `address` VARCHAR(255) NOT NULL,
    `city` VARCHAR(50) NOT NULL DEFAULT 'Mumbai',
    `pincode` VARCHAR(10) NOT NULL DEFAULT '400001',
    `phone` VARCHAR(25) NOT NULL,
    `distance_km` DECIMAL(3,1) NOT NULL DEFAULT 2.0,
    `status` VARCHAR(50) NOT NULL DEFAULT 'Open Now',
    `prep_time_mins` INT(11) NOT NULL DEFAULT 8,
    `express_available` TINYINT(1) NOT NULL DEFAULT 1,
    `store_id` INT(11) DEFAULT NULL,
    `owner_name` VARCHAR(100) DEFAULT 'Store Owner',
    `email` VARCHAR(100) DEFAULT 'boutique@wardrobemuse.com',
    `latitude` DECIMAL(10,6) DEFAULT 18.922000,
    `longitude` DECIMAL(10,6) DEFAULT 72.834700,
    `manager_user_id` INT(11) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_local_store_manager` (`manager_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. USERS (Customers, Boutique Managers, Delivery Partners, Administrators)
CREATE TABLE IF NOT EXISTS `users` (
    `id` INT(11) NOT NULL AUTO_INCREMENT,
    `first_name` VARCHAR(60) NOT NULL,
    `last_name` VARCHAR(60) DEFAULT NULL,
    `email` VARCHAR(120) NOT NULL,
    `phone` VARCHAR(25) DEFAULT NULL,
    `password` VARCHAR(255) NOT NULL,
    `role` VARCHAR(30) NOT NULL DEFAULT 'customer',
    `nearest_boutique_id` INT(11) DEFAULT 1,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `profile_image` LONGTEXT DEFAULT NULL,
    `user_id` INT(11) DEFAULT NULL,
    `full_name` VARCHAR(100) DEFAULT NULL,
    `status` VARCHAR(20) NOT NULL DEFAULT 'Active',
    PRIMARY KEY (`id`),
    UNIQUE KEY `email` (`email`),
    KEY `nearest_boutique_id` (`nearest_boutique_id`),
    KEY `idx_users_role` (`role`),
    CONSTRAINT `users_ibfk_1` FOREIGN KEY (`nearest_boutique_id`) REFERENCES `local_store` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. ADDRESS (Customer Saved Delivery Addresses)
CREATE TABLE IF NOT EXISTS `address` (
    `id` INT(11) NOT NULL AUTO_INCREMENT,
    `user_id` INT(11) NOT NULL,
    `title` VARCHAR(50) NOT NULL DEFAULT 'Home',
    `full_name` VARCHAR(120) DEFAULT NULL,
    `phone` VARCHAR(20) DEFAULT NULL,
    `house_no` VARCHAR(100) DEFAULT NULL,
    `street_area` VARCHAR(255) DEFAULT NULL,
    `landmark` VARCHAR(150) DEFAULT NULL,
    `address_line` VARCHAR(255) NOT NULL,
    `city` VARCHAR(50) NOT NULL DEFAULT 'Mumbai',
    `state` VARCHAR(80) DEFAULT NULL,
    `pincode` VARCHAR(10) NOT NULL DEFAULT '400001',
    `is_primary` TINYINT(1) NOT NULL DEFAULT 0,
    `address_id` INT(11) DEFAULT NULL,
    `latitude` DECIMAL(10,6) DEFAULT 18.922000,
    `longitude` DECIMAL(10,6) DEFAULT 72.834700,
    `is_default` TINYINT(1) DEFAULT 0,
    `updated_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `user_id` (`user_id`),
    CONSTRAINT `address_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. CATEGORY (Garment & Accessory Categories)
CREATE TABLE IF NOT EXISTS `category` (
    `id` INT(11) NOT NULL AUTO_INCREMENT,
    `code` VARCHAR(50) NOT NULL,
    `name` VARCHAR(100) NOT NULL,
    `description` VARCHAR(255) DEFAULT NULL,
    `category_id` INT(11) DEFAULT NULL,
    `status` VARCHAR(30) DEFAULT 'Active',
    PRIMARY KEY (`id`),
    UNIQUE KEY `code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. PRODUCT (Master Product Catalog)
CREATE TABLE IF NOT EXISTS `product` (
    `id` INT(11) NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(180) NOT NULL,
    `brand` VARCHAR(100) NOT NULL,
    `category_code` VARCHAR(50) NOT NULL,
    `style` VARCHAR(100) DEFAULT NULL,
    `color` VARCHAR(100) DEFAULT NULL,
    `price` DECIMAL(10,2) NOT NULL,
    `old_price` DECIMAL(10,2) DEFAULT NULL,
    `discount` VARCHAR(25) DEFAULT NULL,
    `rating` DECIMAL(2,1) NOT NULL DEFAULT 4.8,
    `reviews_count` INT(11) NOT NULL DEFAULT 0,
    `description` TEXT DEFAULT NULL,
    `image_url` VARCHAR(255) NOT NULL,
    `images_json` TEXT DEFAULT NULL,
    `sizes` VARCHAR(100) NOT NULL DEFAULT 'XS,S,M,L,XL',
    `is_express` TINYINT(1) NOT NULL DEFAULT 1,
    `collection` VARCHAR(50) DEFAULT 'best',
    `badge` VARCHAR(50) DEFAULT 'BEST SELLER',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `stock` INT(11) NOT NULL DEFAULT 10,
    `product_id` INT(11) DEFAULT NULL,
    `image` VARCHAR(255) DEFAULT NULL,
    `category_id` INT(11) DEFAULT NULL,
    `colour` VARCHAR(50) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `category_code` (`category_code`),
    CONSTRAINT `product_ibfk_1` FOREIGN KEY (`category_code`) REFERENCES `category` (`code`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. STORE_PRODUCT (Per-Boutique Real-Time Inventory)
CREATE TABLE IF NOT EXISTS `store_product` (
    `id` INT(11) NOT NULL AUTO_INCREMENT,
    `product_id` INT(11) NOT NULL,
    `store_id` INT(11) NOT NULL,
    `stock_quantity` INT(11) NOT NULL DEFAULT 0,
    `store_product_id` INT(11) DEFAULT NULL,
    `size` VARCHAR(20) DEFAULT 'All Sizes',
    `stock_qty` INT(11) DEFAULT 10,
    `store_price` DECIMAL(10,2) DEFAULT NULL,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_store_product` (`product_id`, `store_id`),
    KEY `store_id` (`store_id`),
    CONSTRAINT `store_product_ibfk_1` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE,
    CONSTRAINT `store_product_ibfk_2` FOREIGN KEY (`store_id`) REFERENCES `local_store` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. DELIVERY_PARTNER (Hyperlocal Delivery Fleet Couriers)
CREATE TABLE IF NOT EXISTS `delivery_partner` (
    `id` INT(11) NOT NULL,
    `name` VARCHAR(100) NOT NULL,
    `phone` VARCHAR(25) NOT NULL,
    `vehicle` VARCHAR(50) NOT NULL,
    `rating` DECIMAL(2,1) NOT NULL DEFAULT 4.9,
    `available` TINYINT(1) NOT NULL DEFAULT 1,
    `partner_id` INT(11) DEFAULT NULL,
    `email` VARCHAR(100) DEFAULT 'rider@musedelivery.com',
    `availability` VARCHAR(20) DEFAULT 'Available',
    `vehicle_type` VARCHAR(30) DEFAULT 'EV Scooter',
    `user_id` INT(11) DEFAULT NULL,
    `delivery_area` VARCHAR(100) DEFAULT 'Downtown Core',
    `status` VARCHAR(20) NOT NULL DEFAULT 'Active',
    PRIMARY KEY (`id`),
    KEY `idx_dp_user_id` (`user_id`),
    CONSTRAINT `delivery_partner_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- SECTION 3: WISHLIST & SHOPPING CART TABLES (Tables 8–11)
-- =============================================================================

-- 8. WISHLIST (User Wishlist Header)
CREATE TABLE IF NOT EXISTS `wishlist` (
    `wishlist_id` INT(11) NOT NULL AUTO_INCREMENT,
    `user_id` INT(11) NOT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`wishlist_id`),
    UNIQUE KEY `user_id` (`user_id`),
    CONSTRAINT `wishlist_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. WISHLIST_ITEM (Saved Wishlist Garments)
CREATE TABLE IF NOT EXISTS `wishlist_item` (
    `id` INT(11) NOT NULL AUTO_INCREMENT,
    `user_id` INT(11) NOT NULL DEFAULT 1,
    `product_id` INT(11) NOT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `wishlist_item_id` INT(11) DEFAULT NULL,
    `wishlist_id` INT(11) DEFAULT NULL,
    `added_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_wishlist` (`user_id`, `product_id`),
    KEY `product_id` (`product_id`),
    CONSTRAINT `wishlist_item_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
    CONSTRAINT `wishlist_item_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 10. CART (User Shopping Bag Header)
CREATE TABLE IF NOT EXISTS `cart` (
    `cart_id` INT(11) NOT NULL AUTO_INCREMENT,
    `user_id` INT(11) NOT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`cart_id`),
    UNIQUE KEY `user_id` (`user_id`),
    CONSTRAINT `cart_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 11. CART_ITEM (Items in Shopping Bag)
CREATE TABLE IF NOT EXISTS `cart_item` (
    `id` INT(11) NOT NULL AUTO_INCREMENT,
    `user_id` INT(11) NOT NULL DEFAULT 1,
    `product_id` INT(11) NOT NULL,
    `size` VARCHAR(15) NOT NULL DEFAULT 'M',
    `color` VARCHAR(50) DEFAULT 'Classic',
    `store_id` INT(11) DEFAULT 1,
    `quantity` INT(11) NOT NULL DEFAULT 1,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `cart_item_id` INT(11) DEFAULT NULL,
    `cart_id` INT(11) DEFAULT NULL,
    `price` DECIMAL(10,2) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `user_id` (`user_id`),
    KEY `product_id` (`product_id`),
    KEY `store_id` (`store_id`),
    CONSTRAINT `cart_item_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
    CONSTRAINT `cart_item_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE,
    CONSTRAINT `cart_item_ibfk_3` FOREIGN KEY (`store_id`) REFERENCES `local_store` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- SECTION 4: ORDERS, ITEMS, TRACKING, DELIVERY, PAYMENTS & INVOICES (Tables 12–17)
-- Supports Demo UPI (PAID_DEMO) and Cash on Delivery (PENDING -> PAID)
-- =============================================================================

-- 12. ORDERS (Customer Orders with Demo UPI & COD Payment Metadata)
CREATE TABLE IF NOT EXISTS `orders` (
    `id` INT(11) NOT NULL AUTO_INCREMENT,
    `order_id` VARCHAR(50) NOT NULL,
    `user_id` INT(11) NOT NULL DEFAULT 1,
    `customer_name` VARCHAR(120) NOT NULL,
    `customer_email` VARCHAR(120) NOT NULL,
    `customer_phone` VARCHAR(25) NOT NULL,
    `delivery_address` TEXT NOT NULL,
    `payment_method` VARCHAR(50) NOT NULL DEFAULT 'COD',
    `payment_status` VARCHAR(30) NOT NULL DEFAULT 'PENDING' COMMENT 'PAID_DEMO (Demo UPI), PENDING (Uncollected COD), PAID (Collected COD), REFUNDED',
    `upi_transaction_id` VARCHAR(120) DEFAULT NULL,
    `payment_screenshot_path` VARCHAR(255) DEFAULT NULL,
    `payment_submitted_at` TIMESTAMP NULL DEFAULT NULL,
    `payment_verified_at` TIMESTAMP NULL DEFAULT NULL,
    `payment_verified_by` INT(11) DEFAULT NULL,
    `payment_rejection_reason` VARCHAR(500) DEFAULT NULL,
    `invoice_number` VARCHAR(50) DEFAULT NULL,
    `cash_collected_by` INT(11) DEFAULT NULL,
    `cash_collected_at` TIMESTAMP NULL DEFAULT NULL,
    `subtotal` DECIMAL(10,2) NOT NULL,
    `discount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `delivery_charges` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `promo_code` VARCHAR(50) DEFAULT NULL,
    `total_amount` DECIMAL(10,2) NOT NULL,
    `delivery_type` VARCHAR(80) NOT NULL DEFAULT 'Express (Target ≈20 Mins)',
    `estimated_minutes` INT(11) NOT NULL DEFAULT 20,
    `status` VARCHAR(60) NOT NULL DEFAULT 'Order Confirmed',
    `status_code` INT(11) NOT NULL DEFAULT 1,
    `store_id` INT(11) DEFAULT 1,
    `partner_id` INT(11) DEFAULT 101,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `order_code` VARCHAR(50) DEFAULT NULL,
    `order_date` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `address` VARCHAR(255) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `order_id` (`order_id`),
    KEY `user_id` (`user_id`),
    KEY `store_id` (`store_id`),
    KEY `partner_id` (`partner_id`),
    KEY `idx_orders_upi_tx` (`upi_transaction_id`),
    KEY `idx_orders_payment_status` (`payment_status`),
    CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
    CONSTRAINT `orders_ibfk_2` FOREIGN KEY (`store_id`) REFERENCES `local_store` (`id`) ON DELETE SET NULL,
    CONSTRAINT `orders_ibfk_3` FOREIGN KEY (`partner_id`) REFERENCES `delivery_partner` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 13. ORDER_ITEM (Ordered Line Items)
CREATE TABLE IF NOT EXISTS `order_item` (
    `id` INT(11) NOT NULL AUTO_INCREMENT,
    `order_id` VARCHAR(50) NOT NULL,
    `product_id` INT(11) NOT NULL,
    `product_name` VARCHAR(180) NOT NULL,
    `product_image` VARCHAR(255) NOT NULL,
    `size` VARCHAR(15) NOT NULL,
    `color` VARCHAR(50) DEFAULT NULL,
    `price` DECIMAL(10,2) NOT NULL,
    `quantity` INT(11) NOT NULL DEFAULT 1,
    `item_total` DECIMAL(10,2) NOT NULL,
    `order_item_id` INT(11) DEFAULT NULL,
    `store_id` INT(11) DEFAULT 1,
    PRIMARY KEY (`id`),
    KEY `order_id` (`order_id`),
    KEY `product_id` (`product_id`),
    CONSTRAINT `order_item_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE CASCADE,
    CONSTRAINT `order_item_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 14. ORDER_TRACKING (Live Multi-Stage Order Tracking History)
CREATE TABLE IF NOT EXISTS `order_tracking` (
    `tracking_id` INT(11) NOT NULL AUTO_INCREMENT,
    `order_id` VARCHAR(50) NOT NULL,
    `status` VARCHAR(60) NOT NULL,
    `status_code` INT(11) NOT NULL DEFAULT 1,
    `updated_by_role` VARCHAR(40) NOT NULL DEFAULT 'SYSTEM',
    `updated_by_id` INT(11) DEFAULT NULL,
    `notes` TEXT DEFAULT NULL,
    `location` VARCHAR(100) DEFAULT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`tracking_id`),
    KEY `idx_ot_order_id` (`order_id`),
    KEY `idx_ot_status` (`status`),
    CONSTRAINT `order_tracking_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 15. DELIVERY (Delivery Dispatch Records)
CREATE TABLE IF NOT EXISTS `delivery` (
    `delivery_id` INT(11) NOT NULL AUTO_INCREMENT,
    `order_id` INT(11) NOT NULL,
    `partner_id` INT(11) NOT NULL,
    `status` VARCHAR(30) NOT NULL DEFAULT 'Assigned',
    `estimated_minutes` INT(11) NOT NULL DEFAULT 20,
    `assigned_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `delivered_at` DATETIME DEFAULT NULL,
    PRIMARY KEY (`delivery_id`),
    KEY `idx_delivery_order` (`order_id`),
    KEY `idx_delivery_partner` (`partner_id`),
    CONSTRAINT `delivery_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE,
    CONSTRAINT `delivery_ibfk_2` FOREIGN KEY (`partner_id`) REFERENCES `delivery_partner` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 16. PAYMENTS (Demo UPI & Cash on Delivery Transaction Ledger)
CREATE TABLE IF NOT EXISTS `payments` (
    `id` INT(11) NOT NULL AUTO_INCREMENT,
    `payment_id` VARCHAR(100) NOT NULL,
    `order_id` VARCHAR(50) NOT NULL,
    `user_id` INT(11) DEFAULT NULL,
    `razorpay_order_id` VARCHAR(100) DEFAULT NULL,
    `razorpay_payment_id` VARCHAR(100) DEFAULT NULL,
    `razorpay_signature` VARCHAR(255) DEFAULT NULL,
    `payment_method` VARCHAR(50) NOT NULL DEFAULT 'UPI (Google Pay - Demo)',
    `upi_id` VARCHAR(100) DEFAULT NULL,
    `upi_transaction_id` VARCHAR(120) DEFAULT NULL,
    `payment_screenshot_path` VARCHAR(255) DEFAULT NULL,
    `submitted_at` TIMESTAMP NULL DEFAULT NULL,
    `verified_at` TIMESTAMP NULL DEFAULT NULL,
    `verified_by` INT(11) DEFAULT NULL,
    `rejection_reason` VARCHAR(500) DEFAULT NULL,
    `verification_note` VARCHAR(500) DEFAULT NULL,
    `amount` DECIMAL(10,2) NOT NULL,
    `currency` VARCHAR(10) NOT NULL DEFAULT 'INR',
    `status` VARCHAR(30) NOT NULL DEFAULT 'PENDING' COMMENT 'PAID_DEMO, PENDING, PAID, REFUNDED',
    `error_code` VARCHAR(100) DEFAULT NULL,
    `error_description` TEXT DEFAULT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `payment_id` (`payment_id`),
    KEY `idx_payments_order_id` (`order_id`),
    KEY `idx_payments_user_id` (`user_id`),
    KEY `idx_payments_status` (`status`),
    KEY `idx_payments_upi_tx` (`upi_transaction_id`),
    CONSTRAINT `payments_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE CASCADE,
    CONSTRAINT `payments_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 17. INVOICE (Generated Customer Bills for Demo UPI PAID_DEMO & COD Orders)
CREATE TABLE IF NOT EXISTS `invoice` (
    `id` INT(11) NOT NULL AUTO_INCREMENT,
    `invoice_number` VARCHAR(50) NOT NULL,
    `order_id` VARCHAR(50) NOT NULL,
    `user_id` INT(11) NOT NULL,
    `customer_name` VARCHAR(100) NOT NULL,
    `customer_email` VARCHAR(100) NOT NULL,
    `customer_phone` VARCHAR(20) NOT NULL,
    `delivery_address` VARCHAR(255) NOT NULL,
    `store_id` INT(11) DEFAULT 1,
    `store_name` VARCHAR(150) NOT NULL,
    `subtotal` DECIMAL(10,2) NOT NULL,
    `discount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `delivery_charges` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `tax_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `total_amount` DECIMAL(10,2) NOT NULL,
    `payment_method` VARCHAR(50) NOT NULL,
    `payment_status` VARCHAR(50) NOT NULL DEFAULT 'PENDING' COMMENT 'PAID_DEMO, PENDING, PAID, REFUNDED',
    `order_status` VARCHAR(50) NOT NULL,
    `invoice_date` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `invoice_number` (`invoice_number`),
    UNIQUE KEY `order_id` (`order_id`),
    KEY `idx_invoice_user` (`user_id`),
    KEY `idx_invoice_order` (`order_id`),
    CONSTRAINT `invoice_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE CASCADE,
    CONSTRAINT `invoice_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
    CONSTRAINT `invoice_ibfk_3` FOREIGN KEY (`store_id`) REFERENCES `local_store` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- SECTION 5: OFFERS & COUPONS TABLES (Tables 18–19)
-- =============================================================================

-- 18. OFFERS (Promotional Offers & Coupon Codes)
CREATE TABLE IF NOT EXISTS `offers` (
    `offer_id` INT(11) NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(120) NOT NULL,
    `coupon_code` VARCHAR(40) NOT NULL,
    `description` TEXT DEFAULT NULL,
    `discount_type` ENUM('PERCENTAGE','FIXED') NOT NULL DEFAULT 'PERCENTAGE',
    `discount_value` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `min_order_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `max_discount_amount` DECIMAL(10,2) DEFAULT NULL,
    `start_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `expiry_date` DATETIME NOT NULL,
    `usage_limit` INT(11) DEFAULT NULL COMMENT 'NULL = unlimited',
    `per_customer_limit` INT(11) DEFAULT NULL COMMENT 'NULL = unlimited',
    `applicable_products` LONGTEXT DEFAULT NULL COMMENT 'JSON array of product IDs, NULL = all',
    `applicable_categories` LONGTEXT DEFAULT NULL COMMENT 'JSON array of category IDs, NULL = all',
    `applicable_boutiques` LONGTEXT DEFAULT NULL COMMENT 'JSON array of store IDs, NULL = all',
    `new_customer_only` TINYINT(1) NOT NULL DEFAULT 0,
    `stackable` TINYINT(1) NOT NULL DEFAULT 0,
    `is_active` TINYINT(1) NOT NULL DEFAULT 1,
    `created_by` INT(11) DEFAULT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`offer_id`),
    UNIQUE KEY `coupon_code` (`coupon_code`),
    KEY `idx_coupon_code` (`coupon_code`),
    KEY `idx_active_dates` (`is_active`, `start_date`, `expiry_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 19. COUPON_USAGE (Coupon Redemption Tracking)
CREATE TABLE IF NOT EXISTS `coupon_usage` (
    `usage_id` INT(11) NOT NULL AUTO_INCREMENT,
    `offer_id` INT(11) NOT NULL,
    `order_id` VARCHAR(50) NOT NULL,
    `user_id` INT(11) NOT NULL,
    `discount_applied` DECIMAL(10,2) NOT NULL,
    `used_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`usage_id`),
    KEY `idx_offer_user` (`offer_id`, `user_id`),
    KEY `idx_order` (`order_id`),
    CONSTRAINT `coupon_usage_ibfk_1` FOREIGN KEY (`offer_id`) REFERENCES `offers` (`offer_id`) ON DELETE CASCADE,
    CONSTRAINT `coupon_usage_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- SECTION 6: SMART STYLE ADVISOR, SIZE GUIDE, TRY-ON & SUPPORT (Tables 20–23)
-- =============================================================================

-- 20. STYLE_RECOMMENDATION (Smart Style Advisor History)
CREATE TABLE IF NOT EXISTS `style_recommendation` (
    `recommendation_id` INT(11) NOT NULL AUTO_INCREMENT,
    `user_id` INT(11) NOT NULL,
    `occasion` VARCHAR(80) NOT NULL,
    `style` VARCHAR(80) NOT NULL,
    `colour` VARCHAR(50) NOT NULL,
    `budget` DECIMAL(10,2) NOT NULL,
    `recommended_product_id` INT(11) NOT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`recommendation_id`),
    KEY `idx_sr_user` (`user_id`),
    KEY `idx_sr_product` (`recommended_product_id`),
    CONSTRAINT `style_recommendation_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
    CONSTRAINT `style_recommendation_ibfk_2` FOREIGN KEY (`recommended_product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 21. SIZE_RECOMMENDATION (Smart Size Recommendation History)
CREATE TABLE IF NOT EXISTS `size_recommendation` (
    `size_id` INT(11) NOT NULL AUTO_INCREMENT,
    `user_id` INT(11) NOT NULL,
    `bust` DECIMAL(6,2) NOT NULL,
    `waist` DECIMAL(6,2) NOT NULL,
    `hip` DECIMAL(6,2) NOT NULL,
    `recommended_size` VARCHAR(20) NOT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`size_id`),
    KEY `idx_size_user` (`user_id`),
    CONSTRAINT `size_recommendation_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 22. VIRTUAL_TRY_ON (Virtual Try-On History)
CREATE TABLE IF NOT EXISTS `virtual_try_on` (
    `try_on_id` INT(11) NOT NULL AUTO_INCREMENT,
    `user_id` INT(11) NOT NULL,
    `product_id` INT(11) NOT NULL,
    `input_image_path` VARCHAR(255) NOT NULL,
    `result_image_path` VARCHAR(255) NOT NULL,
    `status` VARCHAR(30) NOT NULL DEFAULT 'Completed (Prototype)',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`try_on_id`),
    KEY `idx_vto_user` (`user_id`),
    KEY `idx_vto_product` (`product_id`),
    CONSTRAINT `virtual_try_on_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
    CONSTRAINT `virtual_try_on_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 23. CONTACT_MESSAGE (Customer Support & Boutique Inquiries)
CREATE TABLE IF NOT EXISTS `contact_message` (
    `id` INT(11) NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `email` VARCHAR(120) NOT NULL,
    `topic` VARCHAR(100) DEFAULT NULL,
    `message` TEXT NOT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `message_id` INT(11) DEFAULT NULL,
    `user_id` INT(11) DEFAULT NULL,
    `subject` VARCHAR(150) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_cm_user` (`user_id`),
    CONSTRAINT `contact_message_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- SECTION 7: SAFE IDEMPOTENT UPGRADE STATEMENTS (For Pre-Existing Databases)
-- Ensures older installations receive all Demo UPI / COD / Invoice columns
-- without dropping or overwriting live data.
-- =============================================================================
ALTER TABLE `orders`
    MODIFY COLUMN `payment_method` VARCHAR(50) NOT NULL DEFAULT 'COD',
    MODIFY COLUMN `payment_status` VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    ADD COLUMN IF NOT EXISTS `delivery_charges` DECIMAL(10,2) NOT NULL DEFAULT 0.00 AFTER `discount`,
    ADD COLUMN IF NOT EXISTS `promo_code` VARCHAR(50) DEFAULT NULL AFTER `delivery_charges`,
    ADD COLUMN IF NOT EXISTS `upi_transaction_id` VARCHAR(120) DEFAULT NULL AFTER `payment_status`,
    ADD COLUMN IF NOT EXISTS `payment_screenshot_path` VARCHAR(255) DEFAULT NULL AFTER `upi_transaction_id`,
    ADD COLUMN IF NOT EXISTS `payment_submitted_at` TIMESTAMP NULL DEFAULT NULL AFTER `payment_screenshot_path`,
    ADD COLUMN IF NOT EXISTS `payment_verified_at` TIMESTAMP NULL DEFAULT NULL AFTER `payment_submitted_at`,
    ADD COLUMN IF NOT EXISTS `payment_verified_by` INT(11) DEFAULT NULL AFTER `payment_verified_at`,
    ADD COLUMN IF NOT EXISTS `payment_rejection_reason` VARCHAR(500) DEFAULT NULL AFTER `payment_verified_by`,
    ADD COLUMN IF NOT EXISTS `invoice_number` VARCHAR(50) DEFAULT NULL AFTER `payment_rejection_reason`,
    ADD COLUMN IF NOT EXISTS `cash_collected_by` INT(11) DEFAULT NULL AFTER `invoice_number`,
    ADD COLUMN IF NOT EXISTS `cash_collected_at` TIMESTAMP NULL DEFAULT NULL AFTER `cash_collected_by`;

CREATE INDEX IF NOT EXISTS `idx_orders_upi_tx` ON `orders` (`upi_transaction_id`);
CREATE INDEX IF NOT EXISTS `idx_orders_payment_status` ON `orders` (`payment_status`);

ALTER TABLE `payments`
    MODIFY COLUMN `status` VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    ADD COLUMN IF NOT EXISTS `upi_transaction_id` VARCHAR(120) DEFAULT NULL AFTER `upi_id`,
    ADD COLUMN IF NOT EXISTS `payment_screenshot_path` VARCHAR(255) DEFAULT NULL AFTER `upi_transaction_id`,
    ADD COLUMN IF NOT EXISTS `submitted_at` TIMESTAMP NULL DEFAULT NULL AFTER `payment_screenshot_path`,
    ADD COLUMN IF NOT EXISTS `verified_at` TIMESTAMP NULL DEFAULT NULL AFTER `submitted_at`,
    ADD COLUMN IF NOT EXISTS `verified_by` INT(11) DEFAULT NULL AFTER `verified_at`,
    ADD COLUMN IF NOT EXISTS `rejection_reason` VARCHAR(500) DEFAULT NULL AFTER `verified_by`,
    ADD COLUMN IF NOT EXISTS `verification_note` VARCHAR(500) DEFAULT NULL AFTER `rejection_reason`;

CREATE INDEX IF NOT EXISTS `idx_payments_upi_tx` ON `payments` (`upi_transaction_id`);

ALTER TABLE `invoice`
    MODIFY COLUMN `payment_status` VARCHAR(50) NOT NULL DEFAULT 'PENDING';

-- =============================================================================
-- SECTION 8: INITIAL & SAMPLE DATA (Idempotent INSERT IGNORE)
-- =============================================================================

-- 8.1 Partner Boutiques (local_store)
INSERT IGNORE INTO `local_store`
(`id`, `name`, `address`, `city`, `pincode`, `phone`, `distance_km`, `status`, `prep_time_mins`, `express_available`, `store_id`, `owner_name`, `email`, `latitude`, `longitude`, `manager_user_id`) VALUES
(1, 'Velvet Silk Boutique - Downtown', '12 Fashion Boulevard, Downtown Core', 'Mumbai', '400001', '+91 98201 12345', 1.8, 'Open Now', 8, 1, 1, 'Elena Vance', 'manager@downtownboutique.com', 18.922000, 72.834700, 2),
(2, 'Muse Studio - Midtown', '45 Galleria Avenue, High Street Mall', 'Mumbai', '400013', '+91 98202 67890', 3.2, 'Open Now', 10, 1, 2, 'Claire Dupont', 'midtown@wardrobemuse.com', 18.993000, 72.825800, 9),
(3, 'Westside Chic Boutique', '88 Ocean Drive, West Promenade', 'Mumbai', '400050', '+91 98203 11223', 4.5, 'Open Now', 12, 1, 3, 'Aria Kensington', 'westside@wardrobemuse.com', 19.055000, 72.829000, 10);

-- 8.2 Demo Accounts (Default Password for all accounts: password123)
INSERT IGNORE INTO `users`
(`id`, `first_name`, `last_name`, `email`, `phone`, `password`, `role`, `nearest_boutique_id`, `created_at`, `profile_image`, `user_id`, `full_name`, `status`) VALUES
(1, 'Sophia', 'Williams', 'sophia@wardrobemuse.com', '+91 98200 55667', '$2a$10$uF4q5w8rF2uXn4ufzzELU.VB7mnJIOlG7doKcS69Hs7j6LyEuaKWC', 'customer', 1, '2026-10-02 12:25:44', NULL, 1, 'Sophia Williams', 'Active'),
(2, 'Downtown', 'Manager', 'manager@downtownboutique.com', '+91 98201 12345', '$2a$10$Th791wC.uKyWy671wtYMS.OOGjyvwzD48JXE9C/E0YSWTLW4pVwd6', 'store_manager', 1, '2026-10-02 12:25:44', NULL, 2, 'Downtown Manager', 'Active'),
(3, 'Alex', 'Reynolds', 'alex@musedelivery.com', '+91 98765 43210', '$2a$10$V9FnWj7quwy7Unadyn8Nw.oo11m4zSf9bNaOzAKi.GQF9wrqvcLSG', 'delivery_partner', 1, '2026-10-02 12:25:44', NULL, 3, 'Alex Reynolds', 'Active'),
(4, 'Admin', 'User', 'admin@wardrobemuse.com', '+91 98200 00001', '$2a$10$wmi5DRSii0joH1Pxc9RqjuUPHM3Vz1LKYXlSoF5GIVIne6vAOko6u', 'admin', 1, '2026-10-02 12:25:44', NULL, 4, 'Admin User', 'Active'),
(9, 'Claire', 'Dupont', 'midtown@wardrobemuse.com', '+91 98202 67890', '$2a$10$wmi5DRSii0joH1Pxc9RqjuUPHM3Vz1LKYXlSoF5GIVIne6vAOko6u', 'store_manager', 2, '2026-10-19 15:18:13', NULL, 9, 'Claire Dupont', 'Active'),
(10, 'Aria', 'Kensington', 'westside@wardrobemuse.com', '+91 98203 11223', '$2a$10$wmi5DRSii0joH1Pxc9RqjuUPHM3Vz1LKYXlSoF5GIVIne6vAOko6u', 'store_manager', 3, '2026-10-19 15:18:13', NULL, 10, 'Aria Kensington', 'Active'),
(11, 'Maya', 'Chen', 'maya@musedelivery.com', '+91 98765 43211', '$2a$10$wmi5DRSii0joH1Pxc9RqjuUPHM3Vz1LKYXlSoF5GIVIne6vAOko6u', 'delivery_partner', 2, '2026-10-19 15:18:13', NULL, 11, 'Maya Chen', 'Active'),
(12, 'David', 'Kumar', 'david@musedelivery.com', '+91 98765 43212', '$2a$10$wmi5DRSii0joH1Pxc9RqjuUPHM3Vz1LKYXlSoF5GIVIne6vAOko6u', 'delivery_partner', 3, '2026-10-19 15:18:13', NULL, 12, 'David Kumar', 'Active');

-- 8.3 Customer Delivery Addresses
INSERT IGNORE INTO `address`
(`id`, `user_id`, `title`, `address_line`, `city`, `pincode`, `is_primary`, `address_id`, `latitude`, `longitude`, `is_default`) VALUES
(1, 1, 'Home (Primary)', '12 Fashion Boulevard, Downtown Core', 'Mumbai', '400001', 1, 1, 18.922000, 72.834700, 1),
(2, 1, 'Office / Executive Suite', '45 Galleria Avenue, High Street Mall, Midtown', 'Mumbai', '400013', 0, 2, 18.993000, 72.825800, 0);

-- 8.4 Categories (8 Categories)
INSERT IGNORE INTO `category` (`id`, `code`, `name`, `description`, `category_id`, `status`) VALUES
(1, 'gown', 'Evening Gowns', 'Designer evening gowns and elegant celebration dresses', 1, 'Active'),
(2, 'kurti', 'Kurtis & Blazers', 'Tailored blazers, chic kurtis, and silk wrap tops', 2, 'Active'),
(3, 'anarkali', 'Anarkali & Ethnic', 'Pure silk ethnic wear with intricate zardozi embroidery', 3, 'Active'),
(4, 'saree', 'Designer Sarees', 'Chiffon pleated skirts, pre-draped sarees, and festive drapes', 4, 'Active'),
(5, 'jeans', 'Denim Collection', 'Sculpt and contour premium stretch denim jeans', 5, 'Active'),
(6, 'party', 'Party & Cocktail', 'Sequined party mini dresses and glamorous cocktail wear', 6, 'Active'),
(7, 'accessories', 'Fashion Accessories', 'Artisanal leather handbags, stylish heels, and handcrafted jewelry', 7, 'Active'),
(8, 'casual', 'Modern Casuals', '100% Mongolian cashmere coats and emerald cowl-neck slip dresses', 8, 'Active');

-- 8.5 Master Product Catalog (42 Curated Products)
INSERT IGNORE INTO `product`
(`id`, `name`, `brand`, `category_code`, `style`, `color`, `price`, `old_price`, `discount`, `rating`, `reviews_count`, `description`, `image_url`, `images_json`, `sizes`, `is_express`, `collection`, `badge`, `created_at`, `stock`, `product_id`, `image`, `category_id`, `colour`) VALUES
(1,'Black Evening Gown','Wardrobe Muse','gown','Party Wear / Glam','Wine & Burgundy',1499.00,1999.00,'25% OFF',4.9,128,'Crafted from liquid-silk satin fabric, this evening dress combines modern glamour with timeless drape. Perfect for galas, festive events, and special evenings.','images/gown.jpg','[\"images/gown.jpg\"]','XS,S,M,L,XL',1,'best','BEST SELLER','2026-10-02 12:25:45',8,1,'images/gown.jpg',1,'Wine & Burgundy'),
(2,'Tailored Royal Noir Trouser Suit','Muse Studio','kurti','Power & Chic','Rich Black',1899.00,2400.00,'20% OFF',4.8,94,'Structured double-breasted velvet blazer with brushed gold buttons. Exudes confidence, power, and chic modern style for both boardroom and dinner.','images/tops.jpg','[\"images/tops.jpg\", \"images/style1-01.jpg\", \"images/style1-02.jpg\"]','S,M,L,XL',1,'new','NEW ARRIVAL','2026-10-02 12:25:45',10,2,'images/tops.jpg',2,'Rich Black'),
(3,'Red Anarkali Suit','Heritage Elegance','anarkali','Traditional & Royal','Dusty Rose & Gold',2799.00,3500.00,'20% OFF',5.0,156,'Pure silk ethnic gown with intricate zardozi embroidery along the neckline and hem. Handcrafted for weddings, festive occasions, and special gatherings.','images/anarkali.jpg','[\"images/anarkali.jpg\"]','XS,S,M,L,XL,XXL',1,'best','FESTIVE EDIT','2026-10-02 12:25:45',9,3,'images/anarkali.jpg',3,'Dusty Rose & Gold'),
(4,'Classic Silk Saree','Muse Studio','saree','Boho & Relaxed','Blush Rose',1199.00,1600.00,'25% OFF',4.7,68,'Breezy silk drape saree with subtle botanical gold foil detailing. Flows effortlessly for festive brunches and spring celebrations.','images/saree.jpg','["images/saree.jpg"]','XS,S,M,L',1,'new','SPRING EDIT','2026-10-02 12:25:45',9,4,'images/saree.jpg',4,'Blush Rose'),
(5,'Denim Jeans','Wardrobe Muse Denim','jeans','Casual Chic','Classic Indigo',999.00,1399.00,'28% OFF',4.8,210,'Premium stretch-cotton denim crafted to sculpt and contour naturally. Features contrast stitching and comfortable all-day wear.','images/jeans.jpg','[\"images/jeans.jpg\"]','26,28,30,32,34',1,'best','BEST FIT','2026-10-02 12:25:45',13,5,'images/jeans.jpg',5,'Classic Indigo'),
(6,'Ivory Ruched Halter Neck Midi Dress','Aura Studio','party','Bold & Glam','Champagne Gold',2199.00,2800.00,'22% OFF',4.9,142,'Sophisticated pearl white ruched halter-neck bodycon midi dress featuring figure-flattering shirred side seams.','images/new2-01.jpg','[\"images/new2-01.jpg\", \"images/new2-02.jpg\", \"images/new2-03.jpg\"]','XS,S,M,L',1,'limited','LIMITED EDITION','2026-10-02 12:25:45',9,6,'images/new2-01.jpg',6,'Champagne Gold'),
(7,'Handcrafted Italian Leather Handbag','Muse Cuir','accessories','Timeless Luxury','Caramel Tan',2499.00,3200.00,'22% OFF',5.0,88,'Full-grain calfskin leather bag with custom brass hardware. Sourced from local artisanal workshops. Includes detachable crossbody strap and dust protective pouch.','images/category-bags-01.jpg','[\"images/category-bags-01.jpg\", \"images/category-bags-02.jpg\", \"images/category-bags-03.jpg\"]','One Size',1,'best','ICONIC','2026-10-02 12:25:45',7,7,'images/category-bags-01.jpg',7,'Caramel Tan'),
(8,'Pink Kurti','Wardrobe Muse','kurti','Classic & Elegant','Soft Ivory',1399.00,1800.00,'23% OFF',4.8,76,'Delicate sheer silk organza ethnic kurti with tie-sash and balloon cuffs. Pairs effortlessly with tailored trousers or palazzo pants.','images/kurti.jpg','["images/kurti.jpg"]','XS,S,M,L',1,'new','NEW','2026-10-02 12:25:45',10,8,'images/kurti.jpg',2,'Soft Ivory'),
(9,'Cashmere Trench Coat','Westside Chic Boutique','casual','Modern Minimalist','Camel Beige',3299.00,4200.00,'22% OFF',4.9,110,'Finely woven wool trench coat with tailored storm flap and removable tie belt. An elegant, versatile wardrobe staple for cool weather.','images/coat.jpg','[\"images/coat.jpg\"]','S,M,L,XL',0,'winter','WINTER LUXE','2026-10-02 12:25:45',8,9,'images/coat.jpg',8,'Camel Beige'),
(10,'Gilded Pearl & Crystal Halo Stud Earrings','Aura Jewels','accessories','Opulent & Royal','Gold & Crystal',899.00,1200.00,'25% OFF',4.9,65,'Gilded stud earrings with freshwater pearls and halo crystal accents. Designed for timeless elegance and everyday sophistication.','images/buy3-01.jpg','[\"images/buy3-01.jpg\", \"images/buy3-02.jpg\"]','One Size',1,'best','JEWEL','2026-10-02 12:25:45',35,10,'images/buy3-01.jpg',7,'Gold & Crystal'),
(11,'Bordeaux Satin Cowl-Neck Evening Slip Gown','Muse Essentials','gown','Effortless Chic','Emerald Green',1899.00,1750.00,'26% OFF',4.7,82,'Liquid satin slip dress in rich Bordeaux with cowl neckline and adjustable straps. A graceful silhouette for evening gatherings.','images/dress.jpg','[\"images/dress.jpg\"]','XS,S,M,L',1,'summer','SUMMER EDIT','2026-10-02 12:25:45',8,11,'images/dress.jpg',1,'Emerald Green'),
(12,'Sculpted Stiletto Heels','Muse Studio','accessories','Glam & Chic','Metallic Gold',1699.00,2200.00,'23% OFF',4.8,95,'Pointed-toe stiletto pumps with padded memory-foam insole and architectural gold heel. The perfect companion for evening gowns and cocktail suits.','images/category-shoes-01.jpg','["images/category-shoes-01.jpg", "images/category-shoes-02.jpg", "images/best3-01.jpg"]','36,37,38,39,40',1,'best','BEST SELLER','2026-10-02 12:25:45',7,12,'images/category-shoes-01.jpg',7,'Metallic Gold'),
(13,'Nude Flap Mini Crossbody Bag with Silk Scarf','Wardrobe Muse','accessories',NULL,NULL,1199.00,NULL,NULL,4.9,0,'Structured nude-beige vegan leather mini flap bag with gold turn-lock closure and floral silk scarf wrapped top handle.','images/buy1-01.jpg','[\"images/buy1-01.jpg\", \"images/buy1-02.jpg\"]','S,M',1,'best','BEST SELLER','2026-10-18 16:15:56',10,13,'images/buy1-01.jpg',7,NULL),
(14,'Royal Ivory Gold Embroidered Bridal Lehenga Set','Wardrobe Muse','anarkali','Bridal & Regal','Ivory & Gold',4999.00,6500.00,'23% OFF',5.0,18,'Opulent ivory and champagne gold couture bridal lehenga lavishly embellished with hand-stitched zardozi, sequins, matching blouse, and sheer veil.','images/dress-01.jpg','[\"images/dress-01.jpg\", \"images/dress-02.jpg\", \"images/dress-03.jpg\"]','XS,S,M,L,XL',1,'best','COUTURE','2026-10-20 14:22:35',5,14,'images/dress-01.jpg',3,'Ivory & Gold'),
(15,'Blush Pink Tiered Tulle Princess Ballgown','Wardrobe Muse','gown','Red Carpet Glamour','Blush Pink',3499.00,4200.00,'17% OFF',4.9,14,'Romantic fairytale blush pink evening ballgown with a pleated corset bodice and cascading tiered tulle volume skirt.','images/best1-01.jpg','[\"images/best1-01.jpg\", \"images/best1-02.jpg\", \"images/best1-03.jpg\"]','XS,S,M,L',1,'best','BEST SELLER','2026-10-20 14:22:35',6,15,'images/best1-01.jpg',1,'Blush Pink'),
(16,'Aura Champagne Shimmer Metallic Column Gown','Aura Studio','party','Cocktail & Evening','Champagne Gold',2899.00,3500.00,'17% OFF',4.8,12,'Dazzling champagne gold metallic lame column evening gown with crystal-embellished waist detail and sheer draped shawl.','images/best1-01.jpg.jpg','[\"images/best1-01.jpg.jpg\", \"images/best1-02.jpg.jpg\", \"images/best1-03.jpg.jpg\"]','XS,S,M,L',1,'party','GLAM EDIT','2026-10-20 14:22:35',8,16,'images/best1-01.jpg.jpg',6,'Champagne Gold'),
(17,'Monochrome Cream Tailored Relaxed Trouser Suit','Muse Tailoring','kurti','Modern Chic','Cream Ivory',2399.00,2999.00,'20% OFF',4.9,22,'Relaxed-tailoring ivory cream pantsuit featuring a fluid blazer jacket, wide-leg trousers, and fine pinstriped inner shirt.','images/best2-01.jpg.jpg','[\"images/best2-01.jpg.jpg\", \"images/best2-02.jpg.jpg\", \"images/best2-03.jpg.jpg\"]','S,M,L,XL',1,'best','NEW ARRIVAL','2026-10-20 14:22:35',10,17,'images/best2-01.jpg.jpg',2,'Cream Ivory'),
(18,'Lumiere Champagne Satin Crystal Bridal Stilettos','Muse Studio','accessories','Evening & Bridal','Champagne',1899.00,2400.00,'21% OFF',4.9,31,'Champagne satin celebration stilettos adorned with fine crystal clusters and cushioned arch support for comfortable wear.','images/best3-01.jpg','[\"images/best3-01.jpg\", \"images/best3-02.jpg\", \"images/best3-03.jpg\"]','36,37,38,39,40',1,'best','BRIDAL LUXE','2026-10-20 14:22:35',12,18,'images/best3-01.jpg',7,'Champagne'),
(19,'Noir Oversized Tailored Blazer & Leather Trouser Set','Muse Studio','kurti','Street Elegance','Classic Black',2299.00,2800.00,'18% OFF',4.8,19,'Contemporary urban street-chic oversized black boyfriend blazer paired with high-waist faux-leather tapered pants and white sneakers.','images/best4-01.jpg','[\"images/best4-01.jpg\", \"images/best4-02.jpg\", \"images/best4-03.jpg\"]','XS,S,M,L',1,'best','TRENDING','2026-10-20 14:22:35',10,19,'images/best4-01.jpg',2,'Classic Black'),
(20,'Ivory Pointed-Toe Leather Stiletto Ankle Booties','Muse Studio','accessories','Modern Luxe','Ivory White',1999.00,2600.00,'23% OFF',4.9,15,'Pointed-toe leather ankle booties with sleek stiletto heel and inner zip. Sharp, sophisticated footwear crafted for urban chic.','images/buy2-01.jpg','[\"images/buy2-01.jpg\", \"images/buy2-02.jpg\", \"images/buy2-03.jpg\"]','36,37,38,39,40',1,'best','STAFF PICK','2026-10-20 14:22:35',10,20,'images/buy2-01.jpg',7,'Ivory White'),
(21,'Celestial Crescent Moon & Star Gold Lariat Necklace','Aura Jewels','accessories','Fine Jewellery','18K Gold',799.00,1100.00,'27% OFF',4.9,45,'Minimalist 18K gold-plated lariat necklace featuring pave-encrusted crescent moon and delicate star charms on an adjustable fine link chain.','images/accessories-01.jpg','[\"images/accessories-01.jpg\", \"images/accessories-02.jpg\", \"images/accessories-03.jpg\"]','One Size',1,'best','POPULAR','2026-10-20 14:22:35',30,21,'images/accessories-01.jpg',7,'18K Gold'),
(22,'Heritage Antique Gold Pearl Chandelier Jhumkas','Royal Heirloom','accessories','Traditional Royalty','Antique Gold',949.00,1350.00,'30% OFF',4.9,28,'Traditional temple-inspired antique gold chandelier earrings with floral stud motif, bell jhumka drop, and cascading seed pearl tassels.','images/category-jewellery-01.jpg','[\"images/category-jewellery-01.jpg\", \"images/category-jewellery-02.jpg\"]','One Size',1,'best','HANDCRAFTED','2026-10-20 14:22:35',20,22,'images/category-jewellery-01.jpg',7,'Antique Gold'),
(23,'Berry Botanical Printed Cotton Anarkali Maxi Dress','Muse Essentials','anarkali','Ethnic Casual','Plum Berry',1599.00,1999.00,'20% OFF',4.7,16,'Breathable plum berry cotton Anarkali flare dress with romantic botanical floral block print, round neck, and empire waist.','images/category-dress-01.jpg','[\"images/category-dress-01.jpg\", \"images/category-dress-02.jpg\"]','S,M,L,XL,XXL',1,'new','COMFORT FIT','2026-10-20 14:22:35',15,23,'images/category-dress-01.jpg',3,'Plum Berry'),
(24,'Blush Patchwork Organza Puff-Sleeve Crop Blouse','Muse Atelier','casual','Romantic Boho','Pastel Pink',1199.00,1500.00,'20% OFF',4.8,20,'Ethereal pastel pink textured organza crop top with voluminous sheer puff sleeves and romantic sweetheart neckline.','images/category-top-01.jpg','[\"images/category-top-01.jpg\", \"images/category-top-02.jpg\", \"images/category-top-03.jpg\"]','XS,S,M,L',1,'summer','SUMMER EDIT','2026-10-20 14:22:35',15,24,'images/category-top-01.jpg',8,'Pastel Pink'),
(25,'Sand Relaxed Linen Resort Shirt & Trouser Co-ord','Muse Riviera','casual','Resort Wear','Sand Oatmeal',1799.00,2200.00,'18% OFF',4.8,17,'Summer-ready oatmeal sand breathable linen-cotton two-piece resort set with relaxed camp-collar shirt and easy drawstring pants.','images/coord.jpg','[\"images/coord.jpg\"]','S,M,L,XL',1,'summer','RESORT WEAR','2026-10-20 14:22:35',12,25,'images/coord.jpg',8,'Sand Oatmeal'),
(26,'Papillon Pave Diamond Butterfly Pendant Necklace','Aura Jewels','accessories','Fine Jewellery','Yellow Gold',849.00,1200.00,'29% OFF',4.9,36,'Delicate yellow gold fine chain necklace highlighted by a sparkling butterfly silhouette pendant set with micropave cubic zirconia.','images/look3-01.jpg','[\"images/look3-01.jpg\", \"images/look3-02.jpg\", \"images/look3-03.jpg\"]','One Size',1,'best','GIFT PICK','2026-10-20 14:22:35',25,26,'images/look3-01.jpg',7,'Yellow Gold'),
(27,'Kenneth Scott Rose Gold Mesh Classic Wristwatch','Kenneth Scott','accessories','Timepiece','Rose Gold',1699.00,2500.00,'32% OFF',4.9,41,'Refined women analog quartz timepiece with a minimalist round white dial and polished rose gold stainless steel mesh strap in gift box.','images/look4-01.jpg','[\"images/look4-01.jpg\", \"images/look4-02.jpg\", \"images/look4-03.jpg\"]','One Size',1,'best','LIMITED EDITION','2026-10-20 14:22:35',15,27,'images/look4-01.jpg',7,'Rose Gold'),
(28,'Emerald Starlight Sequin Slit Evening Gown','Aura Studio','party','Red Carpet Glam','Emerald Green',2999.00,3800.00,'21% OFF',4.9,11,'Red-carpet glamour midnight emerald sequin-encrusted evening gown with delicate spaghetti straps and alluring side leg slit.','images/style2-01.jpg','[\"images/style2-01.jpg\", \"images/style2-02.jpg\", \"images/style2-03.jpg\"]','XS,S,M,L',1,'party','RED CARPET','2026-10-20 14:22:35',7,28,'images/style2-01.jpg',6,'Emerald Green'),
(29,'Marigold Imperial Zardozi Bridal Lehenga Set','Royal Heirloom','anarkali','Heritage Bridal','Mustard Marigold',4499.00,5999.00,'25% OFF',5.0,14,'Majestic bridal canary-yellow and mustard silk lehenga featuring opulent heritage gold zardozi motifs, heavy border, and sheer embellished dupatta.','images/style3-01.jpg','[\"images/style3-01.jpg\", \"images/style3-02.jpg\", \"images/style3-03.jpg\"]','S,M,L,XL',1,'best','ROYAL COUTURE','2026-10-20 14:22:35',5,29,'images/style3-01.jpg',3,'Mustard Marigold'),
(30,'Coastal White Open-Knit Crop Sweater','Muse Essentials','casual','Beach Casual','Off-White',1099.00,1450.00,'24% OFF',4.7,25,'Breezy open-work crochet knit crop sweater in off-white, designed for relaxed coastal layering over camisoles and denim.','images/summer-01.jpg','[\"images/summer-01.jpg\", \"images/summer-02.jpg\", \"images/summer-03.jpg\"]','XS,S,M,L',1,'summer','BEACH EDIT','2026-10-20 14:22:35',18,30,'images/summer-01.jpg',8,'Off-White'),
(31,'Azure Linen Camp-Collar Shirt & Navy Tailored Shorts Set','Muse Riviera','casual','Summer City','Sky Blue & Navy',1499.00,1899.00,'21% OFF',4.8,19,'Crisp sky-blue short-sleeve resort shirt with navy tailored city walking shorts.','images/insta1-01.jpg','[\"images/insta1-01.jpg\", \"images/insta1-02.jpg\", \"images/insta1-03.jpg\"]','S,M,L,XL',1,'summer','SUMMER EDIT','2026-10-20 14:22:35',12,31,'images/insta1-01.jpg',8,'Sky Blue & Navy'),
(32,'Mocha Oversized Relaxed Poplin Shirt','Muse Essentials','casual','Minimalist Everyday','Mocha Brown',1199.00,1500.00,'20% OFF',4.7,18,'Rich cocoa brown relaxed-fit cotton poplin button-up shirt with dropped shoulders and chest pocket.','images/insta2-01.jpg','[\"images/insta2-01.jpg\", \"images/insta2-02.jpg\", \"images/insta2-03.jpg\"]','S,M,L,XL',1,'casual','DAILY LUXE','2026-10-20 14:22:35',15,32,'images/insta2-01.jpg',8,'Mocha Brown'),
(33,'Rose Gold Sequin Cami & Noir Skater Skirt Set','Aura Studio','party','Night Out','Rose Gold & Noir',1699.00,2199.00,'23% OFF',4.9,23,'Party-ready shimmering rose gold disc sequin camisole top with a high-waisted flared black skater skirt.','images/insta5-01.jpg','[\"images/insta5-01.jpg\", \"images/insta5-02.jpg\", \"images/insta5-03.jpg\"]','XS,S,M,L',1,'party','PARTY READY','2026-10-20 14:22:35',10,33,'images/insta5-01.jpg',6,'Rose Gold & Noir'),
(34,'Noir Minimalist Square-Toe Heeled Sandals','Muse Studio','accessories','Modern Glam','Midnight Noir',1599.00,2100.00,'24% OFF',4.8,16,'Minimalist noir square-toe sandals with architectural block heel and soft straps. Modern and easy to pair.','images/look2-01.jpg','[\"images/look2-01.jpg\", \"images/look2-02.jpg\", \"images/look2-03.jpg\"]','36,37,38,39,40',1,'best','ESSENTIAL HEEL','2026-10-20 14:22:35',12,34,'images/look2-01.jpg',7,'Midnight Noir'),
(35,'Terra Botanical Halter Pleated Midi Dress','Muse Atelier','casual','Boho Elegant','Terracotta Floral',1599.00,1999.00,'20% OFF',4.8,14,'Warm terracotta and cream floral print halter-neck midi sundress with gathered tier hem.','images/new1-01.jpg.jpg','[\"images/new1-01.jpg.jpg\"]','XS,S,M,L',1,'casual','SUNSHINE EDIT','2026-10-20 14:22:35',10,35,'images/new1-01.jpg.jpg',8,'Terracotta Floral'),
(36,'Skyline High-Rise Wide-Leg Denim Jeans','Wardrobe Muse Denim','jeans','Vintage Denim','Light Bleach Wash',1399.00,1799.00,'22% OFF',4.9,29,'Light-wash vintage bleached wide-leg denim jeans with high waist and relaxed silhouette.','images/new3-01.jpg','[\"images/new3-01.jpg\", \"images/new3-02.jpg\", \"images/new3-03.jpg\"]','26,28,30,32,34',1,'best','TOP RATED','2026-10-20 14:22:35',15,36,'images/new3-01.jpg',5,'Light Bleach Wash'),
(37,'Ginkgo Camel Wool Longline Overcoat','Westside Chic Boutique','casual','Winter Luxe','Camel Beige',3499.00,4400.00,'20% OFF',4.9,18,'Warm camel wool longline overcoat with notched lapels and horn buttons. Tailored for effortless layering and refined warmth.','images/new4-01.jpg','[\"images/new4-01.jpg\", \"images/new4-02.jpg\", \"images/new4-03.jpg\"]','S,M,L,XL',1,'winter','ICONIC COAT','2026-10-20 14:22:35',8,37,'images/new4-01.jpg',8,'Camel Beige'),
(38,'Flora White Blossom Satin A-Line Midi Dress','Muse Atelier','party','Romantic Cocktail','Floral White',1799.00,2299.00,'22% OFF',4.8,21,'Graceful lustrous white satin flared midi dress adorned with delicate pastel wildflower prints.','images/similar1-01.jpg','[\"images/similar1-01.jpg\", \"images/similar1-02.jpg\", \"images/similar1-03.jpg\"]','XS,S,M,L',1,'party','BEST DRESS','2026-10-20 14:22:35',12,38,'images/similar1-01.jpg',6,'Floral White'),
(39,'Charcoal Slouchy Tailored Two-Piece Blazer Suit','Muse Tailoring','kurti','Power Casual','Charcoal Grey',2399.00,2999.00,'20% OFF',4.8,17,'Contemporary charcoal heather slouchy tailored blazer with matching relaxed wide-leg trousers.','images/similar2-01.jpg','[\"images/similar2-01.jpg\", \"images/similar2-02.jpg\", \"images/similar2-03.jpg\"]','S,M,L,XL',1,'best','POWER SUIT','2026-10-20 14:22:35',10,39,'images/similar2-01.jpg',2,'Charcoal Grey'),
(40,'Blush Pink Accordion Pleated Midi Skirt','Muse Essentials','casual','Feminine Grace','Dusty Rose',1199.00,1500.00,'20% OFF',4.7,24,'Flowing dusty rose accordion knife-pleated midi skirt with stretchy elasticated waistband.','images/skirt.jpg','[\"images/skirt.jpg\"]','XS,S,M,L',1,'casual','FEMININE','2026-10-20 14:22:35',14,40,'images/skirt.jpg',8,'Dusty Rose'),
(41,'Ivory Silk Tie-Neck Blouse with Jewel Buttons','Muse Atelier','casual','Classic Office & Evening','Ivory Cream',1299.00,1650.00,'21% OFF',4.9,27,'Polished ivory white fluid silk blouse featuring an elegant draped necktie collar and crystal button front.','images/tops-01.jpg','[\"images/tops-01.jpg\", \"images/tops-02.jpg\", \"images/tops-03.jpg\"]','XS,S,M,L',1,'casual','TIMELESS','2026-10-20 14:22:35',15,41,'images/tops-01.jpg',8,'Ivory Cream'),
(42,'Sage Green Oversized Fleece Hoodie & Jogger Set','Muse Lounge','casual','Winter Athleisure','Sage Green',1899.00,2399.00,'21% OFF',4.9,33,'Cozy heavyweight sage green fleece oversized hooded sweatshirt with matching wide-leg lounge sweatpants.','images/winter-01.jpg','[\"images/winter-01.jpg\", \"images/winter-02.jpg\", \"images/winter-03.jpg\"]','XS,S,M,L,XL',1,'winter','COZY WINTER','2026-10-20 14:22:35',14,42,'images/winter-01.jpg',8,'Sage Green');

-- 8.6 Boutique Inventory (store_product)
INSERT IGNORE INTO `store_product`
(`id`, `product_id`, `store_id`, `stock_quantity`, `store_product_id`, `size`, `stock_qty`, `store_price`, `updated_at`) VALUES
(1,1,1,5,1,'All Sizes',5,1499.00,'2026-10-18 14:43:30'),
(2,1,2,3,2,'All Sizes',3,1499.00,'2026-10-18 14:43:30'),
(3,1,3,0,3,'All Sizes',0,1499.00,'2026-10-18 14:43:30'),
(4,2,1,4,4,'All Sizes',4,1899.00,'2026-10-18 14:43:30'),
(5,2,2,0,5,'All Sizes',0,1899.00,'2026-10-18 14:43:30'),
(6,2,3,6,6,'All Sizes',6,1899.00,'2026-10-18 14:43:30'),
(7,3,1,3,7,'All Sizes',3,2799.00,'2026-10-18 14:43:30'),
(8,3,2,2,8,'All Sizes',2,2799.00,'2026-10-18 14:43:30'),
(9,3,3,4,9,'All Sizes',4,2799.00,'2026-10-18 14:43:30'),
(10,4,2,7,10,'All Sizes',7,1199.00,'2026-10-18 14:43:30'),
(11,4,3,2,11,'All Sizes',2,1199.00,'2026-10-18 14:43:30'),
(13,5,1,8,13,'All Sizes',8,999.00,'2026-10-18 14:43:30'),
(14,5,2,5,14,'All Sizes',5,999.00,'2026-10-18 14:43:30'),
(15,5,3,0,15,'All Sizes',0,999.00,'2026-10-18 14:43:30'),
(16,6,1,4,16,'All Sizes',4,2199.00,'2026-10-18 14:43:30'),
(17,6,2,3,17,'All Sizes',3,2199.00,'2026-10-18 14:43:30'),
(18,6,3,2,18,'All Sizes',2,2199.00,'2026-10-18 14:43:30'),
(19,7,1,3,19,'All Sizes',3,2499.00,'2026-10-18 14:43:30'),
(20,7,2,0,20,'All Sizes',0,2499.00,'2026-10-18 14:43:30'),
(21,7,3,4,21,'All Sizes',4,2499.00,'2026-10-18 14:43:30'),
(22,8,1,6,22,'All Sizes',6,1399.00,'2026-10-18 14:43:30'),
(23,8,2,4,23,'All Sizes',4,1399.00,'2026-10-18 14:43:30'),
(25,9,1,0,25,'All Sizes',0,3299.00,'2026-10-18 14:43:30'),
(26,9,2,3,26,'All Sizes',3,3299.00,'2026-10-18 14:43:30'),
(27,9,3,5,27,'All Sizes',5,3299.00,'2026-10-18 14:43:30'),
(28,10,1,12,28,'All Sizes',12,899.00,'2026-10-18 14:43:30'),
(29,10,2,8,29,'All Sizes',8,899.00,'2026-10-18 14:43:30'),
(30,10,3,15,30,'All Sizes',15,899.00,'2026-10-18 14:43:30'),
(31,11,1,5,31,'All Sizes',5,1299.00,'2026-10-18 14:43:30'),
(32,11,2,3,32,'All Sizes',3,1299.00,'2026-10-18 14:43:30'),
(33,11,3,0,33,'All Sizes',0,1299.00,'2026-10-18 14:43:30'),
(34,12,1,4,34,'All Sizes',4,1699.00,'2026-10-18 14:43:30'),
(35,12,3,3,35,'All Sizes',3,1699.00,'2026-10-18 14:43:30'),
(37,13,1,10,NULL,'All Sizes',10,200.00,'2026-10-18 16:15:56'),
(38,14,1,2,NULL,'All Sizes',2,4999.00,'2026-10-20 14:22:35'),
(39,14,2,2,NULL,'All Sizes',2,4999.00,'2026-10-20 14:22:35'),
(40,14,3,2,NULL,'All Sizes',2,4999.00,'2026-10-20 14:22:35'),
(41,15,1,3,NULL,'All Sizes',3,3499.00,'2026-10-20 14:22:35'),
(42,15,2,3,NULL,'All Sizes',3,3499.00,'2026-10-20 14:22:35'),
(43,15,3,3,NULL,'All Sizes',3,3499.00,'2026-10-20 14:22:35'),
(44,16,1,3,NULL,'All Sizes',3,2899.00,'2026-10-20 14:22:35'),
(45,16,2,3,NULL,'All Sizes',3,2899.00,'2026-10-20 14:22:35'),
(46,16,3,3,NULL,'All Sizes',3,2899.00,'2026-10-20 14:22:35'),
(47,17,1,4,NULL,'All Sizes',4,2399.00,'2026-10-20 14:22:35'),
(48,17,2,4,NULL,'All Sizes',4,2399.00,'2026-10-20 14:22:35'),
(49,17,3,4,NULL,'All Sizes',4,2399.00,'2026-10-20 14:22:35'),
(50,18,1,5,NULL,'All Sizes',5,1899.00,'2026-10-20 14:22:35'),
(51,18,2,5,NULL,'All Sizes',5,1899.00,'2026-10-20 14:22:35'),
(52,18,3,5,NULL,'All Sizes',5,1899.00,'2026-10-20 14:22:35'),
(53,19,1,4,NULL,'All Sizes',4,2299.00,'2026-10-20 14:22:35'),
(54,19,2,4,NULL,'All Sizes',4,2299.00,'2026-10-20 14:22:35'),
(55,19,3,4,NULL,'All Sizes',4,2299.00,'2026-10-20 14:22:35'),
(56,20,1,4,NULL,'All Sizes',4,1999.00,'2026-10-20 14:22:35'),
(57,20,2,4,NULL,'All Sizes',4,1999.00,'2026-10-20 14:22:35'),
(58,20,3,4,NULL,'All Sizes',4,1999.00,'2026-10-20 14:22:35'),
(59,21,1,11,NULL,'All Sizes',11,799.00,'2026-10-20 14:22:35'),
(60,21,2,11,NULL,'All Sizes',11,799.00,'2026-10-20 14:22:35'),
(61,21,3,11,NULL,'All Sizes',11,799.00,'2026-10-20 14:22:35'),
(62,22,1,7,NULL,'All Sizes',7,949.00,'2026-10-20 14:22:35'),
(63,22,2,7,NULL,'All Sizes',7,949.00,'2026-10-20 14:22:35'),
(64,22,3,7,NULL,'All Sizes',7,949.00,'2026-10-20 14:22:35'),
(65,23,1,6,NULL,'All Sizes',6,1599.00,'2026-10-20 14:22:35'),
(66,23,2,6,NULL,'All Sizes',6,1599.00,'2026-10-20 14:22:35'),
(67,23,3,6,NULL,'All Sizes',6,1599.00,'2026-10-20 14:22:35'),
(68,24,1,6,NULL,'All Sizes',6,1199.00,'2026-10-20 14:22:35'),
(69,24,2,6,NULL,'All Sizes',6,1199.00,'2026-10-20 14:22:35'),
(70,24,3,6,NULL,'All Sizes',6,1199.00,'2026-10-20 14:22:35'),
(71,25,1,5,NULL,'All Sizes',5,1799.00,'2026-10-20 14:22:35'),
(72,25,2,5,NULL,'All Sizes',5,1799.00,'2026-10-20 14:22:35'),
(73,25,3,5,NULL,'All Sizes',5,1799.00,'2026-10-20 14:22:35'),
(74,26,1,9,NULL,'All Sizes',9,849.00,'2026-10-20 14:22:35'),
(75,26,2,9,NULL,'All Sizes',9,849.00,'2026-10-20 14:22:35'),
(76,26,3,9,NULL,'All Sizes',9,849.00,'2026-10-20 14:22:35'),
(77,27,1,6,NULL,'All Sizes',6,1699.00,'2026-10-20 14:22:35'),
(78,27,2,6,NULL,'All Sizes',6,1699.00,'2026-10-20 14:22:35'),
(79,27,3,6,NULL,'All Sizes',6,1699.00,'2026-10-20 14:22:35'),
(80,28,1,3,NULL,'All Sizes',3,2999.00,'2026-10-20 14:22:35'),
(81,28,2,3,NULL,'All Sizes',3,2999.00,'2026-10-20 14:22:35'),
(82,28,3,3,NULL,'All Sizes',3,2999.00,'2026-10-20 14:22:35'),
(83,29,1,2,NULL,'All Sizes',2,4499.00,'2026-10-20 14:22:35'),
(84,29,2,2,NULL,'All Sizes',2,4499.00,'2026-10-20 14:22:35'),
(85,29,3,2,NULL,'All Sizes',2,4499.00,'2026-10-20 14:22:35'),
(86,30,1,7,NULL,'All Sizes',7,1099.00,'2026-10-20 14:22:35'),
(87,30,2,7,NULL,'All Sizes',7,1099.00,'2026-10-20 14:22:35'),
(88,30,3,7,NULL,'All Sizes',7,1099.00,'2026-10-20 14:22:35'),
(89,31,1,5,NULL,'All Sizes',5,1499.00,'2026-10-20 14:22:35'),
(90,31,2,5,NULL,'All Sizes',5,1499.00,'2026-10-20 14:22:35'),
(91,31,3,5,NULL,'All Sizes',5,1499.00,'2026-10-20 14:22:35'),
(92,32,1,6,NULL,'All Sizes',6,1199.00,'2026-10-20 14:22:35'),
(93,32,2,6,NULL,'All Sizes',6,1199.00,'2026-10-20 14:22:35'),
(94,32,3,6,NULL,'All Sizes',6,1199.00,'2026-10-20 14:22:35'),
(95,33,1,4,NULL,'All Sizes',4,1699.00,'2026-10-20 14:22:35'),
(96,33,2,4,NULL,'All Sizes',4,1699.00,'2026-10-20 14:22:35'),
(97,33,3,4,NULL,'All Sizes',4,1699.00,'2026-10-20 14:22:35'),
(98,34,1,5,NULL,'All Sizes',5,1599.00,'2026-10-20 14:22:35'),
(99,34,2,5,NULL,'All Sizes',5,1599.00,'2026-10-20 14:22:35'),
(100,34,3,5,NULL,'All Sizes',5,1599.00,'2026-10-20 14:22:35'),
(101,35,1,4,NULL,'All Sizes',4,1599.00,'2026-10-20 14:22:35'),
(102,35,2,4,NULL,'All Sizes',4,1599.00,'2026-10-20 14:22:35'),
(103,35,3,4,NULL,'All Sizes',4,1599.00,'2026-10-20 14:22:35'),
(104,36,1,6,NULL,'All Sizes',6,1399.00,'2026-10-20 14:22:35'),
(105,36,2,6,NULL,'All Sizes',6,1399.00,'2026-10-20 14:22:35'),
(106,36,3,6,NULL,'All Sizes',6,1399.00,'2026-10-20 14:22:35'),
(107,37,1,3,NULL,'All Sizes',3,3499.00,'2026-10-20 14:22:35'),
(108,37,2,3,NULL,'All Sizes',3,3499.00,'2026-10-20 14:22:35'),
(109,37,3,3,NULL,'All Sizes',3,3499.00,'2026-10-20 14:22:35'),
(110,38,1,5,NULL,'All Sizes',5,1799.00,'2026-10-20 14:22:35'),
(111,38,2,5,NULL,'All Sizes',5,1799.00,'2026-10-20 14:22:35'),
(112,38,3,5,NULL,'All Sizes',5,1799.00,'2026-10-20 14:22:35'),
(113,39,1,4,NULL,'All Sizes',4,2399.00,'2026-10-20 14:22:35'),
(114,39,2,4,NULL,'All Sizes',4,2399.00,'2026-10-20 14:22:35'),
(115,39,3,4,NULL,'All Sizes',4,2399.00,'2026-10-20 14:22:35'),
(116,40,1,5,NULL,'All Sizes',5,1199.00,'2026-10-20 14:22:35'),
(117,40,2,5,NULL,'All Sizes',5,1199.00,'2026-10-20 14:22:35'),
(118,40,3,5,NULL,'All Sizes',5,1199.00,'2026-10-20 14:22:35'),
(119,41,1,6,NULL,'All Sizes',6,1299.00,'2026-10-20 14:22:35'),
(120,41,2,6,NULL,'All Sizes',6,1299.00,'2026-10-20 14:22:35'),
(121,41,3,6,NULL,'All Sizes',6,1299.00,'2026-10-20 14:22:35'),
(122,42,1,5,NULL,'All Sizes',5,1899.00,'2026-10-20 14:22:35'),
(123,42,2,5,NULL,'All Sizes',5,1899.00,'2026-10-20 14:22:35'),
(124,42,3,5,NULL,'All Sizes',5,1899.00,'2026-10-20 14:22:35');

-- 8.7 Delivery Fleet Partners
INSERT IGNORE INTO `delivery_partner`
(`id`, `name`, `phone`, `vehicle`, `rating`, `available`, `partner_id`, `email`, `availability`, `vehicle_type`, `user_id`, `delivery_area`, `status`) VALUES
(101, 'Alex Reynolds', '+91 98765 43210', 'EV Scooter', 4.9, 1, 101, 'alex@musedelivery.com', 'Available', 'EV Scooter', 3, 'Downtown Core', 'Active'),
(102, 'Maya Chen', '+91 98765 43211', 'Express E-Bike', 4.8, 1, 102, 'maya@musedelivery.com', 'Available', 'Express E-Bike', 11, 'Midtown & High Street', 'Active'),
(103, 'David Kumar', '+91 98765 43212', 'Fast Delivery Moto', 5.0, 1, 103, 'david@musedelivery.com', 'Available', 'Fast Delivery Moto', 12, 'Westside Promenade', 'Active');

-- 8.8 Carts & Wishlists
INSERT IGNORE INTO `cart` (`cart_id`, `user_id`) VALUES
(1, 1), (2, 2), (3, 3), (4, 4);

INSERT IGNORE INTO `wishlist` (`wishlist_id`, `user_id`) VALUES
(1, 1), (2, 2), (3, 3), (4, 4);

INSERT IGNORE INTO `wishlist_item` (`id`, `user_id`, `product_id`, `wishlist_item_id`, `wishlist_id`) VALUES
(1, 1, 1, 1, 1),
(2, 1, 3, 2, 1);

-- 8.9 Promotional Offers & Coupons (Includes MUSE10 + Demo Offers)
INSERT IGNORE INTO `offers`
(`offer_id`, `title`, `coupon_code`, `description`, `discount_type`, `discount_value`, `min_order_amount`, `max_discount_amount`, `start_date`, `expiry_date`, `usage_limit`, `per_customer_limit`, `new_customer_only`, `stackable`, `is_active`) VALUES
(1, 'Welcome Offer', 'WELCOME10', '10% off your first order at Wardrobe Muse', 'PERCENTAGE', 10.00, 500.00, 500.00, NOW(), DATE_ADD(NOW(), INTERVAL 1 YEAR), NULL, 1, 1, 0, 1),
(2, 'Flat 200 Off', 'FLAT200', 'Flat ₹200 discount on orders above ₹1500', 'FIXED', 200.00, 1500.00, 200.00, NOW(), DATE_ADD(NOW(), INTERVAL 6 MONTH), 500, 2, 0, 0, 1),
(3, 'Express Sale', 'EXPRESS15', '15% off sitewide (max ₹750)', 'PERCENTAGE', 15.00, 1000.00, 750.00, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 200, 1, 0, 0, 1),
(4, 'Muse Exclusive 10%', 'MUSE10', 'Flat 10% instant discount on your Wardrobe Muse order', 'PERCENTAGE', 10.00, 0.00, NULL, NOW(), DATE_ADD(NOW(), INTERVAL 2 YEAR), NULL, NULL, 0, 0, 1);

-- 8.10 Sample Orders (Showcasing UPI Demo PAID_DEMO, COD PENDING, and COD PAID)
INSERT IGNORE INTO `orders`
(`id`, `order_id`, `user_id`, `customer_name`, `customer_email`, `customer_phone`, `delivery_address`, `payment_method`, `payment_status`, `invoice_number`, `cash_collected_by`, `cash_collected_at`, `subtotal`, `discount`, `delivery_charges`, `promo_code`, `total_amount`, `delivery_type`, `estimated_minutes`, `status`, `status_code`, `store_id`, `partner_id`, `created_at`, `order_code`, `order_date`, `address`) VALUES
(1, 'WM-2026-1084', 1, 'Sophia Williams', 'sophia@wardrobemuse.com', '+91 98200 55667', '12 Fashion Boulevard, Downtown Core, Mumbai - 400001', 'UPI (Google Pay - Demo)', 'PAID_DEMO', 'INV-2026-1084', NULL, NULL, 1499.00, 149.90, 0.00, 'MUSE10', 1349.10, 'Express (Target ≈20 Mins)', 16, 'Delivered', 4, 1, 101, '2026-10-02 12:25:45', 'WM-2026-1084', '2026-10-02 12:25:45', '12 Fashion Boulevard, Downtown Core, Mumbai - 400001'),
(2, 'WM-2026-3481', 1, 'Sophia Williams', 'sophia@wardrobemuse.com', '+91 98200 55667', '12 Fashion Boulevard, Downtown Core, Mumbai - 400001', 'COD', 'PENDING', 'INV-2026-3481', NULL, NULL, 2799.00, 0.00, 0.00, NULL, 2799.00, 'Express (Target ≈20 Mins)', 20, 'Out for Delivery', 3, 1, 101, '2026-10-12 14:10:26', 'WM-2026-3481', '2026-10-12 14:10:26', '12 Fashion Boulevard, Downtown Core, Mumbai - 400001'),
(3, 'WM-2026-2101', 1, 'Sophia Williams', 'sophia@wardrobemuse.com', '+91 98200 55667', '45 Galleria Avenue, High Street Mall, Midtown - 400013', 'COD', 'PAID', 'INV-2026-2101', 11, '2026-10-19 15:40:00', 1899.00, 0.00, 0.00, NULL, 1899.00, 'Express (Target ≈20 Mins)', 15, 'Delivered', 4, 2, 102, '2026-10-19 15:18:13', 'WM-2026-2101', '2026-10-19 15:18:13', '45 Galleria Avenue, High Street Mall, Midtown - 400013');

-- 8.11 Sample Order Items
INSERT IGNORE INTO `order_item`
(`id`, `order_id`, `product_id`, `product_name`, `product_image`, `size`, `color`, `price`, `quantity`, `item_total`, `order_item_id`, `store_id`) VALUES
(1, 'WM-2026-1084', 1, 'Black Evening Gown', 'images/gown.jpg', 'M', 'Wine & Burgundy', 1499.00, 1, 1499.00, 1, 1),
(2, 'WM-2026-3481', 3, 'Red Anarkali Suit', 'images/anarkali.jpg', 'M', 'Dusty Rose & Gold', 2799.00, 1, 2799.00, 2, 1),
(3, 'WM-2026-2101', 2, 'Tailored Royal Noir Trouser Suit', 'images/tops.jpg', 'M', 'Rich Black', 1899.00, 1, 1899.00, 3, 2);

-- 8.12 Sample Order Tracking Entries
INSERT IGNORE INTO `order_tracking`
(`tracking_id`, `order_id`, `status`, `status_code`, `updated_by_role`, `updated_by_id`, `notes`, `location`) VALUES
(1, 'WM-2026-1084', 'Order Placed', 1, 'CUSTOMER', 1, 'Order placed via Demo UPI (Google Pay).', 'Downtown Core'),
(2, 'WM-2026-1084', 'Demo Payment Completed', 2, 'SYSTEM', NULL, 'Demo Payment Successful (PAID_DEMO) - No real money transferred.', 'Wardrobe Muse Checkout'),
(3, 'WM-2026-1084', 'Delivered', 8, 'DELIVERY_PARTNER', 3, 'Delivered to customer doorstep.', '12 Fashion Boulevard'),
(4, 'WM-2026-3481', 'Order Placed', 1, 'CUSTOMER', 1, 'COD order placed (Payment PENDING until cash collected).', 'Downtown Core'),
(5, 'WM-2026-3481', 'Out for Delivery', 6, 'DELIVERY_PARTNER', 3, 'Courier en route with COD parcel.', 'Downtown Core'),
(6, 'WM-2026-2101', 'Delivered', 8, 'DELIVERY_PARTNER', 11, 'COD cash collected and order delivered.', 'High Street Mall, Midtown');

-- 8.13 Sample Delivery Assignments
INSERT IGNORE INTO `delivery`
(`delivery_id`, `order_id`, `partner_id`, `status`, `estimated_minutes`, `assigned_at`, `delivered_at`) VALUES
(1, 1, 101, 'Delivered', 16, '2026-10-02 12:26:00', '2026-10-02 12:42:00'),
(2, 2, 101, 'Out for Delivery', 20, '2026-10-12 14:12:00', NULL),
(3, 3, 102, 'Delivered', 15, '2026-10-19 15:20:00', '2026-10-19 15:35:00');

-- 8.14 Sample Payment Transactions
INSERT IGNORE INTO `payments`
(`id`, `payment_id`, `order_id`, `user_id`, `payment_method`, `amount`, `currency`, `status`, `verification_note`) VALUES
(1, 'pay_demo_1084', 'WM-2026-1084', 1, 'UPI (Google Pay - Demo)', 1349.10, 'INR', 'PAID_DEMO', 'Demo Payment - No real money transferred'),
(2, 'pay_cod_3481', 'WM-2026-3481', 1, 'COD', 2799.00, 'INR', 'PENDING', 'Cash on Delivery pending collection'),
(3, 'pay_cod_2101', 'WM-2026-2101', 1, 'COD', 1899.00, 'INR', 'PAID', 'Cash collected at doorstep by delivery partner');

-- 8.15 Sample Invoices
INSERT IGNORE INTO `invoice`
(`id`, `invoice_number`, `order_id`, `user_id`, `customer_name`, `customer_email`, `customer_phone`, `delivery_address`, `store_id`, `store_name`, `subtotal`, `discount`, `delivery_charges`, `tax_amount`, `total_amount`, `payment_method`, `payment_status`, `order_status`) VALUES
(1, 'INV-2026-1084', 'WM-2026-1084', 1, 'Sophia Williams', 'sophia@wardrobemuse.com', '+91 98200 55667', '12 Fashion Boulevard, Downtown Core, Mumbai - 400001', 1, 'Velvet Silk Boutique - Downtown', 1499.00, 149.90, 0.00, 0.00, 1349.10, 'UPI (Google Pay - Demo)', 'PAID_DEMO', 'Delivered'),
(2, 'INV-2026-3481', 'WM-2026-3481', 1, 'Sophia Williams', 'sophia@wardrobemuse.com', '+91 98200 55667', '12 Fashion Boulevard, Downtown Core, Mumbai - 400001', 1, 'Velvet Silk Boutique - Downtown', 2799.00, 0.00, 0.00, 0.00, 2799.00, 'COD', 'PENDING', 'Out for Delivery'),
(3, 'INV-2026-2101', 'WM-2026-2101', 1, 'Sophia Williams', 'sophia@wardrobemuse.com', '+91 98200 55667', '45 Galleria Avenue, High Street Mall, Midtown - 400013', 2, 'Muse Studio - Midtown', 1899.00, 0.00, 0.00, 0.00, 1899.00, 'COD', 'PAID', 'Delivered');

-- 8.16 Sample Coupon Usage
INSERT IGNORE INTO `coupon_usage` (`usage_id`, `offer_id`, `order_id`, `user_id`, `discount_applied`) VALUES
(1, 4, 'WM-2026-1084', 1, 149.90);

-- 8.17 Sample Smart Style Advisor, Size Guide, Try-On & Contact Records
INSERT IGNORE INTO `style_recommendation`
(`recommendation_id`, `user_id`, `occasion`, `style`, `colour`, `budget`, `recommended_product_id`) VALUES
(1, 1, 'Party', 'Bold & Glam', 'Gold', 2500.00, 6);

INSERT IGNORE INTO `size_recommendation`
(`size_id`, `user_id`, `bust`, `waist`, `hip`, `recommended_size`) VALUES
(1, 1, 90.00, 70.00, 96.00, 'M');

INSERT IGNORE INTO `virtual_try_on`
(`try_on_id`, `user_id`, `product_id`, `input_image_path`, `result_image_path`, `status`) VALUES
(1, 1, 1, 'images/uploads/tryon_user_17_1795004978960.jpg', 'images/gown.jpg', 'Completed (Prototype)');

INSERT IGNORE INTO `contact_message`
(`id`, `name`, `email`, `topic`, `message`, `message_id`, `user_id`, `subject`) VALUES
(1, 'Aria Sharma', 'aria.s@example.com', 'Hyperlocal Delivery', 'Inquiring if 20-minute delivery is available for Westside addresses during evening hours.', 1, 1, 'Hyperlocal Delivery');

-- Backfill invoice_number on any pre-existing orders that already have an invoice
UPDATE `orders` o
INNER JOIN `invoice` i ON LOWER(o.order_id) = LOWER(i.order_id)
SET o.invoice_number = i.invoice_number
WHERE o.invoice_number IS NULL;
