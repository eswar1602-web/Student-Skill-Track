-- SkillTrack database schema and reference data.
-- Exported from the local `skilltrack` database (structure + skills/roles only; no student data).
-- Usage: mysql -u root -p < schema.sql

CREATE DATABASE IF NOT EXISTS skilltrack CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE skilltrack;

CREATE TABLE IF NOT EXISTS `students` (
  `student_id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  PRIMARY KEY (`student_id`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `skills` (
  `skill_id` int NOT NULL AUTO_INCREMENT,
  `skill_name` varchar(100) NOT NULL,
  PRIMARY KEY (`skill_id`),
  UNIQUE KEY `skill_name` (`skill_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `career_roles` (
  `role_id` int NOT NULL AUTO_INCREMENT,
  `role_name` varchar(100) NOT NULL,
  PRIMARY KEY (`role_id`),
  UNIQUE KEY `role_name` (`role_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `role_skills` (
  `role_id` int NOT NULL,
  `skill_id` int NOT NULL,
  `required_level` int DEFAULT NULL,
  PRIMARY KEY (`role_id`,`skill_id`),
  KEY `skill_id` (`skill_id`),
  CONSTRAINT `role_skills_ibfk_1` FOREIGN KEY (`role_id`) REFERENCES `career_roles` (`role_id`),
  CONSTRAINT `role_skills_ibfk_2` FOREIGN KEY (`skill_id`) REFERENCES `skills` (`skill_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `student_skills` (
  `student_id` int NOT NULL,
  `skill_id` int NOT NULL,
  `proficiency` int DEFAULT NULL,
  PRIMARY KEY (`student_id`,`skill_id`),
  KEY `skill_id` (`skill_id`),
  CONSTRAINT `student_skills_ibfk_1` FOREIGN KEY (`student_id`) REFERENCES `students` (`student_id`),
  CONSTRAINT `student_skills_ibfk_2` FOREIGN KEY (`skill_id`) REFERENCES `skills` (`skill_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `assessments` (
  `assessment_id` int NOT NULL AUTO_INCREMENT,
  `student_id` int DEFAULT NULL,
  `skill_id` int DEFAULT NULL,
  `score` int DEFAULT NULL,
  `assessment_date` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`assessment_id`),
  KEY `student_id` (`student_id`),
  KEY `skill_id` (`skill_id`),
  CONSTRAINT `assessments_ibfk_1` FOREIGN KEY (`student_id`) REFERENCES `students` (`student_id`),
  CONSTRAINT `assessments_ibfk_2` FOREIGN KEY (`skill_id`) REFERENCES `skills` (`skill_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Reference data
INSERT  IGNORE INTO `skills` (`skill_id`, `skill_name`) VALUES (6,'CSS');
INSERT  IGNORE INTO `skills` (`skill_id`, `skill_name`) VALUES (5,'HTML');
INSERT  IGNORE INTO `skills` (`skill_id`, `skill_name`) VALUES (1,'Java');
INSERT  IGNORE INTO `skills` (`skill_id`, `skill_name`) VALUES (7,'JavaScript');
INSERT  IGNORE INTO `skills` (`skill_id`, `skill_name`) VALUES (4,'Machine Learning');
INSERT  IGNORE INTO `skills` (`skill_id`, `skill_name`) VALUES (2,'Python');
INSERT  IGNORE INTO `skills` (`skill_id`, `skill_name`) VALUES (3,'SQL');
INSERT  IGNORE INTO `career_roles` (`role_id`, `role_name`) VALUES (3,'Data Scientist');
INSERT  IGNORE INTO `career_roles` (`role_id`, `role_name`) VALUES (1,'Java Developer');
INSERT  IGNORE INTO `career_roles` (`role_id`, `role_name`) VALUES (2,'Python Developer');
INSERT  IGNORE INTO `career_roles` (`role_id`, `role_name`) VALUES (4,'Web Developer');
INSERT  IGNORE INTO `role_skills` (`role_id`, `skill_id`, `required_level`) VALUES (1,1,5);
INSERT  IGNORE INTO `role_skills` (`role_id`, `skill_id`, `required_level`) VALUES (1,3,4);
INSERT  IGNORE INTO `role_skills` (`role_id`, `skill_id`, `required_level`) VALUES (2,2,5);
INSERT  IGNORE INTO `role_skills` (`role_id`, `skill_id`, `required_level`) VALUES (2,3,4);
INSERT  IGNORE INTO `role_skills` (`role_id`, `skill_id`, `required_level`) VALUES (3,2,5);
INSERT  IGNORE INTO `role_skills` (`role_id`, `skill_id`, `required_level`) VALUES (3,3,4);
INSERT  IGNORE INTO `role_skills` (`role_id`, `skill_id`, `required_level`) VALUES (3,4,5);
INSERT  IGNORE INTO `role_skills` (`role_id`, `skill_id`, `required_level`) VALUES (4,5,4);
INSERT  IGNORE INTO `role_skills` (`role_id`, `skill_id`, `required_level`) VALUES (4,6,4);
INSERT  IGNORE INTO `role_skills` (`role_id`, `skill_id`, `required_level`) VALUES (4,7,5);
