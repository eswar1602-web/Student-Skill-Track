# SkillTrack – Student Skill Gap Analyzer

SkillTrack is a Java 25 Maven WAR application for Apache Tomcat 10.1+.

## Run locally

1. Ensure Java 25, Maven, MySQL, and Tomcat 10.1+ are installed. Maven must run on JDK 25 (`JAVA_HOME` pointing at it); JDK 21 fails with "release version 25 not supported".
2. For a fresh machine, create the database with `mysql -u root -p < schema.sql` (tables plus the sample skills, roles, and requirements). Copy `src/main/resources/db.properties.example` to `db.properties` in the same folder and fill in your MySQL user and password (that file is git-ignored). Alternatively set the `SKILLTRACK_DB_URL`, `SKILLTRACK_DB_USER`, and `SKILLTRACK_DB_PASSWORD` environment variables, which take precedence.
3. Build the deployable WAR with `mvn clean package`.
4. Deploy `target/skilltrack.war` to Tomcat and open `http://localhost:8080/skilltrack/`.

Maven uses `src/main/java`, `src/main/resources`, and `src/main/webapp`.

## Design

- MVC: servlets handle HTTP requests; JSP files render views.
- WebSocket (`websocket.LiveEndpoint` at `/live`): every logged-in page holds a socket open. It shows how many students are online and pops a notice when another student updates their skills or completes an assessment. The endpoint reads the logged-in student from the HTTP session during the handshake and refuses anonymous connections.
- DAO classes contain all JDBC access using prepared statements and try-with-resources.
- Services contain authentication and skill-gap calculations.
- Every POST form carries a per-session CSRF token (`servlet.CsrfFilter`); a request with a missing or stale token is redirected back with a "session expired" notice.
- New account passwords are PBKDF2 hashes. A successful legacy plaintext login is upgraded to a hash automatically, without changing schema.
- The existing schema and sample data are not changed. Target career selection is stored in the authenticated HTTP session because the schema has no student-to-role column/table.
