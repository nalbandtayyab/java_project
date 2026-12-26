-- CampusSMS full database backup (generated with mysqldump)
CREATE DATABASE IF NOT EXISTS `student_management` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `student_management`;

-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: student_management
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
-- Table structure for table `admins`
--

DROP TABLE IF EXISTS `admins`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `admins` (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password_hash` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_admins_username` (`username`),
  CONSTRAINT `chk_admins_username` CHECK (regexp_like(`username`,_cp850'^[A-Za-z0-9]{4,20}$'))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `admins`
--

LOCK TABLES `admins` WRITE;
/*!40000 ALTER TABLE `admins` DISABLE KEYS */;
INSERT INTO `admins` VALUES (1,'admin','$2a$10$k.XT0979gVHa04sUYqRXLuwIuToLN1PCH/EZRYNlWDk7EUhLklJMa');
/*!40000 ALTER TABLE `admins` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `attendance`
--

DROP TABLE IF EXISTS `attendance`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `attendance` (
  `attendance_id` int NOT NULL AUTO_INCREMENT,
  `student_id` int NOT NULL,
  `subject` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `attendance_date` date NOT NULL,
  `status` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `remarks` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`attendance_id`),
  UNIQUE KEY `uq_attendance_student_subject_date` (`student_id`,`subject`,`attendance_date`),
  KEY `idx_attendance_date_subject` (`attendance_date`,`subject`),
  KEY `idx_attendance_student_date` (`student_id`,`attendance_date`),
  CONSTRAINT `fk_attendance_student` FOREIGN KEY (`student_id`) REFERENCES `students` (`student_id`) ON DELETE CASCADE,
  CONSTRAINT `chk_attendance_status` CHECK ((`status` in (_utf8mb4'Present',_utf8mb4'Absent',_utf8mb4'Late')))
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `attendance`
--

LOCK TABLES `attendance` WRITE;
/*!40000 ALTER TABLE `attendance` DISABLE KEYS */;
INSERT INTO `attendance` VALUES (1,1,'Data Structures','2026-12-18','Present',NULL,'2026-12-22 17:34:10','2026-12-22 17:34:10'),(2,1,'Data Structures','2026-12-20','Present',NULL,'2026-12-22 17:34:10','2026-12-22 17:34:10'),(3,1,'Database Systems','2026-12-19','Late','Arrived 10 min late','2026-12-22 17:34:10','2026-12-22 17:34:10'),(4,1,'Database Systems','2026-12-21','Present',NULL,'2026-12-22 17:34:10','2026-12-22 17:34:10'),(5,2,'Data Structures','2026-12-18','Present',NULL,'2026-12-22 17:34:10','2026-12-22 17:34:10'),(6,2,'Data Structures','2026-12-20','Absent','Medical leave','2026-12-22 17:34:10','2026-12-22 17:34:10'),(7,2,'Database Systems','2026-12-19','Present',NULL,'2026-12-22 17:34:10','2026-12-22 17:34:10'),(8,3,'Data Structures','2026-12-18','Late',NULL,'2026-12-22 17:34:10','2026-12-22 17:34:10'),(9,3,'Database Systems','2026-12-19','Absent',NULL,'2026-12-22 17:34:10','2026-12-22 17:34:10'),(10,4,'Data Structures','2026-12-20','Present',NULL,'2026-12-22 17:34:10','2026-12-22 17:34:10'),(11,4,'Database Systems','2026-12-21','Present',NULL,'2026-12-22 17:34:10','2026-12-22 17:34:10'),(12,5,'Data Structures','2026-12-20','Present',NULL,'2026-12-22 17:34:10','2026-12-22 17:34:10'),(13,5,'Database Systems','2026-12-21','Absent',NULL,'2026-12-22 17:34:10','2026-12-22 17:34:10'),(18,1,'Database Systems','2026-12-22','Absent',NULL,'2026-12-22 18:00:29','2026-12-22 18:00:29');
/*!40000 ALTER TABLE `attendance` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `students`
--

DROP TABLE IF EXISTS `students`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `students` (
  `student_id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `age` int NOT NULL,
  `gender` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `mobile` char(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `course` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `address` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `username` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password_hash` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`student_id`),
  UNIQUE KEY `uq_students_email` (`email`),
  UNIQUE KEY `uq_students_username` (`username`),
  CONSTRAINT `chk_students_age` CHECK ((`age` between 15 and 100)),
  CONSTRAINT `chk_students_gender` CHECK ((`gender` in (_utf8mb4'Male',_utf8mb4'Female',_utf8mb4'Other'))),
  CONSTRAINT `chk_students_mobile` CHECK (regexp_like(`mobile`,_utf8mb4'^[0-9]{10}$')),
  CONSTRAINT `chk_students_username` CHECK (regexp_like(`username`,_utf8mb4'^[A-Za-z0-9]{4,20}$'))
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `students`
--

LOCK TABLES `students` WRITE;
/*!40000 ALTER TABLE `students` DISABLE KEYS */;
INSERT INTO `students` VALUES (1,'Aarav Sharma',20,'Male','aarav.sharma@example.edu','9876543210','B.Tech Computer Science','14 MG Road, Bengaluru','aarav01','$2a$10$LJdpIcadTZZbM.nA1GLIuOR/MNebJIb8YFAbhMplhmTN0XBNekGg.','2026-12-22 16:24:50'),(2,'Priya Nair',21,'Female','priya.nair@example.edu','9876543211','B.Sc Data Science','22 Marine Drive, Kochi','priya02','$2a$10$r8Zwl3XN57D6RFMXcO2WoOnEt/jIYA6bP4WJc/Al0iXoNbnNPn6KW','2026-12-22 16:24:50'),(3,'Rohan Verma',19,'Male','rohan.verma@example.edu','9876543212','BCA','8 Park Street, Kolkata','rohan03','$2a$10$pXB.JErkyko01rHs1RVOgeLHnQYrJ84HxzH9SOuhnqibDft8O8nRW','2026-12-22 16:24:50'),(4,'Meera Kulkarni',22,'Female','meera.kulkarni@example.edu','9876543213','M.Sc Computer Science','45 FC Road, Pune','meera04','$2a$10$sNzNpPCziTapZ4pJZtgq7eRjYT8s0jT14ipaUpXVbmmT5Nsnj//4.','2026-12-22 16:24:50'),(5,'Alex Jordan',20,'Other','alex.jordan@example.edu','9876543214','B.Tech IT','19 Jubilee Hills, Hyderabad','alexj05','$2a$10$tEQYe2fyin9.9QHW5E7c6eR1axV281ewM5.TAIs5Yw4m6Pc93MWGK','2026-12-22 16:24:50');
/*!40000 ALTER TABLE `students` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-26 21:23:49
