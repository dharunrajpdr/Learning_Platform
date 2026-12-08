# Skill-Gap and Upskilling Learning Platform

A Java 21 console application for managing employees, roles, skills, courses, enrolments, and skill-gap reports. Data is stored in MySQL and accessed through JDBC.

## Requirements

- JDK 21
- Maven 3.8 or later
- MySQL 8.0 or later

## Database setup

1. Create a database and a dedicated application account in MySQL:

   ```sql
   CREATE DATABASE learning_platform CHARACTER SET utf8mb4;
   CREATE USER 'learning_app'@'localhost' IDENTIFIED BY 'replace-with-a-local-password';
   GRANT ALL PRIVILEGES ON learning_platform.* TO 'learning_app'@'localhost';
   ```

2. Select `learning_platform` in MySQL Workbench, then run `database/schema.sql` followed by `database/sample_data.sql`. The sample data is intended for a fresh schema and should only be loaded once.

3. Copy `src/main/resources/db.properties.example` to `src/main/resources/db.properties` and set the local connection details:

   ```properties
   db.url=jdbc:mysql://localhost:3306/learning_platform
   db.username=learning_app
   db.password=your-local-password
   ```

   The local `db.properties` file is ignored by Git. Do not commit credentials.

## Build, test, and run

From the repository root:

```shell
mvn clean test
mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=main.MainModule
```

The test suite does not require a live database. It covers validation and service policies, and uses mocked services for console workflows. Database-backed workflows require the MySQL setup above.

## Console menus

The main menu provides employee, role, skill, employee-skill, reports, course, and course-enrolment workflows. Reports include employee skill gaps against a selected target role, course completion rates, and the most-required skills.

Completion can be recorded using the demo Manager or L&D Admin role selection. This is a demonstration authorization check only; the application does not authenticate users.

## Database-backed integration check

Run this checklist against a local development database with the sample data loaded. It creates application data, so use a disposable database if you do not want to retain the results.

1. Run `mvn clean test`, configure `db.properties`, and start the console.
2. Open **Reports and Analytics**:
   - Run the skill-gap report for employee `1` and target role `2`.
   - Run both course completion and most-required-skills reports.
3. Open **Course Management** and create a course with capacity `1`; record the course ID printed by the application.
4. In **Manage course skills**, map that course to skill `1` (Java).
5. In **Course Enrolment**, enrol employee `1` and then employee `2` in the new course. Confirm the first is `ENROLLED` and the second is `WAITLISTED`.
6. Complete the first enrolment as Manager or L&D Admin. Promote the waitlisted enrolment and confirm it becomes enrolled. Course completion should also update the employee's mapped skill by one level, capped at level 5.
7. Re-run the reports and confirm they reflect the added course activity. Completion rates include `ENROLLED` and `COMPLETED` enrolments; waitlisted and dropped records are excluded.

The SQL views and example report queries are in `database/reports.sql`. Update the employee and target-role variables in that file before running its example skill-gap query.
