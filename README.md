# SkillTrack — Student Skill Gap Analyzer

SkillTrack helps college students compare their current skills with a target career, identify the highest priority gaps, and follow a practical learning plan. Student ratings and demonstrated proficiency from assessments are stored separately.

## Implemented features

- Student registration, login, logout, PBKDF2 password hashes, server-side session checks, CSRF protection, and student/admin access control.
- Student profile with education, interests, career goal, self-reported skill levels, and demonstrated skill levels.
- Career catalog with Java Developer, Frontend Developer, Backend Developer, Data Analyst, Python Developer, and AI/ML Engineer. Administrators can manage roles and required skills.
- Per-skill multiple-choice assessments, answer history, score-based demonstrated proficiency, and assessment history.
- Weighted gap analysis and career readiness percentage, with role/skill comparison charts.
- Learning roadmap with learning resources, practical projects, due dates, completion tracking, and prerequisite-first ordering.
- Progress dashboard with readiness trends, skill history, assessment history, and pending/completed work.
- GitHub project evidence submissions and administrator review that can update demonstrated proficiency.
- Admin tools for students, roles, skills, resources, projects, assessment questions, and evidence review.
- Responsive JSP/Bootstrap interface and Chart.js charts. There is no gamification.

## Stack and architecture

- Java 25, Maven, Jakarta Servlet 6, JSP/JSTL, and Apache Tomcat 10.1+.
- MySQL 8 with JDBC and prepared statements; no ORM.
- HTML, CSS, JavaScript, Bootstrap 5, and Chart.js.
- MVC: servlet controllers call services and DAOs, then render JSP views. Business rules live in services; JDBC is in `src/main/java/dao`.

## Database

For a new database, run `database/schema.sql`. It creates the current schema and seeds roles, skills, weighted role requirements, prerequisite links, resources, projects, and quiz questions.

For a database from the earlier SkillTrack version, back up the database first, then run these scripts in order:

```sh
mysql -u root -p skilltrack < database/migration_001.sql
mysql -u root -p skilltrack < database/migration_002.sql
```

The migrations are additive and safe to rerun. They preserve existing users and data, then add the current role, skill, assessment, project, and readiness features. Existing additional roles are retained.

## Local setup

1. Install JDK 25, Maven, MySQL 8, and Tomcat 10.1 or newer.
2. Create the database and apply `database/schema.sql`, or apply the migrations above to an existing database.
3. Copy `src/main/resources/db.properties.example` to `src/main/resources/db.properties` and set `db.user` and `db.password`. The actual properties file is ignored by Git. You can instead set `SKILLTRACK_DB_URL`, `SKILLTRACK_DB_USER`, and `SKILLTRACK_DB_PASSWORD`.
4. Build and test:

   ```sh
   mvn clean package
   ```

5. Copy `target/skilltrack.war` into Tomcat's `webapps` directory and open `http://localhost:8080/skilltrack/`.
6. Register an account. To grant admin access, use a trusted database administrator account and promote the intended user:

   ```sql
   UPDATE students SET role = 'admin' WHERE email = 'admin@example.com';
   ```

   Sign out and back in after changing the role.

## Verification

Run the unit and build checks with:

```sh
mvn test
mvn package
```

`SkillGapServiceTest`, `RoadmapServiceTest`, and `SkillTrackRulesTest` cover readiness, weighted requirements, demonstrated levels, assessment score conversion, and prerequisite ordering. `SkillTrackDatabaseFlowTest` is an opt-in MySQL integration test. Configure `SKILLTRACK_DB_URL`, `SKILLTRACK_DB_USER`, and `SKILLTRACK_DB_PASSWORD`, then run `mvn test -Dskilltrack.integration=1`; it creates uniquely named temporary records and cleans them up. A `db.properties` file on the test classpath also supplies the database configuration.

## Important calculation rules

- Readiness is the weighted sum of proficiency capped at each role requirement divided by the weighted sum of required proficiency.
- Demonstrated proficiency takes precedence over self-reported proficiency when calculating gaps. If no assessment has demonstrated a level, the self-rating is used.
- A gap is prioritized by prerequisite order first, then by weighted gap priority. Roadmap items include resources and projects for the related skill.
- Question edits create a new question version so historic answer records continue to refer to the original options.

## Project layout

```text
database/                 Fresh schema and upgrade migrations
src/main/java/            Models, DAOs, services, servlets, filters, utilities
src/main/webapp/           JSP views, CSS, JavaScript, WEB-INF configuration
src/test/java/service/     Unit and opt-in database flow tests
```
