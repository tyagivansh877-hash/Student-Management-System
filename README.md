# Academic Studio — Student Management System
[![Java tests](https://github.com/tyagivansh877-hash/Student-Management-System/actions/workflows/ci.yml/badge.svg)](https://github.com/tyagivansh877-hash/Student-Management-System/actions/workflows/ci.yml)

Java 21 desktop academic administration application with Swing, JDBC, MySQL and JUnit 5. AI-assisted learning project.

## Features
Student CRUD and search, course CRUD, enrollment, marks, daily attendance, attendance percentages, credit-weighted GPA, CSV reports and administrator/viewer login. GPA uses an illustrative grading scale, not an official university policy.

## Setup
Install JDK 21, Maven and Docker Compose. In an interactive terminal:
```sh
export DB_PASSWORD="$(openssl rand -hex 24)"
export MYSQL_ROOT_PASSWORD="$(openssl rand -hex 24)"
docker compose up -d
mvn -B package dependency:copy-dependencies
java -cp 'target/classes:target/dependency/*' portfolio.App create-user admin ADMIN
java -cp 'target/classes:target/dependency/*' portfolio.App
```
Wait for MySQL initialization before creating a user. Keep the same database password across restarts; store it securely outside the repository. The classpath separator is ':' on macOS/Linux and ';' on Windows. Create a read-only application user using VIEWER instead of ADMIN. The create-user command is intended for trusted local database operators only.

## Dashboard
Nimbus desktop theme, sidebar navigation, sortable tables, student/course/enrollment counts, marks distribution and mean enrollment attendance. Missing marks and attendance are excluded from their respective aggregates. Attendance is an unweighted mean of enrollment percentages, not a session-weighted institutional attendance rate.

## Architecture
Swing App -> Repository (implements StudentDao) -> Database -> MySQL.
Student is an immutable validated record. Academics and Security isolate grading and password logic. Prepared statements and try-with-resources are used for database operations. Passwords use salted PBKDF2-HMAC-SHA256 with 600000 iterations. Database credentials come from environment variables.

## Database
Students and courses have a many-to-many relationship through enrollments. Attendance references an enrollment and date. Foreign keys enforce integrity; deleting a student cascades to academic records. Each write is a single atomic SQL statement. SwingWorker runs database queries, authentication and CSV writes off the event dispatch thread; buttons are disabled during operations and UI updates happen on completion.

## Tests
Run mvn verify for unit tests. For integration tests against a disposable initialized database, set RUN_DB_TESTS=true and run mvn verify. GitHub Actions starts MySQL and runs both. Do not run integration tests against production data.

## Demo
Sign in as admin, add a student and course, note their IDs, enroll, record marks and attendance, open Reports, calculate GPA and export a new CSV file.

## Security boundaries and limitations
Local trusted desktop deployment, not a hardened multi-tenant service. Application roles do not replace database permissions. Five failed logins trigger a 30-second in-process cooldown; restarting the application bypasses it. The database account and local user provisioning command are for trusted operators only. No end-to-end GUI automation or deployment package yet. Dashboard queries are separate reads, not a transactionally consistent snapshot. Use fictional student data. No screenshots or benchmark claims until measured.

## Manual acceptance checklist
Sign in as administrator and viewer; verify viewer cannot mutate records. Create, edit and delete a course; confirm cascade warning. Record marks and attendance, verify dashboard counts and chart bins. Export CSV to a new path. Check the window remains responsive during a slow query. Verify login cooldown after five invalid attempts.

