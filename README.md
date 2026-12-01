# Student Information Management System (SIMS)

SIMS is a Java 17 desktop application built with Swing, Maven, JDBC, and MySQL. It demonstrates student administration, account roles, academic setup, course registration, and a basic student summary report.

## Requirements
- JDK 17+
- Maven
- MySQL Server

## Project layout
The Maven project is in `sims/`. Java source is under `sims/src/main/java/ke/mimi/sims/`.

## Configure the database
1. Copy `sims/DBConnection.example.txt` to `sims/src/main/java/ke/mimi/sims/DBConnection.java`.
2. In the copied file, set `YOUR_MYSQL_USERNAME` and `YOUR_MYSQL_PASSWORD`.
3. Ensure MySQL is running and the configured account can create the `sims` database and tables.
4. Start the application. Startup creates missing tables, applies non-destructive additions for the status/account-link columns, and inserts repeat-safe starter records.

The example is deliberately outside `src/main/java` so Maven does not compile it as a second `DBConnection` class. Keep real credentials out of Git.

## Run
From the `sims/` directory:

```bash
mvn clean compile
mvn exec:java
```

## Demo login accounts
These accounts and the sample student are inserted on startup if they do not already exist:

| Role | Username | Password |
|---|---|---|
| Administrator | `admin` | `admin123` |
| Registration Officer | `registrar` | `registrar123` |
| Student | `student` | `student123` |

The demo student is `STU-001` (Demo Student). The starter academic data includes Computing and Information Technology, the BSc Software Engineering programme and degree/course, unit SWE101, and academic period 2026/2027 Semester 1. The student account is linked to STU-001.

These are demonstration credentials, not secure production accounts. Change or remove them before using real data.

## Roles and workflows

### Administrator
- View, search, register, update, change status, and delete student records.
- Create ADMIN, REGISTRATION_OFFICER, and STUDENT accounts. Student accounts are linked to a student number.
- Add departments, programmes, degree/courses, course units, and academic year/semester periods.
- Register students in course units for an academic period.
- Generate a basic student count grouped by programme and status.

### Registration Officer
- Register, search, update, change status, and delete student records.
- Register students in course units for an academic period.

### Student
- View the student record linked to their account.
- Submit course registrations for their own student number.

Student records contain student number, full name, programme, year of study, and status (ACTIVE, SUSPENDED, GRADUATED, or WITHDRAWN). Duplicate student/course/period registrations are blocked by a database uniqueness constraint.

## Limitations
This is a learning-project implementation, not production-ready software:
- Passwords are stored as plain text to match the existing schema; do not use real credentials.
- Account management currently supports account creation, not editing passwords, disabling accounts, or deleting accounts.
- Department, programme, degree/course, and course-unit records now have separate model and DAO classes. The academic setup UI links a degree/course to a programme and a course unit to a degree/course; legacy student programme text has not yet been migrated to a foreign-key relationship.
- Course registration remains a basic workflow; it records course units and academic periods, but does not yet provide a full registration-history management screen.
- Reports are limited to student counts by programme and status.
- Fees, exams, payroll, and hostel management are not included.
