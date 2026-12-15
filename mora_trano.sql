-- MySQL dump 10.13  Distrib 8.0.46, for Linux (x86_64)
--
-- Host: localhost    Database: trano_mora
-- ------------------------------------------------------
-- Server version	8.0.46-0ubuntu0.24.04.5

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
-- Table structure for table `avis`
--

DROP TABLE IF EXISTS `avis`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `avis` (
  `id_avis` int NOT NULL AUTO_INCREMENT,
  `id_maison` int DEFAULT NULL,
  `id_client` int DEFAULT NULL,
  `note` int DEFAULT NULL,
  `commentaire` text COLLATE utf8mb4_unicode_ci,
  `date_creation` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_avis`),
  KEY `id_maison` (`id_maison`),
  KEY `id_client` (`id_client`),
  CONSTRAINT `avis_ibfk_1` FOREIGN KEY (`id_maison`) REFERENCES `maison` (`id_maison`),
  CONSTRAINT `avis_ibfk_2` FOREIGN KEY (`id_client`) REFERENCES `client` (`id_client`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `avis`
--

LOCK TABLES `avis` WRITE;
/*!40000 ALTER TABLE `avis` DISABLE KEYS */;
/*!40000 ALTER TABLE `avis` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `client`
--

DROP TABLE IF EXISTS `client`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `client` (
  `id_client` int NOT NULL AUTO_INCREMENT,
  `id_utilisateur` int DEFAULT NULL,
  `nom` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `email` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `tel` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `date_de_creation` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_client`),
  UNIQUE KEY `uq_client_utilisateur` (`id_utilisateur`),
  CONSTRAINT `client_ibfk_1` FOREIGN KEY (`id_utilisateur`) REFERENCES `utilisateur` (`id_utilisateur`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `client`
--

LOCK TABLES `client` WRITE;
/*!40000 ALTER TABLE `client` DISABLE KEYS */;
/*!40000 ALTER TABLE `client` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `favori`
--

DROP TABLE IF EXISTS `favori`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `favori` (
  `id_favori` int NOT NULL AUTO_INCREMENT,
  `id_utilisateur` int DEFAULT NULL,
  `id_maison` int DEFAULT NULL,
  `date_creation` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_favori`),
  KEY `id_utilisateur` (`id_utilisateur`),
  KEY `id_maison` (`id_maison`),
  CONSTRAINT `favori_ibfk_1` FOREIGN KEY (`id_utilisateur`) REFERENCES `utilisateur` (`id_utilisateur`),
  CONSTRAINT `favori_ibfk_2` FOREIGN KEY (`id_maison`) REFERENCES `maison` (`id_maison`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `favori`
--

LOCK TABLES `favori` WRITE;
/*!40000 ALTER TABLE `favori` DISABLE KEYS */;
/*!40000 ALTER TABLE `favori` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `maison`
--

DROP TABLE IF EXISTS `maison`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `maison` (
  `id_maison` int NOT NULL AUTO_INCREMENT,
  `id_proprietaire` int DEFAULT NULL,
  `titre` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `adress` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ville` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `quartier` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `prix` decimal(12,2) DEFAULT NULL,
  `devise` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT 'MGA',
  `superficie` decimal(10,2) DEFAULT NULL,
  `nb_chambres` int DEFAULT NULL,
  `nb_pieces` int DEFAULT NULL,
  `nb_salles_bain` int DEFAULT NULL,
  `description` text COLLATE utf8mb4_unicode_ci,
  `latitude` decimal(10,7) DEFAULT NULL,
  `longitude` decimal(10,7) DEFAULT NULL,
  `status` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT 'DISPONIBLE',
  `date_creation` datetime DEFAULT CURRENT_TIMESTAMP,
  `date_modification` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `frais_reservation` decimal(12,2) NOT NULL DEFAULT '0.00',
  PRIMARY KEY (`id_maison`),
  KEY `id_proprietaire` (`id_proprietaire`),
  CONSTRAINT `maison_ibfk_1` FOREIGN KEY (`id_proprietaire`) REFERENCES `proprietaire` (`id_proprietaire`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `maison`
--

LOCK TABLES `maison` WRITE;
/*!40000 ALTER TABLE `maison` DISABLE KEYS */;
INSERT INTO `maison` VALUES (8,3,'Maison avec terrasse','Lot V 18','Antananarivo','Ambohibao',800000.00,'Ar',100.00,3,NULL,NULL,'Maison agréable avec terrasse et espaces bien aménagés.',-18.8560000,47.4800000,'DISPONIBLE','2026-12-02 23:33:32','2026-12-08 23:27:09',0.00),(10,3,'Maison de test','Lot II A 12','Antananarivo','Analamahitsy',800000.00,'Ar',120.00,3,NULL,NULL,'Maison de test pour vérifier le fonctionnement du site.',-18.8640000,47.5420000,'DISPONIBLE','2026-12-02 23:38:23','2026-12-08 23:27:27',0.00),(11,3,'Maison moderne avec jardin','Lot II A 12','Antananarivo','Ivandry',1200000.00,'Ar',150.00,4,NULL,NULL,'Maison moderne et lumineuse avec jardin, ideale pour une famille.',-18.8720000,47.5280000,'DISPONIBLE','2026-12-02 23:39:30','2026-12-08 23:27:32',0.00),(12,3,'Maison familiale a etage','Lot IV B 25','Antananarivo','Analamahitsy',950000.00,'Ar',120.00,3,NULL,NULL,'Maison familiale spacieuse avec plusieurs chambres et un sejour confortable.',-18.8655000,47.5435000,'DISPONIBLE','2026-12-02 23:39:30','2026-12-08 23:27:37',0.00),(13,3,'Maison avec terrasse','Lot V 18','Antananarivo','Ambohibao',800000.00,'Ar',100.00,3,NULL,NULL,'Maison agreable avec terrasse et espaces bien amenages.',-18.8560000,47.4800000,'DISPONIBLE','2026-12-02 23:39:30','2026-12-08 23:27:42',0.00),(14,3,'Maison confortable et lumineuse','Lot VI C 07','Antananarivo','Andoharanofotsy',700000.00,'Ar',90.00,2,NULL,NULL,'Maison confortable avec des pieces lumineuses, adaptee a un petit foyer.',-18.9850000,47.5350000,'DISPONIBLE','2026-12-02 23:39:30','2026-12-08 23:27:46',0.00),(15,3,'Maison avec terrasse','Lot V 18','Antananarivo','Ambohibao',100.00,'EUR',100.00,3,4,1,'Maison agréable avec terrasse et espaces bien aménagés.',-18.8560000,47.4800000,'RESERVEE','2026-12-03 10:35:14','2026-12-13 01:37:29',0.00),(16,3,'Maison de test','Lot II A 12','Antananarivo','Analamahitsy',800000.00,'Ar',120.00,3,4,1,'Maison de test pour vérifier le fonctionnement du site.',-18.8640000,47.5420000,'DISPONIBLE','2026-12-03 10:35:14','2026-12-08 23:27:57',0.00),(17,3,'Maison moderne avec jardin','Lot II A 12','Antananarivo','Ivandry',1200000.00,'Ar',150.00,4,5,1,'Maison moderne et lumineuse avec jardin, ideale pour une famille.',-18.8720000,47.5280000,'DISPONIBLE','2026-12-03 10:35:14','2026-12-08 23:28:03',0.00),(18,3,'Maison familiale a etage','Lot IV B 25','Antananarivo','Analamahitsy',950000.00,'Ar',120.00,3,4,1,'Maison familiale spacieuse avec plusieurs chambres et un sejour confortable.',-18.8655000,47.5435000,'DISPONIBLE','2026-12-03 10:35:14','2026-12-08 23:28:08',0.00),(19,3,'Maison avec terrasse','Lot V 18','Antananarivo','Ambohibao',800000.00,'Ar',100.00,3,4,1,'Maison agreable avec terrasse et espaces bien amenages.',-18.8560000,47.4800000,'DISPONIBLE','2026-12-03 10:35:14','2026-12-08 23:28:12',0.00),(20,3,'Maison confortable et lumineuse','Lot VI C 07','Antananarivo','Andoharanofotsy',700000.00,'Ar',90.00,2,3,1,'Maison confortable avec des pieces lumineuses, adaptee a un petit foyer.',-18.9850000,47.5350000,'DISPONIBLE','2026-12-03 10:35:14','2026-12-08 23:28:18',0.00);
/*!40000 ALTER TABLE `maison` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `message_contacte`
--

DROP TABLE IF EXISTS `message_contacte`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `message_contacte` (
  `id_message` int NOT NULL AUTO_INCREMENT,
  `id_maison` int DEFAULT NULL,
  `id_client` int DEFAULT NULL,
  `sujet` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `message` text COLLATE utf8mb4_unicode_ci,
  `date_creation` datetime DEFAULT CURRENT_TIMESTAMP,
  `statut` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT 'NON_LU',
  PRIMARY KEY (`id_message`),
  KEY `id_maison` (`id_maison`),
  KEY `id_client` (`id_client`),
  CONSTRAINT `message_contacte_ibfk_1` FOREIGN KEY (`id_maison`) REFERENCES `maison` (`id_maison`),
  CONSTRAINT `message_contacte_ibfk_2` FOREIGN KEY (`id_client`) REFERENCES `client` (`id_client`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `message_contacte`
--

LOCK TABLES `message_contacte` WRITE;
/*!40000 ALTER TABLE `message_contacte` DISABLE KEYS */;
/*!40000 ALTER TABLE `message_contacte` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `photo`
--

DROP TABLE IF EXISTS `photo`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `photo` (
  `id_photo` int NOT NULL AUTO_INCREMENT,
  `id_maison` int DEFAULT NULL,
  `public_id` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `url_photo` text COLLATE utf8mb4_unicode_ci,
  `ordre` int DEFAULT '1',
  `est_principale` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id_photo`),
  KEY `id_maison` (`id_maison`),
  CONSTRAINT `photo_ibfk_1` FOREIGN KEY (`id_maison`) REFERENCES `maison` (`id_maison`)
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `photo`
--

LOCK TABLES `photo` WRITE;
/*!40000 ALTER TABLE `photo` DISABLE KEYS */;
INSERT INTO `photo` VALUES (13,15,NULL,'https://res.cloudinary.com/henri3101/image/upload/v1796242269/image25.jpg',1,0),(14,15,NULL,'https://res.cloudinary.com/henri3101/image/upload/v1796242271/maison1.webp',2,0),(17,17,NULL,'https://res.cloudinary.com/henri3101/image/upload/v1796242267/maison24.webp',1,1),(18,17,NULL,'https://res.cloudinary.com/henri3101/image/upload/v1796242267/maison22.jpg',2,0),(19,18,NULL,'https://res.cloudinary.com/henri3101/image/upload/v1796242267/maison13.jpg',1,1),(20,18,NULL,'https://res.cloudinary.com/henri3101/image/upload/v1796242267/maison12.webp',2,0),(21,19,NULL,'https://res.cloudinary.com/henri3101/image/upload/v1796242267/maison23.jpg',1,1),(22,19,NULL,'https://res.cloudinary.com/qakaj4ef/image/upload/v1796242267/maison22.jpg',2,0),(23,20,NULL,'https://res.cloudinary.com/qakaj4ef/image/upload/v1796242267/maison12.webp',1,1),(24,20,NULL,'https://res.cloudinary.com/qakaj4ef/image/upload/v1796242267/maison23.jpg',2,0);
/*!40000 ALTER TABLE `photo` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `proprietaire`
--

DROP TABLE IF EXISTS `proprietaire`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `proprietaire` (
  `id_proprietaire` int NOT NULL AUTO_INCREMENT,
  `id_utilisateur` int DEFAULT NULL,
  `nom` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `email` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `tel` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `adresse` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id_proprietaire`),
  UNIQUE KEY `uq_proprietaire_utilisateur` (`id_utilisateur`),
  CONSTRAINT `proprietaire_ibfk_1` FOREIGN KEY (`id_utilisateur`) REFERENCES `utilisateur` (`id_utilisateur`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `proprietaire`
--

LOCK TABLES `proprietaire` WRITE;
/*!40000 ALTER TABLE `proprietaire` DISABLE KEYS */;
INSERT INTO `proprietaire` VALUES (3,1,'Jean Rakoto','jean@gmail.com','0341234567','Analamahitsy, Antananarivo'),(4,2,'Marie Rasoanaivo','marie@gmail.com','0321234567','Ankadifotsy, Antananarivo');
/*!40000 ALTER TABLE `proprietaire` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `reservation`
--

DROP TABLE IF EXISTS `reservation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `reservation` (
  `id_reservation` int NOT NULL AUTO_INCREMENT,
  `id_maison` int DEFAULT NULL,
  `id_client` int DEFAULT NULL,
  `date_debut` date DEFAULT NULL,
  `date_fin` date DEFAULT NULL,
  `statut` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT 'EN_ATTENTE',
  `date_creation` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_reservation`),
  KEY `id_maison` (`id_maison`),
  KEY `id_client` (`id_client`),
  CONSTRAINT `reservation_ibfk_1` FOREIGN KEY (`id_maison`) REFERENCES `maison` (`id_maison`),
  CONSTRAINT `reservation_ibfk_2` FOREIGN KEY (`id_client`) REFERENCES `client` (`id_client`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `reservation`
--

LOCK TABLES `reservation` WRITE;
/*!40000 ALTER TABLE `reservation` DISABLE KEYS */;
/*!40000 ALTER TABLE `reservation` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `utilisateur`
--

DROP TABLE IF EXISTS `utilisateur`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `utilisateur` (
  `id_utilisateur` int NOT NULL AUTO_INCREMENT,
  `nom` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `email` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `mot_de_passe_hash` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `role` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `statut` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `date_creation` datetime DEFAULT CURRENT_TIMESTAMP,
  `tel` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id_utilisateur`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `utilisateur`
--

LOCK TABLES `utilisateur` WRITE;
/*!40000 ALTER TABLE `utilisateur` DISABLE KEYS */;
INSERT INTO `utilisateur` VALUES (1,'Jean Rakoto','jean@gmail.com','updatehash-1234','UTILISATEUR','NONACTIVE','2026-12-02 22:28:32',NULL),(2,'Marie Rasoanaivo','marie@gmail.com','hash_test_456','UTILISATEUR','ACTIF','2026-12-02 22:28:32',NULL),(5,NULL,'teste@gmail.com','$2a$12$nje3XmwEde2Rgupx92ivI.ual1OaKVa24Q3eN7KDSBtFYQvLAZZqK','UTILISATEUR','ACTIF','2026-12-05 14:24:16',NULL);
/*!40000 ALTER TABLE `utilisateur` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-15 22:22:59
