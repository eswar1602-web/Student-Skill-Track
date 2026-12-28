-- SkillTrack migration 001: adds tables for persisted career targets.
-- Additive only: no existing table or row is altered or removed, and every statement is
-- safe to re-run. Usage from the project root: mysql -u root -p < database/migration_001.sql
-- (Fresh installs get the same tables from schema.sql.)

USE skilltrack;

-- One target career role per student (replaces the session-only selection).
CREATE TABLE IF NOT EXISTS `student_target_role` (
  `student_id` int NOT NULL,
  `role_id` int NOT NULL,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`student_id`),
  KEY `role_id` (`role_id`),
  CONSTRAINT `student_target_role_ibfk_1` FOREIGN KEY (`student_id`) REFERENCES `students` (`student_id`),
  CONSTRAINT `student_target_role_ibfk_2` FOREIGN KEY (`role_id`) REFERENCES `career_roles` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Every create/update of a student's skill level is recorded here (written in the same
-- transaction as the student_skills change).
CREATE TABLE IF NOT EXISTS `skill_history` (
  `id` int NOT NULL AUTO_INCREMENT,
  `student_id` int NOT NULL,
  `skill_id` int NOT NULL,
  `level` int NOT NULL,
  `recorded_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `student_skill_time` (`student_id`, `skill_id`, `recorded_at`),
  KEY `skill_id` (`skill_id`),
  CONSTRAINT `skill_history_ibfk_1` FOREIGN KEY (`student_id`) REFERENCES `students` (`student_id`),
  CONSTRAINT `skill_history_ibfk_2` FOREIGN KEY (`skill_id`) REFERENCES `skills` (`skill_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Give skills that existed before this migration a starting point in the history.
-- Inserts only; runs once per student/skill because it skips pairs that already have history.
INSERT INTO `skill_history` (`student_id`, `skill_id`, `level`)
SELECT ss.`student_id`, ss.`skill_id`, ss.`proficiency`
FROM `student_skills` ss
WHERE ss.`proficiency` IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `skill_history` h WHERE h.`student_id` = ss.`student_id` AND h.`skill_id` = ss.`skill_id`);

-- Learning resources linked to a skill (type: course, tutorial, docs, book, guide).
CREATE TABLE IF NOT EXISTS `resources` (
  `id` int NOT NULL AUTO_INCREMENT,
  `skill_id` int NOT NULL,
  `title` varchar(200) NOT NULL,
  `url` varchar(500) NOT NULL,
  `type` varchar(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `skill_id` (`skill_id`),
  CONSTRAINT `resources_ibfk_1` FOREIGN KEY (`skill_id`) REFERENCES `skills` (`skill_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- A student's roadmap milestones: one per student and skill, marked complete from the roadmap.
CREATE TABLE IF NOT EXISTS `student_milestones` (
  `student_id` int NOT NULL,
  `skill_id` int NOT NULL,
  `completed` tinyint(1) NOT NULL DEFAULT 0,
  `completed_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`student_id`, `skill_id`),
  KEY `skill_id` (`skill_id`),
  CONSTRAINT `student_milestones_ibfk_1` FOREIGN KEY (`student_id`) REFERENCES `students` (`student_id`),
  CONSTRAINT `student_milestones_ibfk_2` FOREIGN KEY (`skill_id`) REFERENCES `skills` (`skill_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Learning resources (fixed ids so re-running the script does not duplicate them)
INSERT IGNORE INTO `resources` (`id`, `skill_id`, `title`, `url`, `type`) VALUES
  (1, 1, 'Learn Java (dev.java)', 'https://dev.java/learn/', 'tutorial'),
  (2, 1, 'Java Programming MOOC (University of Helsinki)', 'https://java-programming.mooc.fi/', 'course'),
  (3, 1, 'The Java Tutorials (Oracle)', 'https://docs.oracle.com/javase/tutorial/', 'docs'),
  (4, 2, 'The Python Tutorial (python.org)', 'https://docs.python.org/3/tutorial/', 'docs'),
  (5, 2, 'Python for Everybody', 'https://www.py4e.com/', 'course'),
  (6, 2, 'Automate the Boring Stuff with Python', 'https://automatetheboringstuff.com/', 'book'),
  (7, 3, 'SQLBolt interactive lessons', 'https://sqlbolt.com/', 'tutorial'),
  (8, 3, 'Select Star SQL', 'https://selectstarsql.com/', 'book'),
  (9, 4, 'Machine Learning Crash Course (Google)', 'https://developers.google.com/machine-learning/crash-course', 'course'),
  (10, 4, 'Practical Deep Learning for Coders (fast.ai)', 'https://course.fast.ai/', 'course'),
  (11, 4, 'scikit-learn User Guide', 'https://scikit-learn.org/stable/user_guide.html', 'docs'),
  (12, 5, 'Learn HTML (web.dev)', 'https://web.dev/learn/html', 'course'),
  (13, 5, 'HTML reference (MDN)', 'https://developer.mozilla.org/en-US/docs/Web/HTML', 'docs'),
  (14, 6, 'Learn CSS (web.dev)', 'https://web.dev/learn/css', 'course'),
  (15, 6, 'CSS reference (MDN)', 'https://developer.mozilla.org/en-US/docs/Web/CSS', 'docs'),
  (16, 6, 'A Complete Guide to Flexbox (CSS-Tricks)', 'https://css-tricks.com/snippets/css/a-guide-to-flexbox/', 'guide'),
  (17, 7, 'The Modern JavaScript Tutorial', 'https://javascript.info/', 'tutorial'),
  (18, 7, 'JavaScript Guide (MDN)', 'https://developer.mozilla.org/en-US/docs/Web/JavaScript/Guide', 'docs'),
  (19, 7, 'Eloquent JavaScript', 'https://eloquentjavascript.net/', 'book');
