-- MySQL dump 10.13  Distrib 8.0.42, for Win64 (x86_64)
--
-- Host: localhost    Database: my_backend_db_1
-- ------------------------------------------------------
-- Server version	9.3.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `book_info`
--

DROP TABLE IF EXISTS `book_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `book_info` (
  `id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `author` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `price` decimal(10,2) NOT NULL,
  `cover_url` varchar(512) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `description` text COLLATE utf8mb4_unicode_ci,
  `rating` decimal(3,1) DEFAULT '0.0',
  `category_id` int NOT NULL,
  `isbn` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ACTIVE',
  PRIMARY KEY (`id`),
  UNIQUE KEY `isbn` (`isbn`),
  KEY `category_id` (`category_id`),
  CONSTRAINT `book_info_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `book_info`
--

LOCK TABLES `book_info` WRITE;
/*!40000 ALTER TABLE `book_info` DISABLE KEYS */;
INSERT INTO `book_info` VALUES (1,'三体','刘慈欣',58.00,'https://i.postimg.cc/2Sr49FnY/R.jpg','这是一部宏大的中国科幻史诗，讲述了人类文明在宇宙中的艰难求存。',5.0,3,'999','ACTIVE'),(2,'原则','瑞·达利欧',88.00,'https://pic1.zhimg.com/v2-a297244a644c891bdc59e71d0cc9ca04_r.jpg','本书分享了作者在投资和生活中总结的原则，帮助读者做出更好的决策。',4.7,4,'2','DISABLED'),(3,'人类简史','尤瓦尔·赫拉利',65.00,'https://img.alicdn.com/bao/uploaded/i1/2455255647/O1CN011cCVwk1raNLFLKYYt_!!0-item_pic.jpg','从石器时代到人工智能，本书概述了人类的演化、历史和未来命运。',4.8,2,'3','ACTIVE'),(4,'未来简史','尤瓦尔·赫拉利',68.00,'https://img.alicdn.com/bao/uploaded/i2/2369322973/O1CN01InhbLJ1XpgErqlghb_!!0-item_pic.jpg','探讨了随着科技发展，人类可能面临的挑战和机遇，以及智人的未来。',4.6,2,'4','ACTIVE'),(5,'算法导论','托马斯·H·科尔曼',120.00,'https://th.bing.com/th/id/OIP.aeCjHS0aZI_WJKeOcYTx3wHaKe?rs=1&pid=ImgDetMain&cb=idpwebp2&o=7&rm=3','计算机科学领域的经典教材，深入讲解了各种基本算法和数据结构。',5.0,4,'5','ACTIVE'),(6,'百年孤独','加西亚·马尔克斯',45.00,'https://img.alicdn.com/i3/101450072/O1CN01JXSrRS1CP1HcgQpqL-101450072.jpg','魔幻现实主义的代表作，描绘了布恩迪亚家族七代人的兴衰和孤独。',4.9,1,'6','ACTIVE'),(7,'活着','余华',30.00,'https://img1.doubanio.com/lpic/s29652928.jpg','讲述了主人公福贵在中国近现代历史洪流中的坎坷命运和顽强生存。',4.7,1,'7','ACTIVE'),(8,'1984','乔治·奥威尔',35.00,'https://i.postimg.cc/sxJ2MSxP/1984.jpg','一部杰出的反乌托邦小说，深刻揭示了极权主义对人性和思想的压迫。',4.8,1,'8','ACTIVE'),(11,'科幻世界','科幻世界杂志社',25.00,'https://www.cdstm.cn/theme/khsj/khzx/khcb/202204/W020220421544278694890.jpg','鄢红：我们看不到的风景',4.6,1,'11','DISABLED');
/*!40000 ALTER TABLE `book_info` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `book_inventory`
--

DROP TABLE IF EXISTS `book_inventory`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `book_inventory` (
  `id` int NOT NULL AUTO_INCREMENT,
  `book_info_id` int NOT NULL,
  `stock` int NOT NULL DEFAULT '100',
  `version` bigint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `book_info_id` (`book_info_id`),
  CONSTRAINT `book_inventory_ibfk_1` FOREIGN KEY (`book_info_id`) REFERENCES `book_info` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `book_inventory`
--

LOCK TABLES `book_inventory` WRITE;
/*!40000 ALTER TABLE `book_inventory` DISABLE KEYS */;
INSERT INTO `book_inventory` VALUES (1,1,450,0),(2,2,495,0),(3,3,100,0),(4,4,19,0),(5,5,55,0),(6,6,10,0),(7,7,1905,0),(8,8,99,0),(9,11,995,0);
/*!40000 ALTER TABLE `book_inventory` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `books`
--

DROP TABLE IF EXISTS `books`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `books` (
  `id` int NOT NULL AUTO_INCREMENT,
  `author` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `cover_url` varchar(512) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `description` text COLLATE utf8mb4_unicode_ci,
  `price` decimal(10,2) NOT NULL,
  `rating` decimal(3,1) DEFAULT '0.0',
  `title` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `category_id` int NOT NULL,
  `isbn` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `stock` int NOT NULL,
  `status` enum('ACTIVE','DISABLED') COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKkibbepcitr0a3cpk3rfr7nihn` (`isbn`),
  KEY `FKleqa3hhc0uhfvurq6mil47xk0` (`category_id`),
  CONSTRAINT `FKleqa3hhc0uhfvurq6mil47xk0` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `books`
--

LOCK TABLES `books` WRITE;
/*!40000 ALTER TABLE `books` DISABLE KEYS */;
INSERT INTO `books` VALUES (1,'刘慈欣','https://i.postimg.cc/2Sr49FnY/R.jpg','这是一部宏大的中国科幻史诗，讲述了人类文明在宇宙中的艰难求存。',58.00,5.0,'三体',3,'999',450,'ACTIVE'),(2,'瑞·达利欧','https://pic1.zhimg.com/v2-a297244a644c891bdc59e71d0cc9ca04_r.jpg','本书分享了作者在投资和生活中总结的原则，帮助读者做出更好的决策。',88.00,4.7,'原则',4,'2',495,'DISABLED'),(3,'尤瓦尔·赫拉利','https://img.alicdn.com/bao/uploaded/i1/2455255647/O1CN011cCVwk1raNLFLKYYt_!!0-item_pic.jpg','从石器时代到人工智能，本书概述了人类的演化、历史和未来命运。',65.00,4.8,'人类简史',2,'3',100,'ACTIVE'),(4,'尤瓦尔·赫拉利','https://img.alicdn.com/bao/uploaded/i2/2369322973/O1CN01InhbLJ1XpgErqlghb_!!0-item_pic.jpg','探讨了随着科技发展，人类可能面临的挑战和机遇，以及智人的未来。',68.00,4.6,'未来简史',2,'4',19,'ACTIVE'),(5,'托马斯·H·科尔曼','https://th.bing.com/th/id/OIP.aeCjHS0aZI_WJKeOcYTx3wHaKe?rs=1&pid=ImgDetMain&cb=idpwebp2&o=7&rm=3','计算机科学领域的经典教材，深入讲解了各种基本算法和数据结构。',120.00,5.0,'算法导论',4,'5',55,'ACTIVE'),(6,'加西亚·马尔克斯','https://img.alicdn.com/i3/101450072/O1CN01JXSrRS1CP1HcgQpqL-101450072.jpg','魔幻现实主义的代表作，描绘了布恩迪亚家族七代人的兴衰和孤独。',45.00,4.9,'百年孤独',1,'6',10,'ACTIVE'),(7,'余华','https://img1.doubanio.com/lpic/s29652928.jpg','讲述了主人公福贵在中国近现代历史洪流中的坎坷命运和顽强生存。',30.00,4.7,'活着',1,'7',1905,'ACTIVE'),(8,'乔治·奥威尔','https://i.postimg.cc/sxJ2MSxP/1984.jpg','一部杰出的反乌托邦小说，深刻揭示了极权主义对人性和思想的压迫。',35.00,4.8,'1984',1,'8',99,'ACTIVE'),(11,'科幻世界杂志社','https://www.cdstm.cn/theme/khsj/khzx/khcb/202204/W020220421544278694890.jpg','鄢红：我们看不到的风景',25.00,4.6,'科幻世界',1,'11',995,'DISABLED');
/*!40000 ALTER TABLE `books` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `books_backup`
--

DROP TABLE IF EXISTS `books_backup`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `books_backup` (
  `id` int NOT NULL DEFAULT '0',
  `author` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `cover_url` varchar(512) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `description` text COLLATE utf8mb4_unicode_ci,
  `price` decimal(10,2) NOT NULL,
  `rating` decimal(3,1) DEFAULT '0.0',
  `title` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `category_id` int NOT NULL,
  `isbn` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `stock` int NOT NULL,
  `status` enum('ACTIVE','DISABLED') COLLATE utf8mb4_unicode_ci NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `books_backup`
--

LOCK TABLES `books_backup` WRITE;
/*!40000 ALTER TABLE `books_backup` DISABLE KEYS */;
INSERT INTO `books_backup` VALUES (1,'刘慈欣','https://i.postimg.cc/2Sr49FnY/R.jpg','这是一部宏大的中国科幻史诗，讲述了人类文明在宇宙中的艰难求存。',58.00,5.0,'三体',3,'999',450,'ACTIVE'),(2,'瑞·达利欧','https://pic1.zhimg.com/v2-a297244a644c891bdc59e71d0cc9ca04_r.jpg','本书分享了作者在投资和生活中总结的原则，帮助读者做出更好的决策。',88.00,4.7,'原则',4,'2',495,'DISABLED'),(3,'尤瓦尔·赫拉利','https://img.alicdn.com/bao/uploaded/i1/2455255647/O1CN011cCVwk1raNLFLKYYt_!!0-item_pic.jpg','从石器时代到人工智能，本书概述了人类的演化、历史和未来命运。',65.00,4.8,'人类简史',2,'3',100,'ACTIVE'),(4,'尤瓦尔·赫拉利','https://img.alicdn.com/bao/uploaded/i2/2369322973/O1CN01InhbLJ1XpgErqlghb_!!0-item_pic.jpg','探讨了随着科技发展，人类可能面临的挑战和机遇，以及智人的未来。',68.00,4.6,'未来简史',2,'4',19,'ACTIVE'),(5,'托马斯·H·科尔曼','https://th.bing.com/th/id/OIP.aeCjHS0aZI_WJKeOcYTx3wHaKe?rs=1&pid=ImgDetMain&cb=idpwebp2&o=7&rm=3','计算机科学领域的经典教材，深入讲解了各种基本算法和数据结构。',120.00,5.0,'算法导论',4,'5',55,'ACTIVE'),(6,'加西亚·马尔克斯','https://img.alicdn.com/i3/101450072/O1CN01JXSrRS1CP1HcgQpqL-101450072.jpg','魔幻现实主义的代表作，描绘了布恩迪亚家族七代人的兴衰和孤独。',45.00,4.9,'百年孤独',1,'6',10,'ACTIVE'),(7,'余华','https://img1.doubanio.com/lpic/s29652928.jpg','讲述了主人公福贵在中国近现代历史洪流中的坎坷命运和顽强生存。',30.00,4.7,'活着',1,'7',1905,'ACTIVE'),(8,'乔治·奥威尔','https://i.postimg.cc/sxJ2MSxP/1984.jpg','一部杰出的反乌托邦小说，深刻揭示了极权主义对人性和思想的压迫。',35.00,4.8,'1984',1,'8',99,'ACTIVE'),(11,'科幻世界杂志社','https://www.cdstm.cn/theme/khsj/khzx/khcb/202204/W020220421544278694890.jpg','鄢红：我们看不到的风景',25.00,4.6,'科幻世界',1,'11',995,'DISABLED');
/*!40000 ALTER TABLE `books_backup` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cart_items`
--

DROP TABLE IF EXISTS `cart_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cart_items` (
  `id` int NOT NULL AUTO_INCREMENT,
  `quantity` int NOT NULL,
  `book_id` int NOT NULL,
  `user_id` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKcovk1cewdgkuu0qrwx6ew1oau` (`user_id`,`book_id`),
  KEY `FKhiu1jw80o45wfiw5tgok1xpkl` (`book_id`),
  CONSTRAINT `FK709eickf3kc0dujx3ub9i7btf` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  CONSTRAINT `FKhiu1jw80o45wfiw5tgok1xpkl` FOREIGN KEY (`book_id`) REFERENCES `books` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=43 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cart_items`
--

LOCK TABLES `cart_items` WRITE;
/*!40000 ALTER TABLE `cart_items` DISABLE KEYS */;
INSERT INTO `cart_items` VALUES (42,1,1,6);
/*!40000 ALTER TABLE `cart_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cart_items_backup`
--

DROP TABLE IF EXISTS `cart_items_backup`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cart_items_backup` (
  `id` int NOT NULL DEFAULT '0',
  `quantity` int NOT NULL,
  `book_id` int NOT NULL,
  `user_id` int NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cart_items_backup`
--

LOCK TABLES `cart_items_backup` WRITE;
/*!40000 ALTER TABLE `cart_items_backup` DISABLE KEYS */;
/*!40000 ALTER TABLE `cart_items_backup` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `categories`
--

DROP TABLE IF EXISTS `categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categories` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKt8o6pivur7nn124jehx7cygw5` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categories`
--

LOCK TABLES `categories` WRITE;
/*!40000 ALTER TABLE `categories` DISABLE KEYS */;
INSERT INTO `categories` VALUES (2,'历史'),(1,'小说'),(4,'技术'),(3,'科学'),(5,'艺术');
/*!40000 ALTER TABLE `categories` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `favorites`
--

DROP TABLE IF EXISTS `favorites`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `favorites` (
  `id` int NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `book_id` int NOT NULL,
  `user_id` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKdj8u2xu5w2v2bp269hq2hl6et` (`user_id`,`book_id`),
  KEY `FKa6cfgr81tbdyhq61i1owech90` (`book_id`),
  CONSTRAINT `FKa6cfgr81tbdyhq61i1owech90` FOREIGN KEY (`book_id`) REFERENCES `books` (`id`),
  CONSTRAINT `FKk7du8b8ewipawnnpg76d55fus` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `favorites`
--

LOCK TABLES `favorites` WRITE;
/*!40000 ALTER TABLE `favorites` DISABLE KEYS */;
/*!40000 ALTER TABLE `favorites` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `favorites_backup`
--

DROP TABLE IF EXISTS `favorites_backup`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `favorites_backup` (
  `id` int NOT NULL DEFAULT '0',
  `created_at` datetime(6) DEFAULT NULL,
  `book_id` int NOT NULL,
  `user_id` int NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `favorites_backup`
--

LOCK TABLES `favorites_backup` WRITE;
/*!40000 ALTER TABLE `favorites_backup` DISABLE KEYS */;
/*!40000 ALTER TABLE `favorites_backup` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_items`
--

DROP TABLE IF EXISTS `order_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_items` (
  `id` int NOT NULL AUTO_INCREMENT,
  `price` decimal(10,2) NOT NULL,
  `quantity` int NOT NULL,
  `book_id` int NOT NULL,
  `order_id` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKi4ptndslo2pyfp9r1x0eulh9g` (`book_id`),
  KEY `FKbioxgbv59vetrxe0ejfubep1w` (`order_id`),
  CONSTRAINT `FKbioxgbv59vetrxe0ejfubep1w` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
  CONSTRAINT `FKi4ptndslo2pyfp9r1x0eulh9g` FOREIGN KEY (`book_id`) REFERENCES `books` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=63 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_items`
--

LOCK TABLES `order_items` WRITE;
/*!40000 ALTER TABLE `order_items` DISABLE KEYS */;
INSERT INTO `order_items` VALUES (1,58.00,3,1,1),(2,25.00,2,11,1),(3,58.00,3,1,2),(4,45.00,3,6,2),(5,25.00,2,11,2),(6,58.00,4,1,3),(7,45.00,3,6,3),(8,25.00,2,11,3),(9,68.00,20,4,4),(10,45.00,50,6,4),(11,30.00,5,7,4),(12,35.00,1,8,5),(13,58.00,1,1,6),(14,58.00,30,1,7),(15,45.00,5,6,8),(16,45.00,5,6,9),(17,58.00,1,1,10),(18,58.00,1,1,11),(19,120.00,4,5,12),(20,65.00,2,3,13),(21,88.00,1,2,14),(22,58.00,50,1,15),(23,45.00,30,6,15),(24,30.00,95,7,15),(25,25.00,5,11,15),(26,45.00,20,6,16),(27,45.00,10,6,17),(28,58.00,2,1,18),(29,88.00,5,2,18),(30,58.00,1,1,19),(31,58.00,1,1,20),(32,58.00,1,1,21),(33,58.00,1,1,22),(34,58.00,1,1,23),(35,58.00,1,1,24),(38,58.00,1,1,28),(41,58.00,1,1,33),(42,58.00,1,1,34),(43,58.00,1,1,35),(44,58.00,1,1,36),(45,58.00,1,1,37),(46,58.00,1,1,38),(47,58.00,1,1,39),(48,58.00,1,1,40),(49,58.00,1,1,41),(50,58.00,1,1,42),(51,35.00,1,8,43),(52,58.00,2,1,44),(53,58.00,1,1,45),(54,58.00,1,1,46),(55,58.00,1,1,47),(56,58.00,1,1,48),(57,58.00,1,1,49),(58,58.00,1,1,50),(59,58.00,1,1,51),(60,68.00,1,4,52),(61,58.00,1,1,53),(62,58.00,1,1,54);
/*!40000 ALTER TABLE `order_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_items_backup`
--

DROP TABLE IF EXISTS `order_items_backup`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_items_backup` (
  `id` int NOT NULL DEFAULT '0',
  `price` decimal(10,2) NOT NULL,
  `quantity` int NOT NULL,
  `book_id` int NOT NULL,
  `order_id` int NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_items_backup`
--

LOCK TABLES `order_items_backup` WRITE;
/*!40000 ALTER TABLE `order_items_backup` DISABLE KEYS */;
INSERT INTO `order_items_backup` VALUES (1,58.00,3,1,1),(2,25.00,2,11,1),(3,58.00,3,1,2),(4,45.00,3,6,2),(5,25.00,2,11,2),(6,58.00,4,1,3),(7,45.00,3,6,3),(8,25.00,2,11,3),(9,68.00,20,4,4),(10,45.00,50,6,4),(11,30.00,5,7,4),(12,35.00,1,8,5),(13,58.00,1,1,6),(14,58.00,30,1,7),(15,45.00,5,6,8),(16,45.00,5,6,9),(17,58.00,1,1,10),(18,58.00,1,1,11),(19,120.00,4,5,12),(20,65.00,2,3,13),(21,88.00,1,2,14),(22,58.00,50,1,15),(23,45.00,30,6,15),(24,30.00,95,7,15),(25,25.00,5,11,15),(26,45.00,20,6,16),(27,45.00,10,6,17),(28,58.00,2,1,18),(29,88.00,5,2,18),(30,58.00,1,1,19),(31,58.00,1,1,20),(32,58.00,1,1,21),(33,58.00,1,1,22),(34,58.00,1,1,23),(35,58.00,1,1,24),(38,58.00,1,1,28),(41,58.00,1,1,33),(42,58.00,1,1,34),(43,58.00,1,1,35),(44,58.00,1,1,36),(45,58.00,1,1,37),(46,58.00,1,1,38),(47,58.00,1,1,39),(48,58.00,1,1,40),(49,58.00,1,1,41),(50,58.00,1,1,42),(51,35.00,1,8,43),(52,58.00,2,1,44),(53,58.00,1,1,45),(54,58.00,1,1,46),(55,58.00,1,1,47),(56,58.00,1,1,48),(57,58.00,1,1,49),(58,58.00,1,1,50),(59,58.00,1,1,51),(60,68.00,1,4,52),(61,58.00,1,1,53),(62,58.00,1,1,54);
/*!40000 ALTER TABLE `order_items_backup` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `id` int NOT NULL AUTO_INCREMENT,
  `contact_name` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `contact_phone` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `shipping_address` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `user_id` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK32ql8ubntj5uh44ph9659tiih` (`user_id`),
  CONSTRAINT `FK32ql8ubntj5uh44ph9659tiih` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=55 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (1,'admin','123','2025-06-06 05:35:55.773737','dongchuanlu 800','待支付',6),(2,'admin','123','2025-06-07 04:56:50.851979','4656646','待支付',6),(3,'admin','123','2025-06-07 05:40:05.421935','rfeww\n','待支付',6),(4,'admin','test','2025-06-20 11:51:18.458847','test','待支付',6),(5,'admin','53453','2025-06-21 03:38:17.425432','36565','待支付',6),(6,'admin','53453','2025-06-21 08:54:21.703432','36565','待支付',6),(7,'Squidward Tentacles','111','2025-06-21 08:59:42.142767','222','已取消',8),(8,'Squidward Tentacles','111','2025-06-21 09:00:36.489343','222','已取消',8),(9,'Squidward Tentacles','111','2025-06-21 09:49:36.054342','111','已取消',8),(10,'Squidward Tentacles','111','2025-06-21 09:51:18.771224','111','已取消',8),(11,'Squidward Tentacles','111','2025-06-21 09:52:43.525845','111','已取消',8),(12,'Squidward Tentacles','53453','2025-06-21 10:58:27.570052','36565','已取消',8),(13,'Squidward Tentacles','53453','2025-06-21 11:00:17.223664','36565','已取消',8),(14,'Squidward Tentacles','111','2025-06-21 11:05:38.381088','111','已取消',8),(15,'Squidward Tentacles','800','2025-06-21 11:12:44.514696','上海交通大学','待支付',8),(16,'admin','53453','2025-06-22 01:28:26.561593','36565','已取消',6),(17,'Squidward Tentacles','111','2025-06-22 01:29:36.646275','111','待支付',8),(18,'admin','53453','2025-06-22 05:37:21.907195','36565','待支付',6),(19,'admin','53453','2025-09-24 07:57:05.411906','36565','待支付',6),(20,'admin','53453','2025-09-24 07:57:15.742765','36565','待支付',6),(21,'admin','53453','2025-09-24 07:57:48.447125','36565','待支付',6),(22,'admin','53453','2025-09-24 07:58:55.729346','36565','待支付',6),(23,'admin','53453','2025-10-07 09:40:01.678031','36565','待支付',6),(24,'admin','53453','2025-10-07 11:55:48.912588','36565','待支付',6),(28,'admin','53453','2025-10-07 12:08:52.900700','36565','待支付',6),(33,'admin','53453','2025-10-08 05:58:27.198957','36565','待支付',6),(34,'admin','53453','2025-10-08 05:58:42.408440','36565','待支付',6),(35,'admin','53453','2025-10-08 12:18:10.196226','36565','待支付',6),(36,'admin','53453','2025-10-08 12:19:13.655231','36565','待支付',6),(37,'admin','53453','2025-10-08 12:19:17.441833','36565','待支付',6),(38,'admin','53453','2025-10-08 12:21:02.139812','36565','待支付',6),(39,'admin','53453','2025-10-08 12:21:32.237240','36565','待支付',6),(40,'admin','53453','2025-10-14 02:58:24.152860','36565','待支付',6),(41,'admin','53453','2025-10-14 03:01:00.435855','36565','待支付',6),(42,'admin','53453','2025-10-14 03:11:36.521104','36565','待支付',6),(43,'Squidward Tentacles','111','2025-10-14 03:20:14.506925','111','待支付',6),(44,'admin','53453','2025-10-16 03:39:10.074041','36565','待支付',6),(45,'admin','53453','2025-10-16 03:40:12.610086','36565','待支付',6),(46,'admin','53453','2025-10-16 03:44:21.340001','36565','待支付',6),(47,'admin','53453','2025-10-16 03:49:47.665700','36565','待支付',6),(48,'admin','53453','2025-10-16 04:21:44.874842','36565','待支付',6),(49,'admin','53453','2025-10-18 09:37:22.658169','36565','待支付',6),(50,'Squidward Tentacles','111','2025-10-18 09:37:53.796761','333','待支付',6),(51,'Squidward Tentacles','111','2025-10-18 09:42:26.383398','000','待支付',8),(52,'Squidward Tentacles','800','2025-10-18 09:42:53.116096','000\n','待支付',8),(53,'admin','53453','2025-10-18 15:27:57.538129','36565','待支付',6),(54,'Squidward Tentacles','800','2025-10-18 15:28:23.395677','111','待支付',8);
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_auth`
--

DROP TABLE IF EXISTS `user_auth`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_auth` (
  `username` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `user_id` int DEFAULT NULL,
  PRIMARY KEY (`username`),
  UNIQUE KEY `UKnd1cbjapgbp1cohkrlhq2jky4` (`user_id`),
  CONSTRAINT `FK9hog4tmdalcddidanohglx6gl` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_auth`
--

LOCK TABLES `user_auth` WRITE;
/*!40000 ALTER TABLE `user_auth` DISABLE KEYS */;
INSERT INTO `user_auth` VALUES ('123','$2a$10$bWcUdd7cZewwAPnHx52dT.zHSHMuiy0hi0rvXkFUv34FnvhX9Z86.',9),('444','$2a$10$R92DT/eKjSpOuPaIjyZxaOwtTETkvKohXDI361EarSI6kl3JsiSbe',10),('admin','$2a$10$rDXTv0AqjNFyOi7mQG52CeZOATt6uBS73EUnUm2wGG9d/O5NDd2O6',6),('newuser','$2a$10$CA.qhfaOyJ5m3NjwAKDp4eC4p9ELtOWwFjsgcfod9xCSyHH.EAKte',7),('user','$2a$10$qNIxuTrByblpzOsratfxluqj8ujihALS3AITwjPPbUVTynE1rYcHO',8);
/*!40000 ALTER TABLE `user_auth` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` int NOT NULL AUTO_INCREMENT,
  `avatar` varchar(512) COLLATE utf8mb4_unicode_ci DEFAULT 'https://i.postimg.cc/859hN3XF/default-user.jpg',
  `bio` text COLLATE utf8mb4_unicode_ci,
  `email` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `role` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT 'user',
  `username` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT 'active',
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`),
  UNIQUE KEY `UKr43af9ap4edm43mmtq01oddj6` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (6,'https://i.postimg.cc/FRH8b8zG/default-admin.jpg','你好！我是管理员spongebob','admin@example.com','admin','admin','admin','active'),(7,'https://i.postimg.cc/859hN3XF/default-user.jpg','这是更新后的个人简介\n这是admin更改后的简介','updated@example.com','更新的名字','user','newuser','active'),(8,'https://i.postimg.cc/859hN3XF/default-user.jpg','我是章鱼哥\n我可以修改吗？','123456@sjtu.edu.cn','Squidward Tentacles','user','user','active'),(9,'https://i.postimg.cc/859hN3XF/default-user.jpg',NULL,'123@qq.com','123','user','123','active'),(10,'https://i.postimg.cc/859hN3XF/default-user.jpg',NULL,'444@qq.com','444','user','444','active');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-12-23 12:39:19
