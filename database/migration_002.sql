-- Upgrade an existing SkillTrack database created with migration_001.sql.
-- Each schema addition is guarded so the migration can be safely re-run.
USE skilltrack;

DELIMITER $$
DROP PROCEDURE IF EXISTS skilltrack_add_column_if_missing$$
CREATE PROCEDURE skilltrack_add_column_if_missing(IN table_name_arg VARCHAR(64), IN column_name_arg VARCHAR(64), IN definition_arg VARCHAR(500))
BEGIN
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = table_name_arg AND column_name = column_name_arg) THEN
    SET @ddl = CONCAT('ALTER TABLE `', REPLACE(table_name_arg,'`','``'), '` ADD COLUMN `', REPLACE(column_name_arg,'`','``'), '` ', definition_arg);
    PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
  END IF;
END$$
DELIMITER ;

CALL skilltrack_add_column_if_missing('students','role',"ENUM('student','admin') NOT NULL DEFAULT 'student'");
CALL skilltrack_add_column_if_missing('students','education','VARCHAR(160) NULL');
CALL skilltrack_add_column_if_missing('students','interests','TEXT NULL');
CALL skilltrack_add_column_if_missing('students','career_goals','TEXT NULL');
CALL skilltrack_add_column_if_missing('students','is_active','BOOLEAN NOT NULL DEFAULT TRUE');
CALL skilltrack_add_column_if_missing('students','created_at','TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP');
CALL skilltrack_add_column_if_missing('skills','description',"VARCHAR(500) NOT NULL DEFAULT ''");
CALL skilltrack_add_column_if_missing('skills','is_active','BOOLEAN NOT NULL DEFAULT TRUE');
CALL skilltrack_add_column_if_missing('career_roles','description',"VARCHAR(1000) NOT NULL DEFAULT ''");
CALL skilltrack_add_column_if_missing('career_roles','is_active','BOOLEAN NOT NULL DEFAULT TRUE');
CALL skilltrack_add_column_if_missing('role_skills','weight','DECIMAL(5,2) NOT NULL DEFAULT 1.00');
CALL skilltrack_add_column_if_missing('student_skills','demonstrated_level','TINYINT NULL');
CALL skilltrack_add_column_if_missing('student_skills','updated_at','TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP');
CALL skilltrack_add_column_if_missing('skill_history','source',"ENUM('self','assessment') NOT NULL DEFAULT 'self'");
CALL skilltrack_add_column_if_missing('assessments','total_questions','SMALLINT NOT NULL DEFAULT 0');
CALL skilltrack_add_column_if_missing('assessments','assessment_type',"ENUM('manual','mcq') NOT NULL DEFAULT 'manual'");
CALL skilltrack_add_column_if_missing('resources','description',"VARCHAR(500) NOT NULL DEFAULT ''");
CALL skilltrack_add_column_if_missing('resources','estimated_hours','DECIMAL(5,1) NULL');
CALL skilltrack_add_column_if_missing('resources','is_active','BOOLEAN NOT NULL DEFAULT TRUE');
DROP PROCEDURE skilltrack_add_column_if_missing;

CREATE TABLE IF NOT EXISTS skill_dependencies (
  skill_id INT NOT NULL, prerequisite_skill_id INT NOT NULL, minimum_level TINYINT NOT NULL DEFAULT 3,
  PRIMARY KEY (skill_id, prerequisite_skill_id),
  CONSTRAINT fk_dependencies_skill FOREIGN KEY (skill_id) REFERENCES skills(skill_id) ON DELETE CASCADE,
  CONSTRAINT fk_dependencies_prerequisite FOREIGN KEY (prerequisite_skill_id) REFERENCES skills(skill_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE IF NOT EXISTS readiness_history (
  readiness_id BIGINT NOT NULL AUTO_INCREMENT, student_id INT NOT NULL, role_id INT NOT NULL,
  percentage TINYINT NOT NULL, recorded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (readiness_id), KEY ix_readiness_student_role_time (student_id,role_id,recorded_at),
  CONSTRAINT fk_readiness_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
  CONSTRAINT fk_readiness_role FOREIGN KEY (role_id) REFERENCES career_roles(role_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE IF NOT EXISTS assessment_questions (
  question_id INT NOT NULL AUTO_INCREMENT, skill_id INT NOT NULL, prompt VARCHAR(1000) NOT NULL,
  explanation VARCHAR(1000) NOT NULL DEFAULT '', difficulty ENUM('beginner','intermediate','advanced') NOT NULL DEFAULT 'beginner',
  is_active BOOLEAN NOT NULL DEFAULT TRUE, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (question_id), KEY ix_questions_skill (skill_id),
  CONSTRAINT fk_question_skill FOREIGN KEY (skill_id) REFERENCES skills(skill_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE IF NOT EXISTS assessment_options (
  option_id INT NOT NULL AUTO_INCREMENT, question_id INT NOT NULL, option_text VARCHAR(500) NOT NULL,
  is_correct BOOLEAN NOT NULL DEFAULT FALSE, PRIMARY KEY (option_id), KEY ix_options_question (question_id),
  CONSTRAINT fk_option_question FOREIGN KEY (question_id) REFERENCES assessment_questions(question_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE IF NOT EXISTS assessment_answers (
  assessment_id INT NOT NULL, question_id INT NOT NULL, selected_option_id INT NOT NULL, is_correct BOOLEAN NOT NULL,
  PRIMARY KEY (assessment_id, question_id),
  CONSTRAINT fk_answer_assessment FOREIGN KEY (assessment_id) REFERENCES assessments(assessment_id) ON DELETE CASCADE,
  CONSTRAINT fk_answer_question FOREIGN KEY (question_id) REFERENCES assessment_questions(question_id) ON DELETE CASCADE,
  CONSTRAINT fk_answer_option FOREIGN KEY (selected_option_id) REFERENCES assessment_options(option_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE IF NOT EXISTS skill_projects (
  project_id INT NOT NULL AUTO_INCREMENT, skill_id INT NOT NULL, title VARCHAR(200) NOT NULL,
  description VARCHAR(2000) NOT NULL, suggested_days SMALLINT NOT NULL DEFAULT 7, is_active BOOLEAN NOT NULL DEFAULT TRUE,
  PRIMARY KEY (project_id), KEY ix_projects_skill (skill_id), UNIQUE KEY uq_project_skill_title (skill_id,title),
  CONSTRAINT fk_projects_skill FOREIGN KEY (skill_id) REFERENCES skills(skill_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE IF NOT EXISTS student_tasks (
  task_id BIGINT NOT NULL AUTO_INCREMENT, student_id INT NOT NULL, role_id INT NOT NULL, project_id INT NOT NULL,
  due_date DATE NULL, completed_at TIMESTAMP NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (task_id), UNIQUE KEY uq_student_task (student_id, role_id, project_id), KEY ix_tasks_student_due (student_id,due_date),
  CONSTRAINT fk_task_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
  CONSTRAINT fk_task_role FOREIGN KEY (role_id) REFERENCES career_roles(role_id) ON DELETE CASCADE,
  CONSTRAINT fk_task_project FOREIGN KEY (project_id) REFERENCES skill_projects(project_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE IF NOT EXISTS project_evidence (
  evidence_id BIGINT NOT NULL AUTO_INCREMENT, student_id INT NOT NULL, role_id INT NOT NULL, skill_id INT NOT NULL,
  repository_url VARCHAR(500) NOT NULL, note VARCHAR(1000) NOT NULL DEFAULT '',
  status ENUM('pending','verified','rejected') NOT NULL DEFAULT 'pending', reviewer_note VARCHAR(1000) NOT NULL DEFAULT '',
  reviewed_by INT NULL, submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, reviewed_at TIMESTAMP NULL,
  PRIMARY KEY (evidence_id), KEY ix_evidence_status (status,submitted_at), KEY ix_evidence_student (student_id,submitted_at),
  CONSTRAINT fk_evidence_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
  CONSTRAINT fk_evidence_role FOREIGN KEY (role_id) REFERENCES career_roles(role_id) ON DELETE CASCADE,
  CONSTRAINT fk_evidence_skill FOREIGN KEY (skill_id) REFERENCES skills(skill_id) ON DELETE CASCADE,
  CONSTRAINT fk_evidence_reviewer FOREIGN KEY (reviewed_by) REFERENCES students(student_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT IGNORE INTO skills(skill_id,skill_name) VALUES
 (8,'React'),(9,'TypeScript'),(10,'REST APIs'),(11,'Spring Boot'),(12,'Git'),(13,'Data Analysis'),(14,'Statistics'),(15,'Data Visualization'),
 (16,'Pandas'),(17,'NumPy'),(18,'scikit-learn'),(19,'Object-Oriented Programming'),(20,'Testing'),(21,'Node.js'),(22,'Excel'),(23,'MySQL'),(24,'Linux');
-- Existing installations keep their original role IDs. Add requested roles by name and attach requirements by name.
INSERT IGNORE INTO career_roles(role_name,description) VALUES
 ('Frontend Developer','Create accessible, responsive interfaces with HTML, CSS and JavaScript frameworks.'),
 ('Backend Developer','Build server-side APIs and data services with reliable persistence, testing and deployment practices.'),
 ('Data Analyst','Turn structured data into useful findings with SQL, statistics, spreadsheets and visual communication.'),
 ('AI/ML Engineer','Prepare data, train and evaluate machine learning models, and integrate them into software products.');
UPDATE career_roles SET description='Build and maintain Java services and applications using object-oriented design, databases, APIs and tests.' WHERE role_name='Java Developer' AND description='';
UPDATE career_roles SET description='Build Python applications and services with tested code, APIs and data access.' WHERE role_name='Python Developer' AND description='';
INSERT IGNORE INTO role_skills(role_id,skill_id,required_level,weight)
SELECT r.role_id,s.skill_id,rs.required_level,rs.weight FROM (
 SELECT 'Java Developer' role_name,'Java' skill_name,5 required_level,1.5 weight UNION ALL SELECT 'Java Developer','SQL',3,1.1 UNION ALL SELECT 'Java Developer','Spring Boot',4,1.3 UNION ALL SELECT 'Java Developer','Object-Oriented Programming',5,1.4 UNION ALL SELECT 'Java Developer','Testing',3,1.0 UNION ALL SELECT 'Java Developer','Git',3,.8 UNION ALL
 SELECT 'Frontend Developer','HTML',5,1.2 UNION ALL SELECT 'Frontend Developer','CSS',5,1.2 UNION ALL SELECT 'Frontend Developer','JavaScript',5,1.5 UNION ALL SELECT 'Frontend Developer','React',4,1.3 UNION ALL SELECT 'Frontend Developer','TypeScript',3,1.0 UNION ALL SELECT 'Frontend Developer','Git',3,.8 UNION ALL
 SELECT 'Backend Developer','Java',4,1 UNION ALL SELECT 'Backend Developer','SQL',4,1.3 UNION ALL SELECT 'Backend Developer','REST APIs',5,1.5 UNION ALL SELECT 'Backend Developer','Spring Boot',4,1.2 UNION ALL SELECT 'Backend Developer','Testing',4,1 UNION ALL SELECT 'Backend Developer','MySQL',4,1.2 UNION ALL
 SELECT 'Data Analyst','Python',3,.9 UNION ALL SELECT 'Data Analyst','SQL',5,1.5 UNION ALL SELECT 'Data Analyst','Data Analysis',5,1.5 UNION ALL SELECT 'Data Analyst','Statistics',4,1.2 UNION ALL SELECT 'Data Analyst','Data Visualization',4,1.2 UNION ALL SELECT 'Data Analyst','Pandas',4,1.1 UNION ALL SELECT 'Data Analyst','Excel',4,1 UNION ALL
 SELECT 'Python Developer','Python',5,1.5 UNION ALL SELECT 'Python Developer','SQL',3,.9 UNION ALL SELECT 'Python Developer','REST APIs',3,1 UNION ALL SELECT 'Python Developer','Git',3,.8 UNION ALL SELECT 'Python Developer','Object-Oriented Programming',4,1.2 UNION ALL SELECT 'Python Developer','Testing',4,1.1 UNION ALL
 SELECT 'AI/ML Engineer','Python',5,1.3 UNION ALL SELECT 'AI/ML Engineer','Machine Learning',5,1.5 UNION ALL SELECT 'AI/ML Engineer','Statistics',5,1.4 UNION ALL SELECT 'AI/ML Engineer','Pandas',4,1.1 UNION ALL SELECT 'AI/ML Engineer','NumPy',4,1 UNION ALL SELECT 'AI/ML Engineer','scikit-learn',5,1.4
) rs JOIN career_roles r ON r.role_name=rs.role_name JOIN skills s ON s.skill_name=rs.skill_name;

INSERT IGNORE INTO skill_dependencies(skill_id,prerequisite_skill_id,minimum_level)
SELECT s.skill_id,p.skill_id,d.minimum_level FROM (
 SELECT 'CSS' skill_name,'HTML' prerequisite,3 minimum_level UNION ALL SELECT 'JavaScript','HTML',3 UNION ALL SELECT 'React','JavaScript',3 UNION ALL SELECT 'TypeScript','JavaScript',3 UNION ALL SELECT 'Spring Boot','Java',3 UNION ALL SELECT 'Pandas','Python',3 UNION ALL SELECT 'NumPy','Python',3 UNION ALL SELECT 'scikit-learn','Pandas',2 UNION ALL SELECT 'Machine Learning','Statistics',3
) d JOIN skills s ON s.skill_name=d.skill_name JOIN skills p ON p.skill_name=d.prerequisite;

INSERT IGNORE INTO resources(skill_id,title,url,type)
SELECT s.skill_id,r.title,r.url,r.type FROM (
 SELECT 'React' skill_name,'React Learn' title,'https://react.dev/learn' url,'docs' type UNION ALL
 SELECT 'TypeScript','TypeScript Handbook','https://www.typescriptlang.org/docs/handbook/intro.html','docs' UNION ALL
 SELECT 'Statistics','OpenIntro Statistics','https://www.openintro.org/book/os/','book' UNION ALL
 SELECT 'Data Visualization','Kaggle Learn: Data Visualization','https://www.kaggle.com/learn/data-visualization','course' UNION ALL
 SELECT 'Pandas','pandas tutorials','https://pandas.pydata.org/docs/getting_started/intro_tutorials/','docs' UNION ALL
 SELECT 'NumPy','NumPy Learn','https://numpy.org/learn/','docs' UNION ALL
 SELECT 'scikit-learn','scikit-learn Tutorials','https://scikit-learn.org/stable/tutorial/index.html','docs' UNION ALL
 SELECT 'Excel','Microsoft Excel help','https://support.microsoft.com/en-us/excel','docs' UNION ALL
 SELECT 'Spring Boot','Spring Guides','https://spring.io/guides','tutorial' UNION ALL
 SELECT 'Git','Pro Git','https://git-scm.com/book/en/v2','book' UNION ALL
 SELECT 'Testing','JUnit 5 User Guide','https://junit.org/junit5/docs/current/user-guide/','docs' UNION ALL
 SELECT 'Linux','Linux Journey','https://linuxjourney.com/','tutorial'
) r JOIN skills s ON s.skill_name=r.skill_name
WHERE NOT EXISTS(SELECT 1 FROM resources existing WHERE existing.skill_id=s.skill_id AND existing.title=r.title);

INSERT IGNORE INTO skill_projects(skill_id,title,description,suggested_days)
SELECT s.skill_id,p.title,p.description,p.days FROM (
 SELECT 'TypeScript' skill_name,'Typed API client' title,'Add types for API data and handle loading, success and error states.' description,4 days UNION ALL
 SELECT 'Git','Versioned team workflow','Use branches, meaningful commits and a reviewed change on a practice repository.',2 UNION ALL
 SELECT 'Data Analysis','Exploratory data report','Summarize a public dataset with a question, cleaning notes, findings and limitations.',5 UNION ALL
 SELECT 'NumPy','Numerical array exercise','Implement array transformations and compare vectorized operations with loops.',3 UNION ALL
 SELECT 'scikit-learn','Reproducible ML pipeline','Build a train/test pipeline with preprocessing, evaluation and saved experiment notes.',7 UNION ALL
 SELECT 'Object-Oriented Programming','Domain model exercise','Model a small business domain with cohesive classes and clear responsibilities.',4 UNION ALL
 SELECT 'Node.js','Node API endpoint','Build an endpoint with request validation, status codes and a small test suite.',4 UNION ALL
 SELECT 'Excel','Spreadsheet analysis','Clean a spreadsheet, use formulas or pivots and summarize the result.',3 UNION ALL
 SELECT 'MySQL','Database-backed feature','Implement a feature with normalized tables, constraints and prepared queries.',5 UNION ALL
 SELECT 'Linux','Linux deployment notes','Run an application from the shell and document processes, ports and log locations.',3
) p JOIN skills s ON s.skill_name=p.skill_name;

INSERT IGNORE INTO skill_projects(skill_id,title,description,suggested_days)
SELECT s.skill_id,p.title,p.description,p.days FROM (
 SELECT 'Java' skill_name,'Java command-line tracker' title,'Build a command-line app that stores records in collections, validates input and includes unit tests.' description,7 days UNION ALL
 SELECT 'Python','Python data cleaner','Load a CSV, validate rows, handle missing values and export a clean dataset with a short report.',5 UNION ALL
 SELECT 'SQL','Relational reporting queries','Create a small relational schema and write joins, aggregates and subqueries for business questions.',4 UNION ALL
 SELECT 'HTML','Accessible profile page','Build a semantic HTML profile page with headings, landmarks, labels and keyboard-friendly links.',2 UNION ALL
 SELECT 'CSS','Responsive layout','Create a responsive page using Grid or Flexbox and test phone, tablet and desktop widths.',3 UNION ALL
 SELECT 'JavaScript','Interactive form','Build a validated form with clear error messages and safe DOM updates.',4 UNION ALL
 SELECT 'Machine Learning','Model evaluation notebook','Train a baseline classifier, compare it with a second model and explain evaluation results.',10 UNION ALL
 SELECT 'Statistics','Statistical comparison','Choose a suitable summary and comparison method for a dataset and explain the assumptions.',5 UNION ALL
 SELECT 'Pandas','Pandas analysis notebook','Load, transform, group and summarize a dataset with a reproducible notebook.',4 UNION ALL
 SELECT 'React','Component search view','Build reusable components, stateful filtering and an accessible empty state.',5 UNION ALL
 SELECT 'REST APIs','REST resource API','Design and document CRUD endpoints with validation and appropriate response status codes.',5 UNION ALL
 SELECT 'Spring Boot','Spring Boot service','Build a REST service backed by a relational database.',8 UNION ALL
 SELECT 'Data Visualization','Data story','Create labeled charts with a short written explanation of the findings.',4 UNION ALL
 SELECT 'Testing','Test a service','Write unit tests for normal, boundary and invalid inputs in a service class.',3
) p JOIN skills s ON s.skill_name=p.skill_name;

INSERT IGNORE INTO assessment_questions(question_id,skill_id,prompt,explanation,difficulty)
SELECT q.id,s.skill_id,q.prompt,q.explanation,'beginner' FROM (
 SELECT 101 id,'Java' skill_name,'Which keyword creates a subclass in Java?' prompt,'The extends keyword declares class inheritance.' explanation UNION ALL
 SELECT 102,'Python','Which Python value represents an absent value?','None is Python’s null-like singleton value.' UNION ALL
 SELECT 103,'SQL','Which clause filters groups after aggregation?','HAVING filters grouped results.' UNION ALL
 SELECT 104,'HTML','Which element is intended for the main page heading?','The h1 element identifies the primary heading.' UNION ALL
 SELECT 105,'JavaScript','Which declaration creates a block-scoped variable that can be reassigned?','let is block-scoped and allows reassignment.' UNION ALL
 SELECT 106,'Machine Learning','Why keep a test set separate from training data?','It estimates performance on data not used for fitting.' UNION ALL
 SELECT 107,'CSS','Which layout is designed for one-dimensional rows or columns?','Flexbox is suited to one-dimensional layout.' UNION ALL
 SELECT 108,'Statistics','What does a median describe?','The median is the middle value after ordering observations.' UNION ALL
 SELECT 109,'Java','Which collection rejects duplicate elements?','Set implementations do not contain duplicate elements.' UNION ALL
 SELECT 110,'Python','Which built-in type stores key/value pairs?','A dict maps keys to values.' UNION ALL
 SELECT 111,'SQL','Which join returns rows with a match on both sides?','An INNER JOIN returns rows with a match on both sides.' UNION ALL
 SELECT 112,'HTML','Which attribute connects a label to a form control?','The label for value matches the control id.' UNION ALL
 SELECT 113,'JavaScript','Which method creates a new array from each mapped item?','Array.map returns a new array of mapped values.' UNION ALL
 SELECT 114,'Machine Learning','What is a supervised model trained to learn from?','It learns from examples with known target labels.' UNION ALL
 SELECT 115,'CSS','Which property sets the foreground text color?','The color property sets foreground text color.' UNION ALL
 SELECT 116,'Statistics','Which summary is most affected by one extreme value?','The mean is more affected by extreme values than the median.'
) q JOIN skills s ON s.skill_name=q.skill_name;
INSERT IGNORE INTO assessment_options(option_id,question_id,option_text,is_correct) VALUES
 (101,101,'extends',1),(102,101,'implements',0),(103,101,'inherits',0),(104,101,'super',0),
 (105,102,'None',1),(106,102,'empty',0),(107,102,'void',0),(108,102,'false',0),
 (109,103,'WHERE',0),(110,103,'HAVING',1),(111,103,'ORDER BY',0),(112,103,'LIMIT',0),
 (113,104,'h1',1),(114,104,'title',0),(115,104,'header',0),(116,104,'strong',0),
 (117,105,'let',1),(118,105,'var',0),(119,105,'const',0),(120,105,'static',0),
 (121,106,'Measure performance on unseen examples',1),(122,106,'Duplicate training rows',0),(123,106,'Manually choose labels',0),(124,106,'Remove all features',0),
 (125,107,'Flexbox',1),(126,107,'Grid',0),(127,107,'Float',0),(128,107,'Position',0),
 (129,108,'The middle ordered value',1),(130,108,'The most frequent value',0),(131,108,'The largest value',0),(132,108,'The total value',0),
 (133,109,'List',0),(134,109,'Set',1),(135,109,'Queue',0),(136,109,'Array',0),
 (137,110,'list',0),(138,110,'dict',1),(139,110,'tuple',0),(140,110,'set',0),
 (141,111,'INNER JOIN',1),(142,111,'CROSS JOIN',0),(143,111,'LEFT JOIN',0),(144,111,'UNION',0),
 (145,112,'for',1),(146,112,'name',0),(147,112,'value',0),(148,112,'type',0),
 (149,113,'map',1),(150,113,'forEach',0),(151,113,'push',0),(152,113,'sort',0),
 (153,114,'Examples with known target labels',1),(154,114,'Only unlabeled examples',0),(155,114,'Random guesses',0),(156,114,'A database schema',0),
 (157,115,'color',1),(158,115,'font-style',0),(159,115,'text-align',0),(160,115,'background-size',0),
 (161,116,'The mean',1),(162,116,'The median',0),(163,116,'The mode',0),(164,116,'The range',0);
