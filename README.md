# Student Management System
[![Java tests](https://github.com/tyagivansh877-hash/Student-Management-System/actions/workflows/ci.yml/badge.svg)](https://github.com/tyagivansh877-hash/Student-Management-System/actions/workflows/ci.yml)

Java 21 desktop academic administration application with Swing, JDBC, MySQL and JUnit 5. AI-assisted learning project.

## Features
Student CRUD and search, course creation/listing, enrollment, marks, daily attendance, attendance percentages, credit-weighted GPA, CSV reports and administrator/viewer login. GPA uses an illustrative grading scale, not an official university policy.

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

## Architecture
Swing App -> Repository (implements StudentDao) -> Database -> MySQL.
Student is an immutable validated record. Academics and Security isolate grading and password logic. Prepared statements and try-with-resources are used for database operations. Passwords use salted PBKDF2-HMAC-SHA256 with 600000 iterations. Database credentials come from environment variables.

## Database
Students and courses have a many-to-many relationship through enrollments. Attendance references an enrollment and date. Foreign keys enforce integrity; deleting a student cascades to academic records. Each write is a single atomic SQL statement.

## Tests
Run mvn verify for unit tests. For integration tests against a disposable initialized database, set RUN_DB_TESTS=true and run mvn verify. GitHub Actions starts MySQL and runs both. Do not run integration tests against production data.

## Demo
Sign in as admin, add a student and course, note their IDs, enroll, record marks and attendance, open Reports, calculate GPA and export a new CSV file.

## Limitations
Local trusted desktop deployment, not a hardened multi-tenant service. Application roles do not replace database permissions. No login throttling, GUI automation, course editing/deletion, or deployment package yet. Database calls run on the Swing event thread; slow queries may freeze the UI. Use fictional student data. No screenshots or benchmark claims until measured.
