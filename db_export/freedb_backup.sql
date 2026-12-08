-- SQL dump of database `freedb_hKjuubRt`
-- Server version: 8.0.46-0ubuntu0.22.04.5
-- Generated: Thu Dec 03 11:00:55 CET 2026

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS=0;
SET UNIQUE_CHECKS=0;
SET SQL_MODE='NO_AUTO_VALUE_ON_ZERO';
SET TIME_ZONE='+00:00';

--
-- Table structure for `app_users`
--

DROP TABLE IF EXISTS `app_users`;
CREATE TABLE `app_users` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(160) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password_hash` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `role` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`),
  UNIQUE KEY `UK4vj92ux8a2eehds1mdvmks473` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Data for `app_users` (14 rows)
--

INSERT INTO `app_users` (`id`, `name`, `email`, `password_hash`, `role`) VALUES
(1,'Kiss Péter','kiss.peter@email.hu','$2a$10$GnemHuZpJsr4Y9vwIXq0zOuotJ5gggdXhplHDkEanUtoODvthLgzu','USER'),
(2,'Nagy Anna','nagy.anna@email.hu','$2a$10$Rqhv.2t2.JZBuzgzFyrUXevI4EktICSTv1vtYBMYd2u/pHUy4Yclm','USER'),
(3,'Szabó Bence','szabo.bence@email.hu','$2a$10$tjlkewLvH1g1t6XDiCSAE.NMIf6M8dKtxMYy6MUEIPRCuu3wddAFS','USER'),
(4,'Tóth Eszter','toth.eszter@email.hu','$2a$10$YHnOUHADAEmZqAor2I0GOuver8o/4BY2GMq1OuPaqgCLy5j30lQCG','USER'),
(5,'Teszt','demo@kupon.hu','$2a$10$BCIeI/JrJ7p15tBrJg1W4.oifD9TQHpZ7Apjzj6emxlCs8E4jgEDy','USER'),
(6,'Adminisztrátor','admin@kupon.hu','$2a$10$8p0HNTqEZH5G9F4CUl.27.huh4YcFLGSiLDo5YlVgxkennscYMUPq','ADMIN'),
(7,'Uj','uj@email.hu','$2a$10$tV9jRAx4r1O9An0TzVzCduRvfGJQSKhAZz87VoZ2Zs/H/fBldtwv.','USER'),
(8,'Kiss péter2','kisspeter2@email.hu','$2a$10$8ln7mBEBlUtTuMNZu9JpZ.xWKJomvnjygaLIxDG8jeNclqSH8jiue','USER'),
(9,'asd','asd@asd','$2a$10$1K5xPzVv.5lMMaToYB.6Z.T0UPYTPvIwgp8nGxWmwIVqQXiRW/tom','USER'),
(10,'Teszt22','asd@asd.hu','$2a$10$mQnTIIXtkJ2zetdOfSdim.GlynPGKtcxrkaI.c9bsZ4R5aXEfb3KK','USER'),
(11,'Teszt22','teszt22@teszt22','$2a$10$K0.b4SoEenwDl70.W2uAvOjbgJbdHzjJy4WdgduMFSuffAfvK45Iq','USER'),
(12,'Teszt22','teszt22@teszt22.hu','$2a$10$g4geR1FpEk01SPPb5OXZku516JZKYpcyjH3ruN18hM3L3M.ttrFZm','USER'),
(13,'teszt','te@te','$2a$10$ZwfCjeuLwfFH5M832h6RSONBOKW6s0kdHpaER8jfAKd.31LCWRwrG','USER'),
(14,'teszt','teszt22@teszt222','$2a$10$WeBR0tC2c0YteEO.DT71V.G4hTB3hPsrBafy.VcWer50caEHLFioy','USER');

--
-- Table structure for `coupon_activations`
--

DROP TABLE IF EXISTS `coupon_activations`;
CREATE TABLE `coupon_activations` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `offer_id` int NOT NULL,
  `activated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_offer` (`user_id`,`offer_id`),
  UNIQUE KEY `UKqw3qtecof4ld4rx5mi2tx4nkg` (`user_id`,`offer_id`),
  KEY `fk_coupon_offer` (`offer_id`),
  CONSTRAINT `fk_coupon_offer` FOREIGN KEY (`offer_id`) REFERENCES `offers` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_coupon_user` FOREIGN KEY (`user_id`) REFERENCES `app_users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Data for `coupon_activations` (10 rows)
--

INSERT INTO `coupon_activations` (`id`, `user_id`, `offer_id`, `activated_at`) VALUES
(1,1,1,'2026-11-11 11:31:02'),
(2,1,2,'2026-11-11 11:31:02'),
(3,2,4,'2026-11-11 11:31:03'),
(5,3,7,'2026-11-11 11:31:05'),
(6,4,8,'2026-11-11 11:31:05'),
(7,1,3,'2026-11-11 17:01:03'),
(8,5,7,'2026-11-13 17:05:25'),
(9,5,5,'2026-11-13 19:01:25'),
(10,5,2,'2026-11-16 17:03:55'),
(12,11,9,'2026-11-16 17:19:40');

--
-- Table structure for `coupons`
--

DROP TABLE IF EXISTS `coupons`;
CREATE TABLE `coupons` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `category` varchar(40) NOT NULL,
  `code` varchar(50) NOT NULL,
  `description` varchar(160) NOT NULL,
  `expiry_date` date NOT NULL,
  `title` varchar(90) NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Table structure for `offers`
--

DROP TABLE IF EXISTS `offers`;
CREATE TABLE `offers` (
  `id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(90) COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` varchar(160) COLLATE utf8mb4_unicode_ci NOT NULL,
  `code` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `expiry_date` date NOT NULL,
  `category` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `brand` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `location` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ALL',
  PRIMARY KEY (`id`),
  UNIQUE KEY `code` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Data for `offers` (13 rows)
--

INSERT INTO `offers` (`id`, `title`, `description`, `code`, `expiry_date`, `category`, `brand`, `location`) VALUES
(1,'10% kedvezmény','Üdvözlő kupon új vásárlóknak','UDV10','2026-03-31','Szállítás','Műhely Bolt','BUDAPEST'),
(2,'25% kedvezmény','Karácsonyi vásár','KARACSONY25','2026-12-24','Vásárlás','Műhely Bolt','BUDAPEST'),
(3,'Ingyenes szállítás','Rendelés 5000 Ft felett','SZALL-INGYEN','2027-02-28','Szállítás','BookLab','BUDAPEST'),
(4,'30% kedvezmény','Téli kiárusítás','TELI30','2027-02-15','Ruházat','Urban Wear','DEBRECEN'),
(5,'15% kedvezmény','Születésnapi ajándék','SZULI15','2026-11-30','Vásárlás','Műhely Bolt','DEBRECEN'),
(7,'40% kedvezmény','Black Friday','BLACKFRI40','2026-11-27','Elektronika','TechZóna','NYIREGYHAZA'),
(8,'20% kedvezmény','Újévi köszöntő','UJEV20','2025-01-31','Sport','FitClub','NYIREGYHAZA'),
(9,'15% kedvezmény','Törzsvásárlói kupon','HUSEG15','2027-04-30','Vendéglátás','Campus Café','NYIREGYHAZA'),
(10,'15% kedvezmény','Nyári akció (lejárt)','NYAR15','2026-08-31','Ruházat','Urban Wear','ALL'),
(11,'10% kedvezmény','Tavaszi újdonságok (lejárt)','TAVASZ10','2026-05-31','Ruházat','Urban Wear','ALL'),
(12,'5% kedvezmény','Hétvégi akció (lejárt)','HETVEGE5','2026-09-15','Vendéglátás','Campus Café','ALL'),
(13,'20% gyorsabb teljesítmény','Neptun webes felület teljesítményének javítása','NEPTUN20','2029-12-01','Elektronika','Neptun PowerUP','ALL'),
(14,'25% kedvezmény','Minden ruhadarabra','Pull25','2052-12-07','Ruházat','Pull&Bear','ALL');

SET UNIQUE_CHECKS=1;
SET FOREIGN_KEY_CHECKS=1;
-- Dump completed
