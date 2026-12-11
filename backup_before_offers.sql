-- MariaDB dump 10.19  Distrib 10.4.32-MariaDB, for Win64 (AMD64)
--
-- Host: localhost    Database: wardrobe_muse
-- ------------------------------------------------------
-- Server version	10.4.32-MariaDB

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `address`
--

DROP TABLE IF EXISTS `address`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `address` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `title` varchar(50) NOT NULL DEFAULT 'Home',
  `address_line` varchar(255) NOT NULL,
  `city` varchar(50) NOT NULL DEFAULT 'Mumbai',
  `pincode` varchar(10) NOT NULL DEFAULT '400001',
  `is_primary` tinyint(1) NOT NULL DEFAULT 0,
  `address_id` int(11) DEFAULT NULL,
  `latitude` decimal(10,6) DEFAULT 18.922000,
  `longitude` decimal(10,6) DEFAULT 72.834700,
  `is_default` tinyint(1) DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `address_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `address`
--

LOCK TABLES `address` WRITE;
/*!40000 ALTER TABLE `address` DISABLE KEYS */;
INSERT INTO `address` VALUES (1,1,'Home (Primary)','12 Fashion Boulevard, Downtown Core','Mumbai','400001',1,1,18.922000,72.834700,0),(2,1,'Office / Executive Suite','45 Galleria Avenue, High Street Mall, Midtown','Mumbai','400013',0,2,18.922000,72.834700,0);
/*!40000 ALTER TABLE `address` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cart`
--

DROP TABLE IF EXISTS `cart`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `cart` (
  `cart_id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`cart_id`),
  UNIQUE KEY `user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cart`
--

LOCK TABLES `cart` WRITE;
/*!40000 ALTER TABLE `cart` DISABLE KEYS */;
INSERT INTO `cart` VALUES (1,1,'2026-10-18 14:43:30'),(2,2,'2026-10-18 14:43:30'),(3,3,'2026-10-18 14:43:30'),(4,4,'2026-10-18 14:43:30'),(5,5,'2026-10-18 14:43:30'),(8,6,'2026-10-18 16:03:21'),(9,7,'2026-10-18 16:03:21'),(10,8,'2026-10-18 16:06:57'),(11,13,'2026-10-19 16:04:14'),(12,14,'2026-10-26 12:20:57'),(13,15,'2026-10-26 12:22:04'),(14,16,'2026-11-01 15:00:47'),(15,17,'2026-11-18 12:26:26');
/*!40000 ALTER TABLE `cart` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cart_item`
--

DROP TABLE IF EXISTS `cart_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `cart_item` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL DEFAULT 1,
  `product_id` int(11) NOT NULL,
  `size` varchar(15) NOT NULL DEFAULT 'M',
  `color` varchar(50) DEFAULT 'Classic',
  `store_id` int(11) DEFAULT 1,
  `quantity` int(11) NOT NULL DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `cart_item_id` int(11) DEFAULT NULL,
  `cart_id` int(11) DEFAULT NULL,
  `price` decimal(10,2) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `product_id` (`product_id`),
  KEY `store_id` (`store_id`),
  CONSTRAINT `cart_item_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `cart_item_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE,
  CONSTRAINT `cart_item_ibfk_3` FOREIGN KEY (`store_id`) REFERENCES `local_store` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cart_item`
--

LOCK TABLES `cart_item` WRITE;
/*!40000 ALTER TABLE `cart_item` DISABLE KEYS */;
INSERT INTO `cart_item` VALUES (10,17,6,'M','Champagne Gold',1,1,'2026-11-18 12:32:40',NULL,NULL,NULL);
/*!40000 ALTER TABLE `cart_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `category`
--

DROP TABLE IF EXISTS `category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `category` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `code` varchar(50) NOT NULL,
  `name` varchar(100) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `category_id` int(11) DEFAULT NULL,
  `status` varchar(30) DEFAULT 'Active',
  PRIMARY KEY (`id`),
  UNIQUE KEY `code` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `category`
--

LOCK TABLES `category` WRITE;
/*!40000 ALTER TABLE `category` DISABLE KEYS */;
INSERT INTO `category` VALUES (1,'gown','Evening Gowns','Designer evening gowns and elegant celebration dresses',1,'Active'),(2,'kurti','Kurtis & Blazers','Tailored blazers, chic kurtis, and silk wrap tops',2,'Active'),(3,'anarkali','Anarkali & Ethnic','Pure silk ethnic wear with intricate zardozi embroidery',3,'Active'),(4,'saree','Designer Sarees','Chiffon pleated skirts, pre-draped sarees, and festive drapes',4,'Active'),(5,'jeans','Denim Collection','Sculpt and contour premium stretch denim jeans',5,'Active'),(6,'party','Party & Cocktail','Sequined party mini dresses and glamorous cocktail wear',6,'Active'),(7,'accessories','Fashion Accessories','Artisanal leather handbags, stylish heels, and handcrafted jewelry',7,'Active'),(8,'casual','Modern Casuals','100% Mongolian cashmere coats and emerald cowl-neck slip dresses',8,'Active');
/*!40000 ALTER TABLE `category` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `contact_message`
--

DROP TABLE IF EXISTS `contact_message`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `contact_message` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `email` varchar(120) NOT NULL,
  `topic` varchar(100) DEFAULT NULL,
  `message` text NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `message_id` int(11) DEFAULT NULL,
  `user_id` int(11) DEFAULT NULL,
  `subject` varchar(150) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `contact_message`
--

LOCK TABLES `contact_message` WRITE;
/*!40000 ALTER TABLE `contact_message` DISABLE KEYS */;
INSERT INTO `contact_message` VALUES (1,'Aria Sharma','aria.s@example.com','Hyperlocal Delivery','Inquiring if 20-minute delivery is available for Westside addresses during evening hours.','2026-10-02 12:25:45',1,NULL,'Hyperlocal Delivery'),(2,'srushti patel','srushti123@gmail.com','Express Delivery','good and fastest  delivery','2026-10-19 16:25:42',NULL,NULL,NULL),(3,'srushti patel','srushti123@gmail.com','Express Delivery','express delivery option is nice','2026-11-01 16:19:44',NULL,NULL,NULL);
/*!40000 ALTER TABLE `contact_message` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `delivery`
--

DROP TABLE IF EXISTS `delivery`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `delivery` (
  `delivery_id` int(11) NOT NULL AUTO_INCREMENT,
  `order_id` int(11) NOT NULL,
  `partner_id` int(11) NOT NULL,
  `status` varchar(30) NOT NULL DEFAULT 'Assigned',
  `estimated_minutes` int(11) NOT NULL DEFAULT 20,
  `assigned_at` datetime DEFAULT current_timestamp(),
  `delivered_at` datetime DEFAULT NULL,
  PRIMARY KEY (`delivery_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `delivery`
--

LOCK TABLES `delivery` WRITE;
/*!40000 ALTER TABLE `delivery` DISABLE KEYS */;
INSERT INTO `delivery` VALUES (1,1,101,'Delivered',16,'2026-10-02 17:55:45','2026-11-01 15:02:04'),(2,2,101,'Delivered',20,'2026-10-12 19:40:26','2026-11-01 15:02:01'),(3,4,102,'Preparing Order',15,'2026-10-19 20:48:41',NULL),(4,5,103,'Ready for Pickup',20,'2026-10-19 20:48:41',NULL);
/*!40000 ALTER TABLE `delivery` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `delivery_partner`
--

DROP TABLE IF EXISTS `delivery_partner`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `delivery_partner` (
  `id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `phone` varchar(25) NOT NULL,
  `vehicle` varchar(50) NOT NULL,
  `rating` decimal(2,1) NOT NULL DEFAULT 4.9,
  `available` tinyint(1) NOT NULL DEFAULT 1,
  `partner_id` int(11) DEFAULT NULL,
  `email` varchar(100) DEFAULT 'rider@musedelivery.com',
  `availability` varchar(20) DEFAULT 'Available',
  `vehicle_type` varchar(30) DEFAULT 'EV Scooter',
  `user_id` int(11) DEFAULT NULL,
  `delivery_area` varchar(100) DEFAULT 'Downtown Core',
  `status` varchar(20) NOT NULL DEFAULT 'Active',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `delivery_partner`
--

LOCK TABLES `delivery_partner` WRITE;
/*!40000 ALTER TABLE `delivery_partner` DISABLE KEYS */;
INSERT INTO `delivery_partner` VALUES (101,'Alex Reynolds','+91 98765 43210','EV Scooter',4.9,1,101,'alex@musedelivery.com','Available','EV Scooter',3,'Downtown Core','Active'),(102,'Maya Chen','+91 98765 43211','Express E-Bike',4.8,1,102,'maya@musedelivery.com','Available','Express E-Bike',11,'Midtown & High Street','Active'),(103,'David Kumar','+91 98765 43212','Fast Delivery Moto',5.0,1,103,'david@musedelivery.com','Available','Fast Delivery Moto',12,'Westside Promenade','Active');
/*!40000 ALTER TABLE `delivery_partner` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `invoice`
--

DROP TABLE IF EXISTS `invoice`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `invoice` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `invoice_number` varchar(50) NOT NULL,
  `order_id` varchar(50) NOT NULL,
  `user_id` int(11) NOT NULL,
  `customer_name` varchar(100) NOT NULL,
  `customer_email` varchar(100) NOT NULL,
  `customer_phone` varchar(20) NOT NULL,
  `delivery_address` varchar(255) NOT NULL,
  `store_id` int(11) DEFAULT 1,
  `store_name` varchar(150) NOT NULL,
  `subtotal` decimal(10,2) NOT NULL,
  `discount` decimal(10,2) NOT NULL DEFAULT 0.00,
  `delivery_charges` decimal(10,2) NOT NULL DEFAULT 0.00,
  `tax_amount` decimal(10,2) NOT NULL DEFAULT 0.00,
  `total_amount` decimal(10,2) NOT NULL,
  `payment_method` varchar(50) NOT NULL,
  `payment_status` varchar(30) NOT NULL,
  `order_status` varchar(50) NOT NULL,
  `invoice_date` timestamp NOT NULL DEFAULT current_timestamp(),
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `invoice_number` (`invoice_number`),
  UNIQUE KEY `order_id` (`order_id`),
  KEY `idx_invoice_user` (`user_id`),
  KEY `idx_invoice_order` (`order_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `invoice`
--

LOCK TABLES `invoice` WRITE;
/*!40000 ALTER TABLE `invoice` DISABLE KEYS */;
INSERT INTO `invoice` VALUES (1,'INV-2026-4731','WM-2026-4731',1,'Sophia Williams','sophia@wardrobemuse.com','+91 98200 55667','12 Fashion Boulevard, Downtown, Mumbai - 400001',1,'Velvet Silk Boutique - Downtown',1499.00,0.00,0.00,0.00,1499.00,'COD','Cash on Delivery (Pending)','Order Confirmed','2026-11-03 06:33:45','2026-11-03 06:33:45'),(2,'INV-2026-5836','WM-2026-5836',1,'Sophia Williams','sophia@wardrobemuse.com','+91 98200 55667','12 Fashion Boulevard, Downtown, Mumbai - 400001',1,'Velvet Silk Boutique - Downtown',1899.00,0.00,0.00,0.00,1899.00,'COD','Cash on Delivery (Pending)','Order Confirmed','2026-11-03 06:40:44','2026-11-03 06:40:44');
/*!40000 ALTER TABLE `invoice` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `local_store`
--

DROP TABLE IF EXISTS `local_store`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `local_store` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(150) NOT NULL,
  `address` varchar(255) NOT NULL,
  `city` varchar(50) NOT NULL DEFAULT 'Mumbai',
  `pincode` varchar(10) NOT NULL DEFAULT '400001',
  `phone` varchar(25) NOT NULL,
  `distance_km` decimal(3,1) NOT NULL DEFAULT 2.0,
  `status` varchar(50) NOT NULL DEFAULT 'Open Now',
  `prep_time_mins` int(11) NOT NULL DEFAULT 8,
  `express_available` tinyint(1) NOT NULL DEFAULT 1,
  `store_id` int(11) DEFAULT NULL,
  `owner_name` varchar(100) DEFAULT 'Store Owner',
  `email` varchar(100) DEFAULT 'boutique@wardrobemuse.com',
  `latitude` decimal(10,6) DEFAULT 18.922000,
  `longitude` decimal(10,6) DEFAULT 72.834700,
  `manager_user_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `local_store`
--

LOCK TABLES `local_store` WRITE;
/*!40000 ALTER TABLE `local_store` DISABLE KEYS */;
INSERT INTO `local_store` VALUES (1,'Velvet Silk Boutique - Downtown','12 Fashion Boulevard, Downtown Core','Mumbai','400001','+91 98201 12345',1.8,'Open Now',8,1,1,'Elena Vance','manager@downtownboutique.com',18.922000,72.834700,2),(2,'Muse Studio - Midtown','45 Galleria Avenue, High Street Mall','Mumbai','400013','+91 98202 67890',3.2,'Open Now',10,1,2,'Claire Dupont','midtown@wardrobemuse.com',18.922000,72.834700,9),(3,'Westside Chic Boutique','88 Ocean Drive, West Promenade','Mumbai','400050','+91 98203 11223',4.5,'Open Now',12,1,3,'Aria Kensington','westside@wardrobemuse.com',18.922000,72.834700,10);
/*!40000 ALTER TABLE `local_store` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_item`
--

DROP TABLE IF EXISTS `order_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `order_item` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `order_id` varchar(50) NOT NULL,
  `product_id` int(11) NOT NULL,
  `product_name` varchar(180) NOT NULL,
  `product_image` varchar(255) NOT NULL,
  `size` varchar(15) NOT NULL,
  `color` varchar(50) DEFAULT NULL,
  `price` decimal(10,2) NOT NULL,
  `quantity` int(11) NOT NULL DEFAULT 1,
  `item_total` decimal(10,2) NOT NULL,
  `order_item_id` int(11) DEFAULT NULL,
  `store_id` int(11) DEFAULT 1,
  PRIMARY KEY (`id`),
  KEY `order_id` (`order_id`),
  KEY `product_id` (`product_id`),
  CONSTRAINT `order_item_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE CASCADE,
  CONSTRAINT `order_item_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_item`
--

LOCK TABLES `order_item` WRITE;
/*!40000 ALTER TABLE `order_item` DISABLE KEYS */;
INSERT INTO `order_item` VALUES (1,'WM-2026-1084',1,'Black Evening Gown','images/gown.jpg','M','Wine & Burgundy',1499.00,1,1499.00,1,1),(2,'WM-2026-3481',3,'Red Anarkali Suit','images/anarkali.jpg','M','Dusty Rose & Gold',2799.00,1,2799.00,2,1),(3,'WM-2026-5264',1,'Black Evening Gown','images/gown.jpg','M','Wine & Burgundy',1499.00,1,1499.00,NULL,1),(4,'WM-2026-2101',2,'Tailored Royal Velvet Blazer','images/tops.jpg','M','Rich Black',1899.00,1,1899.00,NULL,2),(5,'WM-2026-3201',3,'Red Anarkali Suit','images/anarkali.jpg','M','Dusty Rose & Gold',2799.00,1,2799.00,NULL,3),(6,'WM-2026-8193',42,'Sage Green Oversized Fleece Hoodie & Jogger Set','images/winter-01.jpg','M','Sage Green',1899.00,1,1899.00,NULL,1),(7,'WM-2026-4444',10,'Gilded Pearl & Crystal Halo Stud Earrings','images/buy3-01.jpg','M','Gold & Crystal',899.00,1,899.00,NULL,1),(8,'WM-2026-1873',33,'Rose Gold Sequin Cami & Noir Skater Skirt Set','images/insta5-01.jpg','M','Rose Gold & Noir',1699.00,1,1699.00,NULL,1),(9,'WM-2026-3455',5,'Denim Jeans','images/jeans.jpg','M','Classic Indigo',999.00,1,999.00,NULL,1),(10,'WM-2026-3455',36,'Skyline High-Rise Wide-Leg Denim Jeans','images/new3-01.jpg','M','Light Bleach Wash',1399.00,1,1399.00,NULL,1),(11,'WM-2026-4731',1,'Black Evening Gown','images/gown.jpg','M','Wine & Burgundy',1499.00,1,1499.00,NULL,1),(12,'WM-2026-5836',2,'Tailored Royal Noir Trouser Suit','images/tops.jpg','M','Rich Black',1899.00,1,1899.00,NULL,1);
/*!40000 ALTER TABLE `order_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_tracking`
--

DROP TABLE IF EXISTS `order_tracking`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `order_tracking` (
  `tracking_id` int(11) NOT NULL AUTO_INCREMENT,
  `order_id` varchar(50) NOT NULL,
  `status` varchar(60) NOT NULL,
  `status_code` int(11) NOT NULL DEFAULT 1,
  `updated_by_role` varchar(40) NOT NULL DEFAULT 'SYSTEM',
  `updated_by_id` int(11) DEFAULT NULL,
  `notes` text DEFAULT NULL,
  `location` varchar(100) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`tracking_id`),
  KEY `idx_ot_order_id` (`order_id`),
  KEY `idx_ot_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_tracking`
--

LOCK TABLES `order_tracking` WRITE;
/*!40000 ALTER TABLE `order_tracking` DISABLE KEYS */;
INSERT INTO `order_tracking` VALUES (1,'WM-2026-1084','Order Placed',1,'CUSTOMER',NULL,'Customer placed order via Wardrobe Muse',NULL,'2026-11-18 11:58:27'),(2,'WM-2026-1084','Payment Confirmed',2,'SYSTEM',NULL,'Payment of ?1,349.10 verified via UPI',NULL,'2026-11-18 11:58:27'),(3,'WM-2026-1084','Order Confirmed',3,'ADMIN',NULL,'Order confirmed by operations team',NULL,'2026-11-18 11:58:27'),(4,'WM-2026-1084','Preparing Your Order',4,'BOUTIQUE_MANAGER',NULL,'Velvet Silk Boutique started garment inspection and styling',NULL,'2026-11-18 11:58:27'),(5,'WM-2026-1084','Packed',5,'BOUTIQUE_MANAGER',NULL,'Garment packed in luxury Wardrobe Muse box with garment bag',NULL,'2026-11-18 11:58:27'),(6,'WM-2026-1084','Picked Up by Delivery Partner',6,'DELIVERY_PARTNER',NULL,'Rider Alex Reynolds picked up package from Velvet Silk Boutique',NULL,'2026-11-18 11:58:27'),(7,'WM-2026-1084','Out for Delivery',7,'DELIVERY_PARTNER',NULL,'Rider is out for express delivery to 12 Fashion Boulevard',NULL,'2026-11-18 11:58:27'),(8,'WM-2026-1084','Delivered',8,'DELIVERY_PARTNER',NULL,'Handed over safely to customer Sophia Williams',NULL,'2026-11-18 11:58:27'),(9,'WM-2026-5836','Order Confirmed',3,'ADMIN',4,'Admin updated status to Order Confirmed',NULL,'2026-11-18 12:27:49'),(10,'WM-2026-5836','Delivery Partner Assigned',3,'ADMIN',NULL,'Delivery partner assigned for order dispatch',NULL,'2026-11-18 12:27:55'),(11,'WM-2026-5836','Out for Delivery',7,'ADMIN',4,'Admin updated status to Out for Delivery',NULL,'2026-11-18 12:28:01'),(12,'WM-2026-4731','Picked Up by Delivery Partner',6,'ADMIN',4,'Admin updated status to Picked Up by Delivery Partner',NULL,'2026-11-18 12:28:05');
/*!40000 ALTER TABLE `order_tracking` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `orders` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `order_id` varchar(50) NOT NULL,
  `user_id` int(11) NOT NULL DEFAULT 1,
  `customer_name` varchar(120) NOT NULL,
  `customer_email` varchar(120) NOT NULL,
  `customer_phone` varchar(25) NOT NULL,
  `delivery_address` text NOT NULL,
  `payment_method` varchar(50) NOT NULL DEFAULT 'CREDIT CARD',
  `payment_status` varchar(30) NOT NULL DEFAULT 'PAID',
  `subtotal` decimal(10,2) NOT NULL,
  `discount` decimal(10,2) NOT NULL DEFAULT 0.00,
  `total_amount` decimal(10,2) NOT NULL,
  `delivery_type` varchar(80) NOT NULL DEFAULT 'Express (Target ≈20 Mins)',
  `estimated_minutes` int(11) NOT NULL DEFAULT 20,
  `status` varchar(60) NOT NULL DEFAULT 'Order Confirmed',
  `status_code` int(11) NOT NULL DEFAULT 1,
  `store_id` int(11) DEFAULT 1,
  `partner_id` int(11) DEFAULT 101,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `order_code` varchar(50) DEFAULT NULL,
  `order_date` datetime DEFAULT current_timestamp(),
  `address` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `order_id` (`order_id`),
  KEY `user_id` (`user_id`),
  KEY `store_id` (`store_id`),
  KEY `partner_id` (`partner_id`),
  CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `orders_ibfk_2` FOREIGN KEY (`store_id`) REFERENCES `local_store` (`id`) ON DELETE SET NULL,
  CONSTRAINT `orders_ibfk_3` FOREIGN KEY (`partner_id`) REFERENCES `delivery_partner` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (1,'WM-2026-1084',1,'Sophia Williams','sophia@wardrobemuse.com','+91 98200 55667','12 Fashion Boulevard, Downtown Core, Mumbai — 400001','CREDIT CARD','PAID',1499.00,149.90,1349.10,'Express (Target ≈20 Mins)',16,'Delivered',4,1,101,'2026-10-02 12:25:45','WM-2026-1084','2026-10-18 20:13:30','12 Fashion Boulevard, Downtown Core, Mumbai — 400001'),(2,'WM-2026-3481',1,'Sophia Williams','sophia@wardrobemuse.com','+91 98200 55667','12 Fashion Boulevard, Downtown, Mumbai - 400001','COD','PENDING',2799.00,0.00,2799.00,'Express (Target ≈20 Mins)',20,'Delivered',4,1,101,'2026-10-12 14:10:26','WM-2026-3481','2026-10-18 20:13:30','12 Fashion Boulevard, Downtown, Mumbai - 400001'),(3,'WM-2026-5264',8,'srushti patel','srushti123@gmail.com','1234567890','12 Fashion Boulevard, Downtown, Mumbai - 400001','COD','PENDING',1499.00,0.00,1499.00,'Express (Target ≈20 Mins)',20,'Delivered',4,1,101,'2026-10-18 16:09:56',NULL,'2026-10-18 21:39:56',NULL),(4,'WM-2026-2101',1,'Sophia Williams','sophia@wardrobemuse.com','+91 98200 55667','45 Galleria Avenue, High Street Mall, Midtown ÔÇö 400013','CREDIT CARD','PAID',1899.00,0.00,1899.00,'Express (Target Ôëê20 Mins)',15,'Delivered',4,2,102,'2026-10-19 15:18:13','WM-2026-2101','2026-10-19 20:48:13','45 Galleria Avenue, High Street Mall, Midtown ÔÇö 400013'),(5,'WM-2026-3201',1,'Sophia Williams','sophia@wardrobemuse.com','+91 98200 55667','88 Ocean Drive, West Promenade, Mumbai ÔÇö 400050','CREDIT CARD','PAID',2799.00,0.00,2799.00,'Express (Target Ôëê20 Mins)',20,'Delivered',4,3,103,'2026-10-19 15:18:13','WM-2026-3201','2026-10-19 20:48:13','88 Ocean Drive, West Promenade, Mumbai ÔÇö 400050'),(6,'WM-2026-8193',1,'Sophia Williams','sophia@wardrobemuse.com','+91 98200 55667','12 Fashion Boulevard, Downtown, Mumbai - 400001','COD','PENDING',1899.00,0.00,1899.00,'Express (Target ≈20 Mins)',20,'Order Confirmed',1,1,101,'2026-10-20 15:25:48',NULL,'2026-10-20 20:55:48',NULL),(7,'WM-2026-4444',4,'Admin User','admin@wardrobemuse.com','+91 98200 00001','12 Fashion Boulevard, Downtown, Mumbai - 400001','COD','PENDING',899.00,0.00,899.00,'Express (Target ≈20 Mins)',20,'Order Confirmed',1,1,101,'2026-10-20 15:28:18',NULL,'2026-10-20 20:58:18',NULL),(10,'TEST-ORD-1793020055',1,'Test Customer','919876543210@wardrobemuse.com','+91 98765 43210','Flat 402, Heritage Heights, Downtown Boutique District, Ahmedabad','CREDIT CARD','PENDING',0.00,0.00,0.00,'Local Express (~20 Mins)',20,'Order Confirmed',1,1,101,'2026-10-26 13:07:35',NULL,'2026-10-26 18:37:35',NULL),(11,'WM-2026-1873',1,'Sophia Williams','sophia@wardrobemuse.com','+91 98200 55667','12 Fashion Boulevard, Downtown, Mumbai - 400001','COD','PENDING',1699.00,0.00,1699.00,'Express (Target ≈20 Mins)',20,'Order Confirmed',1,1,101,'2026-10-26 13:17:34',NULL,'2026-10-26 18:47:34',NULL),(12,'WM-2026-3455',8,'srushti patel','srushti123@gmail.com','1234567890','12 Fashion Boulevard, Downtown, Mumbai - 400001','COD','PENDING',2398.00,0.00,2398.00,'Express (Target ≈20 Mins)',20,'Order Confirmed',1,1,101,'2026-11-01 16:18:09',NULL,'2026-11-01 21:48:09',NULL),(13,'WM-2026-4731',1,'Sophia Williams','sophia@wardrobemuse.com','+91 98200 55667','12 Fashion Boulevard, Downtown, Mumbai - 400001','COD','PENDING',1499.00,0.00,1499.00,'Express (Target ≈20 Mins)',20,'Picked Up by Delivery Partner',6,1,101,'2026-11-03 06:33:45',NULL,'2026-11-03 12:03:45',NULL),(14,'WM-2026-5836',1,'Sophia Williams','sophia@wardrobemuse.com','+91 98200 55667','12 Fashion Boulevard, Downtown, Mumbai - 400001','COD','PENDING',1899.00,0.00,1899.00,'Express (Target ≈20 Mins)',20,'Out for Delivery',7,1,101,'2026-11-03 06:40:44',NULL,'2026-11-03 12:10:44',NULL);
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `payments`
--

DROP TABLE IF EXISTS `payments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `payments` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `payment_id` varchar(100) NOT NULL,
  `order_id` varchar(50) NOT NULL,
  `user_id` int(11) DEFAULT NULL,
  `razorpay_order_id` varchar(100) DEFAULT NULL,
  `razorpay_payment_id` varchar(100) DEFAULT NULL,
  `razorpay_signature` varchar(255) DEFAULT NULL,
  `payment_method` varchar(50) NOT NULL DEFAULT 'UPI',
  `upi_id` varchar(100) DEFAULT NULL,
  `amount` decimal(10,2) NOT NULL,
  `currency` varchar(10) NOT NULL DEFAULT 'INR',
  `status` varchar(30) NOT NULL DEFAULT 'Pending',
  `error_code` varchar(100) DEFAULT NULL,
  `error_description` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `payment_id` (`payment_id`),
  KEY `idx_payments_order_id` (`order_id`),
  KEY `idx_payments_user_id` (`user_id`),
  KEY `idx_payments_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `payments`
--

LOCK TABLES `payments` WRITE;
/*!40000 ALTER TABLE `payments` DISABLE KEYS */;
INSERT INTO `payments` VALUES (1,'pay_rzp_1084','WM-2026-1084',1,'order_rzp_1084','pay_rzp_1084',NULL,'UPI',NULL,1349.10,'INR','Successful',NULL,NULL,'2026-11-18 11:58:27','2026-11-18 11:58:27'),(2,'pay_rzp_2101','WM-2026-2101',1,'order_rzp_2101','pay_rzp_2101',NULL,'RAZORPAY',NULL,1899.00,'INR','Successful',NULL,NULL,'2026-11-18 11:58:27','2026-11-18 11:58:27'),(3,'pay_rzp_3201','WM-2026-3201',1,'order_rzp_3201','pay_rzp_3201',NULL,'UPI_QR',NULL,2799.00,'INR','Successful',NULL,NULL,'2026-11-18 11:58:27','2026-11-18 11:58:27');
/*!40000 ALTER TABLE `payments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `product`
--

DROP TABLE IF EXISTS `product`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `product` (
  `id` int(11) NOT NULL,
  `name` varchar(180) NOT NULL,
  `brand` varchar(100) NOT NULL,
  `category_code` varchar(50) NOT NULL,
  `style` varchar(100) DEFAULT NULL,
  `color` varchar(100) DEFAULT NULL,
  `price` decimal(10,2) NOT NULL,
  `old_price` decimal(10,2) DEFAULT NULL,
  `discount` varchar(25) DEFAULT NULL,
  `rating` decimal(2,1) NOT NULL DEFAULT 4.8,
  `reviews_count` int(11) NOT NULL DEFAULT 0,
  `description` text DEFAULT NULL,
  `image_url` varchar(255) NOT NULL,
  `images_json` text DEFAULT NULL,
  `sizes` varchar(100) NOT NULL DEFAULT 'XS,S,M,L,XL',
  `is_express` tinyint(1) NOT NULL DEFAULT 1,
  `collection` varchar(50) DEFAULT 'best',
  `badge` varchar(50) DEFAULT 'BEST SELLER',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `stock` int(11) NOT NULL DEFAULT 10,
  `product_id` int(11) DEFAULT NULL,
  `image` varchar(255) DEFAULT NULL,
  `category_id` int(11) DEFAULT NULL,
  `colour` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `category_code` (`category_code`),
  CONSTRAINT `product_ibfk_1` FOREIGN KEY (`category_code`) REFERENCES `category` (`code`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `product`
--

LOCK TABLES `product` WRITE;
/*!40000 ALTER TABLE `product` DISABLE KEYS */;
INSERT INTO `product` VALUES (1,'Black Evening Gown','Wardrobe Muse','gown','Party Wear / Glam','Wine & Burgundy',1499.00,1999.00,'25% OFF',4.9,128,'Crafted from liquid-silk satin fabric, this evening dress combines modern glamour with timeless drape. Perfect for galas, festive events, and special evenings.','images/gown.jpg','[\"images/gown.jpg\"]','XS,S,M,L,XL',1,'best','BEST SELLER','2026-10-02 12:25:45',7,1,'images/gown.jpg',1,'Wine & Burgundy'),(2,'Tailored Royal Noir Trouser Suit','Muse Studio','kurti','Power & Chic','Rich Black',1899.00,2400.00,'20% OFF',4.8,94,'Structured double-breasted velvet blazer with brushed gold buttons. Exudes confidence, power, and chic modern style for both boardroom and dinner.','images/tops.jpg','[\"images/tops.jpg\", \"images/style1-01.jpg\", \"images/style1-02.jpg\"]','S,M,L,XL',1,'new','NEW ARRIVAL','2026-10-02 12:25:45',10,2,'images/tops.jpg',2,'Rich Black'),(3,'Red Anarkali Suit','Heritage Elegance','anarkali','Traditional & Royal','Dusty Rose & Gold',2799.00,3500.00,'20% OFF',5.0,156,'Pure silk ethnic gown with intricate zardozi embroidery along the neckline and hem. Handcrafted for weddings, festive occasions, and special gatherings.','images/anarkali.jpg','[\"images/anarkali.jpg\"]','XS,S,M,L,XL,XXL',1,'best','FESTIVE EDIT','2026-10-02 12:25:45',9,3,'images/anarkali.jpg',3,'Dusty Rose & Gold'),(5,'Denim Jeans','Wardrobe Muse Denim','jeans','Casual Chic','Classic Indigo',999.00,1399.00,'28% OFF',4.8,210,'Premium stretch-cotton denim crafted to sculpt and contour naturally. Features contrast stitching and comfortable all-day wear.','images/jeans.jpg','[\"images/jeans.jpg\"]','26,28,30,32,34',1,'best','BEST FIT','2026-10-02 12:25:45',13,5,'images/jeans.jpg',5,'Classic Indigo'),(6,'Ivory Ruched Halter Neck Midi Dress','Aura Studio','party','Bold & Glam','Champagne Gold',2199.00,2800.00,'22% OFF',4.9,142,'Sophisticated pearl white ruched halter-neck bodycon midi dress featuring figure-flattering shirred side seams.','images/new2-01.jpg','[\"images/new2-01.jpg\", \"images/new2-02.jpg\", \"images/new2-03.jpg\"]','XS,S,M,L',1,'limited','LIMITED EDITION','2026-10-02 12:25:45',9,6,'images/new2-01.jpg',6,'Champagne Gold'),(7,'Handcrafted Italian Leather Handbag','Muse Cuir','accessories','Timeless Luxury','Caramel Tan',2499.00,3200.00,'22% OFF',5.0,88,'Full-grain calfskin leather bag with custom brass hardware. Sourced from local artisanal workshops. Includes detachable crossbody strap and dust protective pouch.','images/category-bags-01.jpg','[\"images/category-bags-01.jpg\", \"images/category-bags-02.jpg\", \"images/category-bags-03.jpg\"]','One Size',1,'best','ICONIC','2026-10-02 12:25:45',7,7,'images/category-bags-01.jpg',7,'Caramel Tan'),(9,'Cashmere Trench Coat','Westside Chic Boutique','casual','Modern Minimalist','Camel Beige',3299.00,4200.00,'22% OFF',4.9,110,'Finely woven wool trench coat with tailored storm flap and removable tie belt. An elegant, versatile wardrobe staple for cool weather.','images/coat.jpg','[\"images/coat.jpg\"]','S,M,L,XL',0,'winter','WINTER LUXE','2026-10-02 12:25:45',8,9,'images/coat.jpg',8,'Camel Beige'),(10,'Gilded Pearl & Crystal Halo Stud Earrings','Aura Jewels','accessories','Opulent & Royal','Gold & Crystal',899.00,1200.00,'25% OFF',4.9,65,'Gilded stud earrings with freshwater pearls and halo crystal accents. Designed for timeless elegance and everyday sophistication.','images/buy3-01.jpg','[\"images/buy3-01.jpg\", \"images/buy3-02.jpg\"]','One Size',1,'best','JEWEL','2026-10-02 12:25:45',35,10,'images/buy3-01.jpg',7,'Gold & Crystal'),(11,'Bordeaux Satin Cowl-Neck Evening Slip Gown','Muse Essentials','gown','Effortless Chic','Emerald Green',1899.00,1750.00,'26% OFF',4.7,82,'Liquid satin slip dress in rich Bordeaux with cowl neckline and adjustable straps. A graceful silhouette for evening gatherings.','images/dress.jpg','[\"images/dress.jpg\"]','XS,S,M,L',1,'summer','SUMMER EDIT','2026-10-02 12:25:45',8,11,'images/dress.jpg',1,'Emerald Green'),(13,'Nude Flap Mini Crossbody Bag with Silk Scarf','Wardrobe Muse','accessories',NULL,NULL,1199.00,NULL,NULL,4.9,0,'Structured nude-beige vegan leather mini flap bag with gold turn-lock closure and floral silk scarf wrapped top handle.','images/buy1-01.jpg','[\"images/buy1-01.jpg\", \"images/buy1-02.jpg\"]','S,M',1,'best','BEST SELLER','2026-10-18 16:15:56',10,13,'images/buy1-01.jpg',7,NULL),(14,'Royal Ivory Gold Embroidered Bridal Lehenga Set','Wardrobe Muse','anarkali','Bridal & Regal','Ivory & Gold',4999.00,6500.00,'23% OFF',5.0,18,'Opulent ivory and champagne gold couture bridal lehenga lavishly embellished with hand-stitched zardozi, sequins, matching blouse, and sheer veil.','images/dress-01.jpg','[\"images/dress-01.jpg\", \"images/dress-02.jpg\", \"images/dress-03.jpg\"]','XS,S,M,L,XL',1,'best','COUTURE','2026-10-20 14:22:35',5,14,'images/dress-01.jpg',3,'Ivory & Gold'),(15,'Blush Pink Tiered Tulle Princess Ballgown','Wardrobe Muse','gown','Red Carpet Glamour','Blush Pink',3499.00,4200.00,'17% OFF',4.9,14,'Romantic fairytale blush pink evening ballgown with a pleated corset bodice and cascading tiered tulle volume skirt.','images/best1-01.jpg','[\"images/best1-01.jpg\"]','XS,S,M,L',1,'best','BEST SELLER','2026-10-20 14:22:35',9,15,'images/best1-01.jpg',1,'Blush Pink'),(16,'Aura Champagne Shimmer Metallic Column Gown','Aura Studio','party','Cocktail & Evening','Champagne Gold',2899.00,3500.00,'17% OFF',4.8,12,'Dazzling champagne gold metallic lam?? column evening gown with crystal-embellished waist detail and sheer draped shawl.','images/best1-01.jpg.jpg','[\"images/best1-01.jpg.jpg\", \"images/best1-02.jpg.jpg\", \"images/best1-03.jpg.jpg\"]','XS,S,M,L',1,'party','GLAM EDIT','2026-10-20 14:22:35',8,16,'images/best1-01.jpg.jpg',6,'Champagne Gold'),(17,'Monochrome Cream Tailored Relaxed Trouser Suit','Muse Tailoring','kurti','Modern Chic','Cream Ivory',2399.00,2999.00,'20% OFF',4.9,22,'Relaxed-tailoring ivory cream pantsuit featuring a fluid blazer jacket, wide-leg trousers, and fine pinstriped inner shirt.','images/best2-01.jpg.jpg','[\"images/best2-01.jpg.jpg\", \"images/best2-02.jpg.jpg\", \"images/best2-03.jpg.jpg\"]','S,M,L,XL',1,'best','NEW ARRIVAL','2026-10-20 14:22:35',10,17,'images/best2-01.jpg.jpg',2,'Cream Ivory'),(18,'Lumiere Champagne Satin Crystal Bridal Stilettos','Muse Studio','accessories','Evening & Bridal','Champagne',1899.00,2400.00,'21% OFF',4.9,31,'Champagne satin celebration stilettos adorned with fine crystal clusters and cushioned arch support for comfortable wear.','images/best3-01.jpg','[\"images/best3-01.jpg\", \"images/best3-02.jpg\", \"images/best3-03.jpg\"]','36,37,38,39,40',1,'best','BRIDAL LUXE','2026-10-20 14:22:35',12,18,'images/best3-01.jpg',7,'Champagne'),(19,'Noir Oversized Tailored Blazer & Leather Trouser Set','Muse Studio','kurti','Street Elegance','Classic Black',2299.00,2800.00,'18% OFF',4.8,19,'Contemporary urban street-chic oversized black boyfriend blazer paired with high-waist faux-leather tapered pants and white sneakers.','images/best4-01.jpg','[\"images/best4-01.jpg\", \"images/best4-02.jpg\", \"images/best4-03.jpg\"]','XS,S,M,L',1,'best','TRENDING','2026-10-20 14:22:35',10,19,'images/best4-01.jpg',2,'Classic Black'),(20,'Ivory Pointed-Toe Leather Stiletto Ankle Booties','Muse Studio','accessories','Modern Luxe','Ivory White',1999.00,2600.00,'23% OFF',4.9,15,'Pointed-toe leather ankle booties with sleek stiletto heel and inner zip. Sharp, sophisticated footwear crafted for urban chic.','images/buy2-01.jpg','[\"images/buy2-01.jpg\", \"images/buy2-02.jpg\", \"images/buy2-03.jpg\"]','36,37,38,39,40',1,'best','STAFF PICK','2026-10-20 14:22:35',10,20,'images/buy2-01.jpg',7,'Ivory White'),(21,'Celestial Crescent Moon & Star Gold Lariat Necklace','Aura Jewels','accessories','Fine Jewellery','18K Gold',799.00,1100.00,'27% OFF',4.9,45,'Minimalist 18K gold-plated lariat necklace featuring pav??-encrusted crescent moon and delicate star charms on an adjustable fine link chain.','images/accessories-01.jpg','[\"images/accessories-01.jpg\", \"images/accessories-02.jpg\", \"images/accessories-03.jpg\"]','One Size',1,'best','POPULAR','2026-10-20 14:22:35',30,21,'images/accessories-01.jpg',7,'18K Gold'),(22,'Heritage Antique Gold Pearl Chandelier Jhumkas','Royal Heirloom','accessories','Traditional Royalty','Antique Gold',949.00,1350.00,'30% OFF',4.9,28,'Traditional temple-inspired antique gold chandelier earrings with floral stud motif, bell jhumka drop, and cascading seed pearl tassels.','images/category-jewellery-01.jpg','[\"images/category-jewellery-01.jpg\", \"images/category-jewellery-02.jpg\"]','One Size',1,'best','HANDCRAFTED','2026-10-20 14:22:35',20,22,'images/category-jewellery-01.jpg',7,'Antique Gold'),(23,'Berry Botanical Printed Cotton Anarkali Maxi Dress','Muse Essentials','anarkali','Ethnic Casual','Plum Berry',1599.00,1999.00,'20% OFF',4.7,16,'Breathable plum berry cotton Anarkali flare dress with romantic botanical floral block print, round neck, and empire waist.','images/category-dress-01.jpg','[\"images/category-dress-01.jpg\", \"images/category-dress-02.jpg\"]','S,M,L,XL,XXL',1,'new','COMFORT FIT','2026-10-20 14:22:35',15,23,'images/category-dress-01.jpg',3,'Plum Berry'),(24,'Blush Patchwork Organza Puff-Sleeve Crop Blouse','Muse Atelier','casual','Romantic Boho','Pastel Pink',1199.00,1500.00,'20% OFF',4.8,20,'Ethereal pastel pink textured organza crop top with voluminous sheer puff sleeves and romantic sweetheart neckline.','images/category-top-01.jpg','[\"images/category-top-01.jpg\", \"images/category-top-02.jpg\", \"images/category-top-03.jpg\"]','XS,S,M,L',1,'summer','SUMMER EDIT','2026-10-20 14:22:35',15,24,'images/category-top-01.jpg',8,'Pastel Pink'),(25,'Sand Relaxed Linen Resort Shirt & Trouser Co-ord','Muse Riviera','casual','Resort Wear','Sand Oatmeal',1799.00,2200.00,'18% OFF',4.8,17,'Summer-ready oatmeal sand breathable linen-cotton two-piece resort set with relaxed camp-collar shirt and easy drawstring pants.','images/coord.jpg','[\"images/coord.jpg\"]','S,M,L,XL',1,'summer','RESORT WEAR','2026-10-20 14:22:35',12,25,'images/coord.jpg',8,'Sand Oatmeal'),(26,'Papillon Pave Diamond Butterfly Pendant Necklace','Aura Jewels','accessories','Fine Jewellery','Yellow Gold',849.00,1200.00,'29% OFF',4.9,36,'Delicate yellow gold fine chain necklace highlighted by a sparkling butterfly silhouette pendant set with micropav?? cubic zirconia.','images/look3-01.jpg','[\"images/look3-01.jpg\", \"images/look3-02.jpg\", \"images/look3-03.jpg\"]','One Size',1,'best','GIFT PICK','2026-10-20 14:22:35',25,26,'images/look3-01.jpg',7,'Yellow Gold'),(27,'Kenneth Scott Rose Gold Mesh Classic Wristwatch','Kenneth Scott','accessories','Timepiece','Rose Gold',1699.00,2500.00,'32% OFF',4.9,41,'Refined women analog quartz timepiece with a minimalist round white dial and polished rose gold stainless steel mesh strap in gift box.','images/look4-01.jpg','[\"images/look4-01.jpg\", \"images/look4-02.jpg\", \"images/look4-03.jpg\"]','One Size',1,'best','LIMITED EDITION','2026-10-20 14:22:35',15,27,'images/look4-01.jpg',7,'Rose Gold'),(28,'Emerald Starlight Sequin Slit Evening Gown','Aura Studio','party','Red Carpet Glam','Emerald Green',2999.00,3800.00,'21% OFF',4.9,11,'Red-carpet glamour midnight emerald sequin-encrusted evening gown with delicate spaghetti straps and alluring side leg slit.','images/style2-01.jpg','[\"images/style2-01.jpg\", \"images/style2-02.jpg\", \"images/style2-03.jpg\"]','XS,S,M,L',1,'party','RED CARPET','2026-10-20 14:22:35',7,28,'images/style2-01.jpg',6,'Emerald Green'),(29,'Marigold Imperial Zardozi Bridal Lehenga Set','Royal Heirloom','anarkali','Heritage Bridal','Mustard Marigold',4499.00,5999.00,'25% OFF',5.0,14,'Majestic bridal canary-yellow and mustard silk lehenga featuring opulent heritage gold zardozi motifs, heavy border, and sheer embellished dupatta.','images/style3-01.jpg','[\"images/style3-01.jpg\", \"images/style3-02.jpg\", \"images/style3-03.jpg\"]','S,M,L,XL',1,'best','ROYAL COUTURE','2026-10-20 14:22:35',5,29,'images/style3-01.jpg',3,'Mustard Marigold'),(30,'Coastal White Open-Knit Crop Sweater','Muse Essentials','casual','Beach Casual','Off-White',1099.00,1450.00,'24% OFF',4.7,25,'Breezy open-work crochet knit crop sweater in off-white, designed for relaxed coastal layering over camisoles and denim.','images/summer-01.jpg','[\"images/summer-01.jpg\", \"images/summer-02.jpg\", \"images/summer-03.jpg\"]','XS,S,M,L',1,'summer','BEACH EDIT','2026-10-20 14:22:35',18,30,'images/summer-01.jpg',8,'Off-White'),(31,'Azure Linen Camp-Collar Shirt & Navy Tailored Shorts Set','Muse Riviera','casual','Summer City','Sky Blue & Navy',1499.00,1899.00,'21% OFF',4.8,19,'Crisp sky-blue short-sleeve resort shirt with navy tailored city walking shorts.','images/insta1-01.jpg','[\"images/insta1-01.jpg\", \"images/insta1-02.jpg\", \"images/insta1-03.jpg\"]','S,M,L,XL',1,'summer','SUMMER EDIT','2026-10-20 14:22:35',12,31,'images/insta1-01.jpg',8,'Sky Blue & Navy'),(32,'Mocha Oversized Relaxed Poplin Shirt','Muse Essentials','casual','Minimalist Everyday','Mocha Brown',1199.00,1500.00,'20% OFF',4.7,18,'Rich cocoa brown relaxed-fit cotton poplin button-up shirt with dropped shoulders and chest pocket.','images/insta2-01.jpg','[\"images/insta2-01.jpg\", \"images/insta2-02.jpg\", \"images/insta2-03.jpg\"]','S,M,L,XL',1,'casual','DAILY LUXE','2026-10-20 14:22:35',15,32,'images/insta2-01.jpg',8,'Mocha Brown'),(33,'Rose Gold Sequin Cami & Noir Skater Skirt Set','Aura Studio','party','Night Out','Rose Gold & Noir',1699.00,2199.00,'23% OFF',4.9,23,'Party-ready shimmering rose gold disc sequin camisole top with a high-waisted flared black skater skirt.','images/insta5-01.jpg','[\"images/insta5-01.jpg\", \"images/insta5-02.jpg\", \"images/insta5-03.jpg\"]','XS,S,M,L',1,'party','PARTY READY','2026-10-20 14:22:35',10,33,'images/insta5-01.jpg',6,'Rose Gold & Noir'),(34,'Noir Minimalist Square-Toe Heeled Sandals','Muse Studio','accessories','Modern Glam','Midnight Noir',1599.00,2100.00,'24% OFF',4.8,16,'Minimalist noir square-toe sandals with architectural block heel and soft straps. Modern and easy to pair.','images/look2-01.jpg','[\"images/look2-01.jpg\", \"images/look2-02.jpg\", \"images/look2-03.jpg\"]','36,37,38,39,40',1,'best','ESSENTIAL HEEL','2026-10-20 14:22:35',12,34,'images/look2-01.jpg',7,'Midnight Noir'),(35,'Terra Botanical Halter Pleated Midi Dress','Muse Atelier','casual','Boho Elegant','Terracotta Floral',1599.00,1999.00,'20% OFF',4.8,14,'Warm terracotta and cream floral print halter-neck midi sundress with gathered tier hem.','images/new1-01.jpg.jpg','[\"images/new1-01.jpg.jpg\"]','XS,S,M,L',1,'casual','SUNSHINE EDIT','2026-10-20 14:22:35',10,35,'images/new1-01.jpg.jpg',8,'Terracotta Floral'),(36,'Skyline High-Rise Wide-Leg Denim Jeans','Wardrobe Muse Denim','jeans','Vintage Denim','Light Bleach Wash',1399.00,1799.00,'22% OFF',4.9,29,'Light-wash vintage bleached wide-leg denim jeans with high waist and relaxed silhouette.','images/new3-01.jpg','[\"images/new3-01.jpg\", \"images/new3-02.jpg\", \"images/new3-03.jpg\"]','26,28,30,32,34',1,'best','TOP RATED','2026-10-20 14:22:35',15,36,'images/new3-01.jpg',5,'Light Bleach Wash'),(37,'Ginkgo Camel Wool Longline Overcoat','Westside Chic Boutique','casual','Winter Luxe','Camel Beige',3499.00,4400.00,'20% OFF',4.9,18,'Warm camel wool longline overcoat with notched lapels and horn buttons. Tailored for effortless layering and refined warmth.','images/new4-01.jpg','[\"images/new4-01.jpg\", \"images/new4-02.jpg\", \"images/new4-03.jpg\"]','S,M,L,XL',1,'winter','ICONIC COAT','2026-10-20 14:22:35',8,37,'images/new4-01.jpg',8,'Camel Beige'),(38,'Flora White Blossom Satin A-Line Midi Dress','Muse Atelier','party','Romantic Cocktail','Floral White',1799.00,2299.00,'22% OFF',4.8,21,'Graceful lustrous white satin flared midi dress adorned with delicate pastel wildflower prints.','images/similar1-01.jpg','[\"images/similar1-01.jpg\", \"images/similar1-02.jpg\", \"images/similar1-03.jpg\"]','XS,S,M,L',1,'party','BEST DRESS','2026-10-20 14:22:35',12,38,'images/similar1-01.jpg',6,'Floral White'),(39,'Charcoal Slouchy Tailored Two-Piece Blazer Suit','Muse Tailoring','kurti','Power Casual','Charcoal Grey',2399.00,2999.00,'20% OFF',4.8,17,'Contemporary charcoal heather slouchy tailored blazer with matching relaxed wide-leg trousers.','images/similar2-01.jpg','[\"images/similar2-01.jpg\", \"images/similar2-02.jpg\", \"images/similar2-03.jpg\"]','S,M,L,XL',1,'best','POWER SUIT','2026-10-20 14:22:35',10,39,'images/similar2-01.jpg',2,'Charcoal Grey'),(40,'Blush Pink Accordion Pleated Midi Skirt','Muse Essentials','casual','Feminine Grace','Dusty Rose',1199.00,1500.00,'20% OFF',4.7,24,'Flowing dusty rose accordion knife-pleated midi skirt with stretchy elasticated waistband.','images/skirt.jpg','[\"images/skirt.jpg\"]','XS,S,M,L',1,'casual','FEMININE','2026-10-20 14:22:35',14,40,'images/skirt.jpg',8,'Dusty Rose'),(41,'Ivory Silk Tie-Neck Blouse with Jewel Buttons','Muse Atelier','casual','Classic Office & Evening','Ivory Cream',1299.00,1650.00,'21% OFF',4.9,27,'Polished ivory white fluid silk blouse featuring an elegant draped necktie collar and crystal button front.','images/tops-01.jpg','[\"images/tops-01.jpg\", \"images/tops-02.jpg\", \"images/tops-03.jpg\"]','XS,S,M,L',1,'casual','TIMELESS','2026-10-20 14:22:35',15,41,'images/tops-01.jpg',8,'Ivory Cream'),(42,'Sage Green Oversized Fleece Hoodie & Jogger Set','Muse Lounge','casual','Winter Athleisure','Sage Green',1899.00,2399.00,'21% OFF',4.9,33,'Cozy heavyweight sage green fleece oversized hooded sweatshirt with matching wide-leg lounge sweatpants.','images/winter-01.jpg','[\"images/winter-01.jpg\", \"images/winter-02.jpg\", \"images/winter-03.jpg\"]','XS,S,M,L,XL',1,'winter','COZY WINTER','2026-10-20 14:22:35',14,42,'images/winter-01.jpg',8,'Sage Green');
/*!40000 ALTER TABLE `product` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `size_recommendation`
--

DROP TABLE IF EXISTS `size_recommendation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `size_recommendation` (
  `size_id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `bust` decimal(6,2) NOT NULL,
  `waist` decimal(6,2) NOT NULL,
  `hip` decimal(6,2) NOT NULL,
  `recommended_size` varchar(20) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`size_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `size_recommendation`
--

LOCK TABLES `size_recommendation` WRITE;
/*!40000 ALTER TABLE `size_recommendation` DISABLE KEYS */;
/*!40000 ALTER TABLE `size_recommendation` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `store_product`
--

DROP TABLE IF EXISTS `store_product`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `store_product` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `product_id` int(11) NOT NULL,
  `store_id` int(11) NOT NULL,
  `stock_quantity` int(11) NOT NULL DEFAULT 0,
  `store_product_id` int(11) DEFAULT NULL,
  `size` varchar(20) DEFAULT 'All Sizes',
  `stock_qty` int(11) DEFAULT 10,
  `store_price` decimal(10,2) DEFAULT NULL,
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_store_product` (`product_id`,`store_id`),
  KEY `store_id` (`store_id`),
  CONSTRAINT `store_product_ibfk_1` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE,
  CONSTRAINT `store_product_ibfk_2` FOREIGN KEY (`store_id`) REFERENCES `local_store` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=167 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `store_product`
--

LOCK TABLES `store_product` WRITE;
/*!40000 ALTER TABLE `store_product` DISABLE KEYS */;
INSERT INTO `store_product` VALUES (1,1,1,7,1,'All Sizes',7,1499.00,'2026-11-18 12:27:26'),(2,1,2,3,2,'All Sizes',3,1499.00,'2026-10-18 14:43:30'),(3,1,3,0,3,'All Sizes',0,1499.00,'2026-10-18 14:43:30'),(4,2,1,4,4,'All Sizes',4,1899.00,'2026-10-18 14:43:30'),(5,2,2,0,5,'All Sizes',0,1899.00,'2026-10-18 14:43:30'),(6,2,3,6,6,'All Sizes',6,1899.00,'2026-10-18 14:43:30'),(7,3,1,3,7,'All Sizes',3,2799.00,'2026-10-18 14:43:30'),(8,3,2,2,8,'All Sizes',2,2799.00,'2026-10-18 14:43:30'),(9,3,3,4,9,'All Sizes',4,2799.00,'2026-10-18 14:43:30'),(13,5,1,8,13,'All Sizes',8,999.00,'2026-10-18 14:43:30'),(14,5,2,5,14,'All Sizes',5,999.00,'2026-10-18 14:43:30'),(15,5,3,0,15,'All Sizes',0,999.00,'2026-10-18 14:43:30'),(16,6,1,4,16,'All Sizes',4,2199.00,'2026-10-18 14:43:30'),(17,6,2,3,17,'All Sizes',3,2199.00,'2026-10-18 14:43:30'),(18,6,3,2,18,'All Sizes',2,2199.00,'2026-10-18 14:43:30'),(19,7,1,3,19,'All Sizes',3,2499.00,'2026-10-18 14:43:30'),(20,7,2,0,20,'All Sizes',0,2499.00,'2026-10-18 14:43:30'),(21,7,3,4,21,'All Sizes',4,2499.00,'2026-10-18 14:43:30'),(25,9,1,0,25,'All Sizes',0,3299.00,'2026-10-18 14:43:30'),(26,9,2,3,26,'All Sizes',3,3299.00,'2026-10-18 14:43:30'),(27,9,3,5,27,'All Sizes',5,3299.00,'2026-10-18 14:43:30'),(28,10,1,12,28,'All Sizes',12,899.00,'2026-10-18 14:43:30'),(29,10,2,8,29,'All Sizes',8,899.00,'2026-10-18 14:43:30'),(30,10,3,15,30,'All Sizes',15,899.00,'2026-10-18 14:43:30'),(31,11,1,5,31,'All Sizes',5,1299.00,'2026-10-18 14:43:30'),(32,11,2,3,32,'All Sizes',3,1299.00,'2026-10-18 14:43:30'),(33,11,3,0,33,'All Sizes',0,1299.00,'2026-10-18 14:43:30'),(37,13,1,10,NULL,'All Sizes',10,200.00,'2026-10-18 16:15:56'),(38,14,1,2,NULL,'All Sizes',2,4999.00,'2026-10-20 14:22:35'),(39,14,2,2,NULL,'All Sizes',2,4999.00,'2026-10-20 14:22:35'),(40,14,3,2,NULL,'All Sizes',2,4999.00,'2026-10-20 14:22:35'),(41,15,1,9,NULL,'All Sizes',9,3499.00,'2026-11-18 12:27:40'),(42,15,2,3,NULL,'All Sizes',3,3499.00,'2026-10-20 14:22:35'),(43,15,3,3,NULL,'All Sizes',3,3499.00,'2026-10-20 14:22:35'),(44,16,1,3,NULL,'All Sizes',3,2899.00,'2026-10-20 14:22:35'),(45,16,2,3,NULL,'All Sizes',3,2899.00,'2026-10-20 14:22:35'),(46,16,3,3,NULL,'All Sizes',3,2899.00,'2026-10-20 14:22:35'),(47,17,1,4,NULL,'All Sizes',4,2399.00,'2026-10-20 14:22:35'),(48,17,2,4,NULL,'All Sizes',4,2399.00,'2026-10-20 14:22:35'),(49,17,3,4,NULL,'All Sizes',4,2399.00,'2026-10-20 14:22:35'),(50,18,1,5,NULL,'All Sizes',5,1899.00,'2026-10-20 14:22:35'),(51,18,2,5,NULL,'All Sizes',5,1899.00,'2026-10-20 14:22:35'),(52,18,3,5,NULL,'All Sizes',5,1899.00,'2026-10-20 14:22:35'),(53,19,1,4,NULL,'All Sizes',4,2299.00,'2026-10-20 14:22:35'),(54,19,2,4,NULL,'All Sizes',4,2299.00,'2026-10-20 14:22:35'),(55,19,3,4,NULL,'All Sizes',4,2299.00,'2026-10-20 14:22:35'),(56,20,1,4,NULL,'All Sizes',4,1999.00,'2026-10-20 14:22:35'),(57,20,2,4,NULL,'All Sizes',4,1999.00,'2026-10-20 14:22:35'),(58,20,3,4,NULL,'All Sizes',4,1999.00,'2026-10-20 14:22:35'),(59,21,1,11,NULL,'All Sizes',11,799.00,'2026-10-20 14:22:35'),(60,21,2,11,NULL,'All Sizes',11,799.00,'2026-10-20 14:22:35'),(61,21,3,11,NULL,'All Sizes',11,799.00,'2026-10-20 14:22:35'),(62,22,1,7,NULL,'All Sizes',7,949.00,'2026-10-20 14:22:35'),(63,22,2,7,NULL,'All Sizes',7,949.00,'2026-10-20 14:22:35'),(64,22,3,7,NULL,'All Sizes',7,949.00,'2026-10-20 14:22:35'),(65,23,1,6,NULL,'All Sizes',6,1599.00,'2026-10-20 14:22:35'),(66,23,2,6,NULL,'All Sizes',6,1599.00,'2026-10-20 14:22:35'),(67,23,3,6,NULL,'All Sizes',6,1599.00,'2026-10-20 14:22:35'),(68,24,1,6,NULL,'All Sizes',6,1199.00,'2026-10-20 14:22:35'),(69,24,2,6,NULL,'All Sizes',6,1199.00,'2026-10-20 14:22:35'),(70,24,3,6,NULL,'All Sizes',6,1199.00,'2026-10-20 14:22:35'),(71,25,1,5,NULL,'All Sizes',5,1799.00,'2026-10-20 14:22:35'),(72,25,2,5,NULL,'All Sizes',5,1799.00,'2026-10-20 14:22:35'),(73,25,3,5,NULL,'All Sizes',5,1799.00,'2026-10-20 14:22:35'),(74,26,1,9,NULL,'All Sizes',9,849.00,'2026-10-20 14:22:35'),(75,26,2,9,NULL,'All Sizes',9,849.00,'2026-10-20 14:22:35'),(76,26,3,9,NULL,'All Sizes',9,849.00,'2026-10-20 14:22:35'),(77,27,1,6,NULL,'All Sizes',6,1699.00,'2026-10-20 14:22:35'),(78,27,2,6,NULL,'All Sizes',6,1699.00,'2026-10-20 14:22:35'),(79,27,3,6,NULL,'All Sizes',6,1699.00,'2026-10-20 14:22:35'),(80,28,1,3,NULL,'All Sizes',3,2999.00,'2026-10-20 14:22:35'),(81,28,2,3,NULL,'All Sizes',3,2999.00,'2026-10-20 14:22:35'),(82,28,3,3,NULL,'All Sizes',3,2999.00,'2026-10-20 14:22:35'),(83,29,1,2,NULL,'All Sizes',2,4499.00,'2026-10-20 14:22:35'),(84,29,2,2,NULL,'All Sizes',2,4499.00,'2026-10-20 14:22:35'),(85,29,3,2,NULL,'All Sizes',2,4499.00,'2026-10-20 14:22:35'),(86,30,1,7,NULL,'All Sizes',7,1099.00,'2026-10-20 14:22:35'),(87,30,2,7,NULL,'All Sizes',7,1099.00,'2026-10-20 14:22:35'),(88,30,3,7,NULL,'All Sizes',7,1099.00,'2026-10-20 14:22:35'),(89,31,1,5,NULL,'All Sizes',5,1499.00,'2026-10-20 14:22:35'),(90,31,2,5,NULL,'All Sizes',5,1499.00,'2026-10-20 14:22:35'),(91,31,3,5,NULL,'All Sizes',5,1499.00,'2026-10-20 14:22:35'),(92,32,1,6,NULL,'All Sizes',6,1199.00,'2026-10-20 14:22:35'),(93,32,2,6,NULL,'All Sizes',6,1199.00,'2026-10-20 14:22:35'),(94,32,3,6,NULL,'All Sizes',6,1199.00,'2026-10-20 14:22:35'),(95,33,1,4,NULL,'All Sizes',4,1699.00,'2026-10-20 14:22:35'),(96,33,2,4,NULL,'All Sizes',4,1699.00,'2026-10-20 14:22:35'),(97,33,3,4,NULL,'All Sizes',4,1699.00,'2026-10-20 14:22:35'),(98,34,1,5,NULL,'All Sizes',5,1599.00,'2026-10-20 14:22:35'),(99,34,2,5,NULL,'All Sizes',5,1599.00,'2026-10-20 14:22:35'),(100,34,3,5,NULL,'All Sizes',5,1599.00,'2026-10-20 14:22:35'),(101,35,1,4,NULL,'All Sizes',4,1599.00,'2026-10-20 14:22:35'),(102,35,2,4,NULL,'All Sizes',4,1599.00,'2026-10-20 14:22:35'),(103,35,3,4,NULL,'All Sizes',4,1599.00,'2026-10-20 14:22:35'),(104,36,1,6,NULL,'All Sizes',6,1399.00,'2026-10-20 14:22:35'),(105,36,2,6,NULL,'All Sizes',6,1399.00,'2026-10-20 14:22:35'),(106,36,3,6,NULL,'All Sizes',6,1399.00,'2026-10-20 14:22:35'),(107,37,1,3,NULL,'All Sizes',3,3499.00,'2026-10-20 14:22:35'),(108,37,2,3,NULL,'All Sizes',3,3499.00,'2026-10-20 14:22:35'),(109,37,3,3,NULL,'All Sizes',3,3499.00,'2026-10-20 14:22:35'),(110,38,1,5,NULL,'All Sizes',5,1799.00,'2026-10-20 14:22:35'),(111,38,2,5,NULL,'All Sizes',5,1799.00,'2026-10-20 14:22:35'),(112,38,3,5,NULL,'All Sizes',5,1799.00,'2026-10-20 14:22:35'),(113,39,1,4,NULL,'All Sizes',4,2399.00,'2026-10-20 14:22:35'),(114,39,2,4,NULL,'All Sizes',4,2399.00,'2026-10-20 14:22:35'),(115,39,3,4,NULL,'All Sizes',4,2399.00,'2026-10-20 14:22:35'),(116,40,1,5,NULL,'All Sizes',5,1199.00,'2026-10-20 14:22:35'),(117,40,2,5,NULL,'All Sizes',5,1199.00,'2026-10-20 14:22:35'),(118,40,3,5,NULL,'All Sizes',5,1199.00,'2026-10-20 14:22:35'),(119,41,1,6,NULL,'All Sizes',6,1299.00,'2026-10-20 14:22:35'),(120,41,2,6,NULL,'All Sizes',6,1299.00,'2026-10-20 14:22:35'),(121,41,3,6,NULL,'All Sizes',6,1299.00,'2026-10-20 14:22:35'),(122,42,1,5,NULL,'All Sizes',5,1899.00,'2026-10-20 14:22:35'),(123,42,2,5,NULL,'All Sizes',5,1899.00,'2026-10-20 14:22:35'),(124,42,3,5,NULL,'All Sizes',5,1899.00,'2026-10-20 14:22:35');
/*!40000 ALTER TABLE `store_product` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `style_recommendation`
--

DROP TABLE IF EXISTS `style_recommendation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `style_recommendation` (
  `recommendation_id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `occasion` varchar(80) NOT NULL,
  `style` varchar(80) NOT NULL,
  `colour` varchar(50) NOT NULL,
  `budget` decimal(10,2) NOT NULL,
  `recommended_product_id` int(11) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`recommendation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `style_recommendation`
--

LOCK TABLES `style_recommendation` WRITE;
/*!40000 ALTER TABLE `style_recommendation` DISABLE KEYS */;
/*!40000 ALTER TABLE `style_recommendation` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `users` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `first_name` varchar(60) NOT NULL,
  `last_name` varchar(60) DEFAULT NULL,
  `email` varchar(120) NOT NULL,
  `phone` varchar(25) DEFAULT NULL,
  `password` varchar(255) NOT NULL,
  `role` varchar(30) NOT NULL DEFAULT 'customer',
  `nearest_boutique_id` int(11) DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `profile_image` longtext DEFAULT NULL,
  `user_id` int(11) DEFAULT NULL,
  `full_name` varchar(100) DEFAULT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'Active',
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`),
  KEY `nearest_boutique_id` (`nearest_boutique_id`),
  CONSTRAINT `users_ibfk_1` FOREIGN KEY (`nearest_boutique_id`) REFERENCES `local_store` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'Sophia','Williams','sophia@wardrobemuse.com','+91 98200 55667','$2a$10$CycwRRSaPY/TD4f7H8U4ruFJRJ63nX7s4aWS5urVed2DYLsyD92/G','customer',1,'2026-10-02 12:25:44','data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==',1,'Sophia Williams','Active'),(2,'Downtown','Manager','manager@downtownboutique.com','+91 98201 12345','$2a$10$Th791wC.uKyWy671wtYMS.OOGjyvwzD48JXE9C/E0YSWTLW4pVwd6','store_manager',1,'2026-10-02 12:25:44',NULL,2,'Downtown Manager','Active'),(3,'Alex','Reynolds','alex@musedelivery.com','+91 98765 43210','$2a$10$V9FnWj7quwy7Unadyn8Nw.oo11m4zSf9bNaOzAKi.GQF9wrqvcLSG','delivery_partner',1,'2026-10-02 12:25:44',NULL,3,'Alex Reynolds','Active'),(4,'Admin','User','admin@wardrobemuse.com','+91 98200 00001','$2a$10$wmi5DRSii0joH1Pxc9RqjuUPHM3Vz1LKYXlSoF5GIVIne6vAOko6u','admin',1,'2026-10-02 12:25:44',NULL,4,'Admin User','Active'),(5,'Aarav','Sharma','aarav.test@example.com','9876543210','password123','customer',1,'2026-10-07 15:18:24',NULL,5,'Aarav Sharma','Active'),(6,'Emma','Watson','emma.watson.1792339400@example.com','+91 98201 12345','$2a$10$ZbDLgyFXnpKKR6nv4s7MmuzVhdzzgjPucnbZFkH5H.Bf5fIGfMFHu','customer',2,'2026-10-18 16:03:21',NULL,6,'Emma Watson','Active'),(7,'Clara','Oswald','clara.oswald.1792339400@example.com','+91 98202 67890','$2a$10$Gau2USdS5Kkl63fSCHzcQuIf46bKvHl.JW50wSR9uPLAS93d66XOq','customer',1,'2026-10-18 16:03:21',NULL,7,'Clara Oswald','Active'),(8,'srushti','patel','srushti123@gmail.com','1234567890','$2a$10$B8UokY2gGxtE.cvYSthEuOXI.qLTdWEI1L9zwJx2qladSFH8GWJTG','customer',1,'2026-10-18 16:06:57',NULL,8,'srushti patel','Active'),(9,'Claire','Dupont','midtown@wardrobemuse.com','+91 98202 67890','$2a$10$wmi5DRSii0joH1Pxc9RqjuUPHM3Vz1LKYXlSoF5GIVIne6vAOko6u','store_manager',2,'2026-10-19 15:18:13',NULL,9,'Claire Dupont','Active'),(10,'Aria','Kensington','westside@wardrobemuse.com','+91 98203 11223','$2a$10$wmi5DRSii0joH1Pxc9RqjuUPHM3Vz1LKYXlSoF5GIVIne6vAOko6u','store_manager',3,'2026-10-19 15:18:13',NULL,10,'Aria Kensington','Active'),(11,'Maya','Chen','maya@musedelivery.com','+91 98765 43211','$2a$10$wmi5DRSii0joH1Pxc9RqjuUPHM3Vz1LKYXlSoF5GIVIne6vAOko6u','delivery_partner',2,'2026-10-19 15:18:13',NULL,11,'Maya Chen','Active'),(12,'David','Kumar','david@musedelivery.com','+91 98765 43212','$2a$10$wmi5DRSii0joH1Pxc9RqjuUPHM3Vz1LKYXlSoF5GIVIne6vAOko6u','delivery_partner',3,'2026-10-19 15:18:13',NULL,12,'David Kumar','Active'),(13,'Test','Customer Verification','customer_test_330954847@example.com','+91 98765 43210','$2a$10$0i91Sga1HOL.USBP89Fv3OngROOzo8paJ.bSvr4P.GeFbWKD3phLq','customer',1,'2026-10-19 16:04:14',NULL,13,'Test Customer Verification','Active'),(14,'Tara','Deshmukh','client_auto_1793017257@example.com','+91 98200 44556','$2a$10$cp7RqH1dn72bkE2axqmKaeppOPuo9Hzf/qXz008XysLBJCp.sUcG2','customer',1,'2026-10-26 12:20:57',NULL,14,'Tara Deshmukh','Active'),(15,'Tara','Deshmukh','client_auto_1793017324@example.com','+91 98200 44556','$2a$10$rp4WwBgP.lmupbHNrWBHiup8JMB03rJdM5AbQmWtqo4dWO.rmoXc2','customer',1,'2026-10-26 12:22:04',NULL,15,'Tara Deshmukh','Active'),(16,'Arav','Sharma','arav123@gmail.com','1234567890','$2a$10$XJPSjKz.QmHV1.e4I6Bo0Ouw2rTkm.sceMD41BaxCdmFp4qMozIl6','customer',1,'2026-11-01 15:00:47',NULL,16,'Arav Sharma','Active'),(17,'archi','patel','archi123@gmail.com','1234567890','$2a$10$PU/h7uDhlR6mnzDDoKMKU.3iPvo6HlI6SNhtxWKLFq31MPPU8h6lG','customer',1,'2026-11-18 12:26:26',NULL,17,'archi patel','Active');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `virtual_try_on`
--

DROP TABLE IF EXISTS `virtual_try_on`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `virtual_try_on` (
  `try_on_id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `product_id` int(11) NOT NULL,
  `input_image_path` varchar(255) NOT NULL,
  `result_image_path` varchar(255) NOT NULL,
  `status` varchar(30) NOT NULL DEFAULT 'Completed (Prototype)',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`try_on_id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `virtual_try_on`
--

LOCK TABLES `virtual_try_on` WRITE;
/*!40000 ALTER TABLE `virtual_try_on` DISABLE KEYS */;
INSERT INTO `virtual_try_on` VALUES (1,1,1,'images/uploads/tryon_user_1_1792336991883.png','images/gown.jpg','Completed (Prototype)','2026-10-18 15:23:11'),(2,1,1,'images/uploads/tryon_user_1_1792337027045.png','images/gown.jpg','Completed (Prototype)','2026-10-18 15:23:47'),(3,1,1,'images/uploads/tryon_user_1_1792337090070.png','images/gown.jpg','Completed (Prototype)','2026-10-18 15:24:50'),(4,1,1,'images/uploads/tryon_user_1_1792337119196.png','images/gown.jpg','Completed (Prototype)','2026-10-18 15:25:19'),(5,1,1,'images/uploads/tryon_user_1_1792337227509.png','images/gown.jpg','Completed (Prototype)','2026-10-18 15:27:07'),(6,8,1,'images/uploads/tryon_user_8_1792339670259.jpg','images/gown.jpg','Completed (Prototype)','2026-10-18 16:07:50'),(7,8,2,'images/uploads/tryon_user_8_1792339689711.jpg','images/tops.jpg','Completed (Prototype)','2026-10-18 16:08:09'),(8,1,1,'images/uploads/tryon_user_1_1792425762410.jpg','images/gown.jpg','Simulation (Preview Mode)','2026-10-19 16:02:42'),(9,2,1,'images/uploads/tryon_user_2_1792426732531.jpg','images/gown.jpg','Simulation (Preview Mode)','2026-10-19 16:18:52'),(10,2,9,'images/uploads/tryon_user_2_1792426772090.jpg','images/coat.jpg','Simulation (Preview Mode)','2026-10-19 16:19:32'),(11,1,39,'images/uploads/tryon_user_1_1793017543482.jpg','images/similar2-01.jpg','Simulation (Preview Mode)','2026-10-26 12:25:43');
/*!40000 ALTER TABLE `virtual_try_on` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wishlist`
--

DROP TABLE IF EXISTS `wishlist`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `wishlist` (
  `wishlist_id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`wishlist_id`),
  UNIQUE KEY `user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wishlist`
--

LOCK TABLES `wishlist` WRITE;
/*!40000 ALTER TABLE `wishlist` DISABLE KEYS */;
INSERT INTO `wishlist` VALUES (1,1,'2026-10-18 14:43:30'),(2,2,'2026-10-18 14:43:30'),(3,3,'2026-10-18 14:43:30'),(4,4,'2026-10-18 14:43:30'),(5,5,'2026-10-18 14:43:30'),(8,6,'2026-10-18 16:03:21'),(9,7,'2026-10-18 16:03:21'),(10,8,'2026-10-18 16:06:57'),(11,13,'2026-10-19 16:04:14'),(12,14,'2026-10-26 12:20:57'),(13,15,'2026-10-26 12:22:04'),(14,16,'2026-11-01 15:00:47'),(15,17,'2026-11-18 12:26:26');
/*!40000 ALTER TABLE `wishlist` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wishlist_item`
--

DROP TABLE IF EXISTS `wishlist_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `wishlist_item` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL DEFAULT 1,
  `product_id` int(11) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `wishlist_item_id` int(11) DEFAULT NULL,
  `wishlist_id` int(11) DEFAULT NULL,
  `added_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_wishlist` (`user_id`,`product_id`),
  KEY `product_id` (`product_id`),
  CONSTRAINT `wishlist_item_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `wishlist_item_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wishlist_item`
--

LOCK TABLES `wishlist_item` WRITE;
/*!40000 ALTER TABLE `wishlist_item` DISABLE KEYS */;
INSERT INTO `wishlist_item` VALUES (1,1,1,'2026-10-02 12:25:45',1,1,'2026-10-18 14:43:30'),(2,1,3,'2026-10-02 12:25:45',2,1,'2026-10-18 14:43:30');
/*!40000 ALTER TABLE `wishlist_item` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-18 19:43:15
