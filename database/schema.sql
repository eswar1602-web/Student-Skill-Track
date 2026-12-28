-- SkillTrack v2 fresh database. Run from the project root with mysql < database/schema.sql.
CREATE DATABASE IF NOT EXISTS skilltrack CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE skilltrack;

CREATE TABLE IF NOT EXISTS students (
  student_id INT NOT NULL AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(190) NOT NULL,
  password VARCHAR(255) NOT NULL,
  role ENUM('student','admin') NOT NULL DEFAULT 'student',
  education VARCHAR(160) NULL,
  interests TEXT NULL,
  career_goals TEXT NULL,
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (student_id), UNIQUE KEY uq_students_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS skills (
  skill_id INT NOT NULL AUTO_INCREMENT,
  skill_name VARCHAR(100) NOT NULL,
  description VARCHAR(500) NOT NULL DEFAULT '',
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  PRIMARY KEY (skill_id), UNIQUE KEY uq_skills_name (skill_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS career_roles (
  role_id INT NOT NULL AUTO_INCREMENT,
  role_name VARCHAR(100) NOT NULL,
  description VARCHAR(1000) NOT NULL DEFAULT '',
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  PRIMARY KEY (role_id), UNIQUE KEY uq_career_roles_name (role_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS role_skills (
  role_id INT NOT NULL,
  skill_id INT NOT NULL,
  required_level TINYINT NOT NULL,
  weight DECIMAL(5,2) NOT NULL DEFAULT 1.00,
  PRIMARY KEY (role_id, skill_id), KEY ix_role_skills_skill (skill_id),
  CONSTRAINT fk_role_skills_role FOREIGN KEY (role_id) REFERENCES career_roles(role_id) ON DELETE CASCADE,
  CONSTRAINT fk_role_skills_skill FOREIGN KEY (skill_id) REFERENCES skills(skill_id) ON DELETE CASCADE,
  CONSTRAINT ck_role_skill_level CHECK (required_level BETWEEN 1 AND 5),
  CONSTRAINT ck_role_skill_weight CHECK (weight > 0 AND weight <= 10)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS student_target_role (
  student_id INT NOT NULL, role_id INT NOT NULL,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (student_id), KEY ix_target_role (role_id),
  CONSTRAINT fk_target_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
  CONSTRAINT fk_target_role FOREIGN KEY (role_id) REFERENCES career_roles(role_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS student_skills (
  student_id INT NOT NULL, skill_id INT NOT NULL,
  proficiency TINYINT NOT NULL,
  demonstrated_level TINYINT NULL,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (student_id, skill_id), KEY ix_student_skills_skill (skill_id),
  CONSTRAINT fk_student_skills_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
  CONSTRAINT fk_student_skills_skill FOREIGN KEY (skill_id) REFERENCES skills(skill_id) ON DELETE CASCADE,
  CONSTRAINT ck_student_self_level CHECK (proficiency BETWEEN 1 AND 5),
  CONSTRAINT ck_student_demo_level CHECK (demonstrated_level IS NULL OR demonstrated_level BETWEEN 0 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS skill_history (
  id BIGINT NOT NULL AUTO_INCREMENT, student_id INT NOT NULL, skill_id INT NOT NULL,
  level TINYINT NOT NULL, source ENUM('self','assessment') NOT NULL DEFAULT 'self',
  recorded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id), KEY ix_skill_history_student_time (student_id, recorded_at), KEY ix_skill_history_skill (skill_id),
  CONSTRAINT fk_skill_history_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
  CONSTRAINT fk_skill_history_skill FOREIGN KEY (skill_id) REFERENCES skills(skill_id) ON DELETE CASCADE,
  CONSTRAINT ck_skill_history_level CHECK (level BETWEEN 0 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS readiness_history (
  readiness_id BIGINT NOT NULL AUTO_INCREMENT, student_id INT NOT NULL, role_id INT NOT NULL,
  percentage TINYINT NOT NULL, recorded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (readiness_id), KEY ix_readiness_student_role_time (student_id,role_id,recorded_at),
  CONSTRAINT fk_readiness_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
  CONSTRAINT fk_readiness_role FOREIGN KEY (role_id) REFERENCES career_roles(role_id) ON DELETE CASCADE,
  CONSTRAINT ck_readiness_percent CHECK (percentage BETWEEN 0 AND 100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS resources (
  id INT NOT NULL AUTO_INCREMENT, skill_id INT NOT NULL,
  title VARCHAR(200) NOT NULL, url VARCHAR(500) NOT NULL, type VARCHAR(30) NOT NULL,
  description VARCHAR(500) NOT NULL DEFAULT '', estimated_hours DECIMAL(5,1) NULL,
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  PRIMARY KEY (id), KEY ix_resources_skill (skill_id), UNIQUE KEY uq_resource_skill_title (skill_id,title),
  CONSTRAINT fk_resources_skill FOREIGN KEY (skill_id) REFERENCES skills(skill_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS skill_dependencies (
  skill_id INT NOT NULL, prerequisite_skill_id INT NOT NULL, minimum_level TINYINT NOT NULL DEFAULT 3,
  PRIMARY KEY (skill_id, prerequisite_skill_id),
  CONSTRAINT fk_dependencies_skill FOREIGN KEY (skill_id) REFERENCES skills(skill_id) ON DELETE CASCADE,
  CONSTRAINT fk_dependencies_prerequisite FOREIGN KEY (prerequisite_skill_id) REFERENCES skills(skill_id) ON DELETE CASCADE,
  CONSTRAINT ck_dependency_level CHECK (minimum_level BETWEEN 1 AND 5),
  CONSTRAINT ck_dependency_not_self CHECK (skill_id <> prerequisite_skill_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS assessment_questions (
  question_id INT NOT NULL AUTO_INCREMENT, skill_id INT NOT NULL,
  prompt VARCHAR(1000) NOT NULL, explanation VARCHAR(1000) NOT NULL DEFAULT '',
  difficulty ENUM('beginner','intermediate','advanced') NOT NULL DEFAULT 'beginner',
  is_active BOOLEAN NOT NULL DEFAULT TRUE, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (question_id), KEY ix_questions_skill (skill_id),
  CONSTRAINT fk_question_skill FOREIGN KEY (skill_id) REFERENCES skills(skill_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS assessment_options (
  option_id INT NOT NULL AUTO_INCREMENT, question_id INT NOT NULL,
  option_text VARCHAR(500) NOT NULL, is_correct BOOLEAN NOT NULL DEFAULT FALSE,
  PRIMARY KEY (option_id), KEY ix_options_question (question_id),
  CONSTRAINT fk_option_question FOREIGN KEY (question_id) REFERENCES assessment_questions(question_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS assessments (
  assessment_id INT NOT NULL AUTO_INCREMENT, student_id INT NOT NULL, skill_id INT NOT NULL,
  score TINYINT NOT NULL, total_questions SMALLINT NOT NULL DEFAULT 0,
  assessment_type ENUM('manual','mcq') NOT NULL DEFAULT 'manual',
  assessment_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (assessment_id), KEY ix_assessments_student_date (student_id, assessment_date), KEY ix_assessments_skill (skill_id),
  CONSTRAINT fk_assessments_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
  CONSTRAINT fk_assessments_skill FOREIGN KEY (skill_id) REFERENCES skills(skill_id) ON DELETE CASCADE,
  CONSTRAINT ck_assessment_score CHECK (score BETWEEN 0 AND 100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS assessment_answers (
  assessment_id INT NOT NULL, question_id INT NOT NULL, selected_option_id INT NOT NULL,
  is_correct BOOLEAN NOT NULL,
  PRIMARY KEY (assessment_id, question_id),
  CONSTRAINT fk_answer_assessment FOREIGN KEY (assessment_id) REFERENCES assessments(assessment_id) ON DELETE CASCADE,
  CONSTRAINT fk_answer_question FOREIGN KEY (question_id) REFERENCES assessment_questions(question_id) ON DELETE CASCADE,
  CONSTRAINT fk_answer_option FOREIGN KEY (selected_option_id) REFERENCES assessment_options(option_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS skill_projects (
  project_id INT NOT NULL AUTO_INCREMENT, skill_id INT NOT NULL,
  title VARCHAR(200) NOT NULL, description VARCHAR(2000) NOT NULL,
  suggested_days SMALLINT NOT NULL DEFAULT 7, is_active BOOLEAN NOT NULL DEFAULT TRUE,
  PRIMARY KEY (project_id), KEY ix_projects_skill (skill_id), UNIQUE KEY uq_project_skill_title (skill_id,title),
  CONSTRAINT fk_projects_skill FOREIGN KEY (skill_id) REFERENCES skills(skill_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS student_tasks (
  task_id BIGINT NOT NULL AUTO_INCREMENT, student_id INT NOT NULL, role_id INT NOT NULL, project_id INT NOT NULL,
  due_date DATE NULL, completed_at TIMESTAMP NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (task_id), UNIQUE KEY uq_student_task (student_id, role_id, project_id),
  KEY ix_tasks_student_due (student_id, due_date),
  CONSTRAINT fk_task_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
  CONSTRAINT fk_task_role FOREIGN KEY (role_id) REFERENCES career_roles(role_id) ON DELETE CASCADE,
  CONSTRAINT fk_task_project FOREIGN KEY (project_id) REFERENCES skill_projects(project_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS student_milestones (
  student_id INT NOT NULL, skill_id INT NOT NULL, completed BOOLEAN NOT NULL DEFAULT FALSE,
  completed_at TIMESTAMP NULL, PRIMARY KEY (student_id, skill_id),
  CONSTRAINT fk_milestone_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
  CONSTRAINT fk_milestone_skill FOREIGN KEY (skill_id) REFERENCES skills(skill_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS project_evidence (
  evidence_id BIGINT NOT NULL AUTO_INCREMENT, student_id INT NOT NULL, role_id INT NOT NULL, skill_id INT NOT NULL,
  repository_url VARCHAR(500) NOT NULL, note VARCHAR(1000) NOT NULL DEFAULT '',
  status ENUM('pending','verified','rejected') NOT NULL DEFAULT 'pending',
  reviewer_note VARCHAR(1000) NOT NULL DEFAULT '', reviewed_by INT NULL,
  submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, reviewed_at TIMESTAMP NULL,
  PRIMARY KEY (evidence_id), KEY ix_evidence_status (status, submitted_at), KEY ix_evidence_student (student_id, submitted_at),
  CONSTRAINT fk_evidence_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
  CONSTRAINT fk_evidence_role FOREIGN KEY (role_id) REFERENCES career_roles(role_id) ON DELETE CASCADE,
  CONSTRAINT fk_evidence_skill FOREIGN KEY (skill_id) REFERENCES skills(skill_id) ON DELETE CASCADE,
  CONSTRAINT fk_evidence_reviewer FOREIGN KEY (reviewed_by) REFERENCES students(student_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Career catalog and weighted requirements.
INSERT IGNORE INTO skills(skill_id,skill_name) VALUES
 (1,'Java'),(2,'Python'),(3,'SQL'),(4,'Machine Learning'),(5,'HTML'),(6,'CSS'),(7,'JavaScript'),(8,'React'),(9,'TypeScript'),
 (10,'REST APIs'),(11,'Spring Boot'),(12,'Git'),(13,'Data Analysis'),(14,'Statistics'),(15,'Data Visualization'),(16,'Pandas'),
 (17,'NumPy'),(18,'scikit-learn'),(19,'Object-Oriented Programming'),(20,'Testing'),(21,'Node.js'),(22,'Excel'),(23,'MySQL'),(24,'Linux');
INSERT IGNORE INTO career_roles(role_id,role_name,description) VALUES
 (1,'Java Developer','Build and maintain Java services and applications using object-oriented design, databases, APIs and tests.'),
 (2,'Frontend Developer','Create accessible, responsive interfaces with HTML, CSS and JavaScript frameworks.'),
 (3,'Backend Developer','Build server-side APIs and data services with reliable persistence, testing and deployment practices.'),
 (4,'Data Analyst','Turn structured data into useful findings with SQL, statistics, spreadsheets and visual communication.'),
 (5,'Python Developer','Build Python applications and services with tested code, APIs and data access.'),
 (6,'AI/ML Engineer','Prepare data, train and evaluate machine learning models, and integrate them into software products.');
INSERT IGNORE INTO role_skills(role_id,skill_id,required_level,weight) VALUES
 (1,1,5,1.5),(1,3,3,1.1),(1,10,3,1.0),(1,11,4,1.3),(1,12,3,0.8),(1,19,5,1.4),(1,20,3,1.0),(1,23,3,1.0),
 (2,5,5,1.2),(2,6,5,1.2),(2,7,5,1.5),(2,8,4,1.3),(2,9,3,1.0),(2,12,3,0.8),(2,20,3,0.8),
 (3,1,3,1.0),(3,2,3,1.0),(3,3,4,1.3),(3,10,5,1.5),(3,11,4,1.2),(3,12,3,0.8),(3,20,4,1.0),(3,23,4,1.2),(3,24,2,0.7),
 (4,2,3,0.9),(4,3,5,1.5),(4,13,5,1.5),(4,14,4,1.2),(4,15,4,1.2),(4,16,4,1.1),(4,22,4,1.0),(4,23,3,0.8),
 (5,2,5,1.5),(5,3,3,0.9),(5,10,3,1.0),(5,12,3,0.8),(5,19,4,1.2),(5,20,4,1.1),(5,21,3,1.0),(5,23,3,0.9),
 (6,2,5,1.3),(6,3,3,0.8),(6,4,5,1.5),(6,13,4,1.1),(6,14,5,1.4),(6,15,3,0.8),(6,16,4,1.1),(6,17,4,1.0),(6,18,5,1.4),(6,20,3,0.8);

INSERT IGNORE INTO skill_dependencies(skill_id,prerequisite_skill_id,minimum_level) VALUES
 (6,5,3),(7,5,3),(7,6,2),(8,7,3),(9,7,3),(11,1,3),(11,10,2),(10,12,2),
 (16,2,3),(17,2,3),(18,16,2),(18,17,2),(4,14,3),(15,13,2),(13,3,2),(23,3,2);

INSERT IGNORE INTO resources(skill_id,title,url,type,description,estimated_hours) VALUES
 (1,'Learn Java','https://dev.java/learn/','tutorial','Core Java language lessons from the OpenJDK community.',12),
 (1,'Java Programming MOOC','https://java-programming.mooc.fi/','course','University of Helsinki Java programming exercises.',35),
 (2,'The Python Tutorial','https://docs.python.org/3/tutorial/','docs','Official Python language tutorial.',10),
 (2,'Python for Everybody','https://www.py4e.com/','course','Free Python course with practical exercises.',20),
 (3,'SQLBolt','https://sqlbolt.com/','tutorial','Interactive SQL lessons and exercises.',4),
 (4,'Machine Learning Crash Course','https://developers.google.com/machine-learning/crash-course','course','Practical introduction to machine learning concepts.',15),
 (5,'Learn HTML','https://web.dev/learn/html','course','Modern HTML lessons from web.dev.',5),
 (6,'Learn CSS','https://web.dev/learn/css','course','CSS fundamentals and layout lessons.',8),
 (7,'JavaScript Guide','https://developer.mozilla.org/en-US/docs/Web/JavaScript/Guide','docs','Language guide from MDN.',8),
 (8,'React Learn','https://react.dev/learn','docs','Official React tutorial and reference.',8),
 (9,'TypeScript Handbook','https://www.typescriptlang.org/docs/handbook/intro.html','docs','Official TypeScript handbook.',6),
 (10,'MDN HTTP overview','https://developer.mozilla.org/en-US/docs/Web/HTTP/Overview','docs','HTTP request and response fundamentals.',3),
 (11,'Spring Guides','https://spring.io/guides','tutorial','Guided Spring and Spring Boot projects.',10),
 (12,'Pro Git','https://git-scm.com/book/en/v2','book','Free online book for Git fundamentals.',6),
 (13,'Kaggle Learn: Data Cleaning','https://www.kaggle.com/learn/data-cleaning','course','Hands-on data preparation lessons.',5),
 (14,'OpenIntro Statistics','https://www.openintro.org/book/os/','book','Free introductory statistics textbook.',20),
 (15,'Kaggle Learn: Data Visualization','https://www.kaggle.com/learn/data-visualization','course','Guided practice creating informative charts.',4),
 (16,'pandas Getting Started','https://pandas.pydata.org/docs/getting_started/intro_tutorials/','docs','Practical pandas tutorials.',5),
 (17,'NumPy Learn','https://numpy.org/learn/','docs','Official NumPy learning resources.',4),
 (18,'scikit-learn Tutorials','https://scikit-learn.org/stable/tutorial/index.html','docs','Machine learning tutorials and examples.',8),
 (20,'JUnit 5 User Guide','https://junit.org/junit5/docs/current/user-guide/','docs','Testing Java code with JUnit 5.',4),
 (21,'Node.js Learn','https://nodejs.org/en/learn','docs','Official Node.js learning materials.',6),
 (22,'Excel training','https://support.microsoft.com/en-us/excel','docs','Spreadsheet basics and analysis features.',5),
 (23,'MySQL Tutorial','https://dev.mysql.com/doc/mysql-tutorial-excerpt/8.0/en/','docs','Official MySQL tutorial.',5),
 (24,'Linux Journey','https://linuxjourney.com/','tutorial','Interactive introduction to Linux.',6);

INSERT IGNORE INTO skill_projects(skill_id,title,description,suggested_days) VALUES
 (1,'Java command-line tracker','Build a small command-line app that stores records in collections, validates input and includes unit tests.',7),
 (2,'Python data cleaner','Load a CSV, validate rows, handle missing values and export a clean dataset with a short report.',5),
 (3,'Relational reporting queries','Create a small relational schema and write joins, aggregates and subqueries for business questions.',4),
 (4,'Model evaluation notebook','Train a baseline classifier, compare it with a second model and explain precision, recall and data leakage.',10),
 (5,'Accessible profile page','Build a semantic HTML profile page with headings, landmarks, labels and keyboard-friendly links.',2),
 (6,'Responsive layout','Create a responsive page using Grid or Flexbox and test it at phone, tablet and desktop widths.',3),
 (7,'Interactive form','Build a validated form with clear error messages and safe DOM updates.',4),
 (8,'Component-based search view','Build a React page with reusable components, stateful filtering and empty states.',5),
 (9,'Typed API client','Add types for API data and handle loading, success and error states.',4),
 (10,'REST resource API','Design and document CRUD endpoints with validation and appropriate status codes.',5),
 (11,'Spring Boot service','Build a small Spring Boot REST service backed by a relational database.',8),
 (12,'Versioned team workflow','Use branches, commits and a pull request style review on a small practice repository.',2),
 (13,'Exploratory data report','Summarize a public dataset with a question, cleaning notes, findings and limitations.',5),
 (14,'Statistical comparison','Choose a suitable summary and comparison method for a dataset and explain the assumptions.',5),
 (15,'Data story','Create a small set of charts with clear labels and a short written explanation of the findings.',4),
 (16,'Pandas analysis notebook','Load, transform, group and summarize a dataset with a reproducible notebook.',4),
 (17,'Numerical array exercise','Implement array transformations and compare vectorized operations with loops.',3),
 (18,'Reproducible ML pipeline','Build a train/test pipeline with preprocessing, evaluation and saved experiment notes.',7),
 (19,'Domain model exercise','Model a small business domain with cohesive classes and clear responsibilities.',4),
 (20,'Test a service','Write unit tests for normal, boundary and invalid inputs in a service class.',3),
 (21,'Node API endpoint','Build an endpoint with request validation, status codes and a small test suite.',4),
 (22,'Spreadsheet analysis','Clean a small spreadsheet, use formulas or pivots and summarize the result.',3),
 (23,'Database-backed feature','Implement a feature with normalized tables, constraints and prepared queries.',5),
 (24,'Linux deployment notes','Run an application from the shell and document processes, ports and log locations.',3);

-- Two original practice questions per starter skill. Admins can add, edit and deactivate questions.
INSERT IGNORE INTO assessment_questions(question_id,skill_id,prompt,explanation,difficulty) VALUES
 (1,1,'Which keyword creates a subclass in Java?','The extends keyword declares class inheritance.','beginner'),
 (2,1,'Which collection rejects duplicate elements?','Set implementations do not contain duplicate elements.','beginner'),
 (3,2,'Which Python value represents an absent value?','None is Python’s null-like singleton value.','beginner'),
 (4,2,'Which built-in type stores key/value pairs?','A dict maps keys to values.','beginner'),
 (5,3,'Which clause filters groups after aggregation?','HAVING filters grouped results.','beginner'),
 (6,3,'Which join returns matching rows from both tables?','An INNER JOIN returns rows with a match on both sides.','beginner'),
 (7,5,'Which element is intended for the main page heading?','The h1 element identifies the primary heading.','beginner'),
 (8,5,'Which attribute connects a label to a form control?','The label for value matches the control id.','beginner'),
 (9,6,'Which CSS layout is designed for one-dimensional rows or columns?','Flexbox is suited to one-dimensional layout.','beginner'),
 (10,6,'Which property changes text color?','The color property sets foreground text color.','beginner'),
 (11,7,'Which declaration creates a block-scoped variable that can be reassigned?','let is block-scoped and allows reassignment.','beginner'),
 (12,7,'Which method creates a new array from each mapped item?','Array.map returns a new array of mapped values.','beginner'),
 (13,4,'What is a model trained to do in supervised learning?','It learns patterns from examples with known target labels.','beginner'),
 (14,4,'Why keep a test set separate from training data?','It estimates performance on data not used for fitting.','beginner'),
 (15,14,'What does a median describe?','The median is the middle value after ordering observations.','beginner'),
 (16,16,'Which pandas object is a two-dimensional labeled table?','A DataFrame stores tabular data with labeled rows and columns.','beginner');
INSERT IGNORE INTO assessment_options(option_id,question_id,option_text,is_correct) VALUES
 (1,1,'extends',1),(2,1,'implements',0),(3,1,'inherits',0),(4,1,'super',0),
 (5,2,'List',0),(6,2,'Set',1),(7,2,'Queue',0),(8,2,'Array',0),
 (9,3,'None',1),(10,3,'empty',0),(11,3,'void',0),(12,3,'false',0),
 (13,4,'list',0),(14,4,'dict',1),(15,4,'tuple',0),(16,4,'set',0),
 (17,5,'WHERE',0),(18,5,'HAVING',1),(19,5,'ORDER BY',0),(20,5,'LIMIT',0),
 (21,6,'INNER JOIN',1),(22,6,'CROSS JOIN',0),(23,6,'LEFT JOIN',0),(24,6,'UNION',0),
 (25,7,'h1',1),(26,7,'title',0),(27,7,'header',0),(28,7,'strong',0),
 (29,8,'for',1),(30,8,'name',0),(31,8,'value',0),(32,8,'type',0),
 (33,9,'Flexbox',1),(34,9,'Grid',0),(35,9,'Float',0),(36,9,'Position',0),
 (37,10,'color',1),(38,10,'font-style',0),(39,10,'text-align',0),(40,10,'background-size',0),
 (41,11,'let',1),(42,11,'var',0),(43,11,'const',0),(44,11,'static',0),
 (45,12,'map',1),(46,12,'forEach',0),(47,12,'push',0),(48,12,'sort',0),
 (49,13,'Examples with known target labels',1),(50,13,'Only unlabeled examples',0),(51,13,'Random guesses',0),(52,13,'A database schema',0),
 (53,14,'Measure performance on unseen examples',1),(54,14,'Increase training size by duplication',0),(55,14,'Choose labels manually',0),(56,14,'Remove all features',0),
 (57,15,'The middle ordered value',1),(58,15,'The most frequent value',0),(59,15,'The largest value',0),(60,15,'The total value',0),
 (61,16,'DataFrame',1),(62,16,'Series',0),(63,16,'Index',0),(64,16,'Scalar',0);
