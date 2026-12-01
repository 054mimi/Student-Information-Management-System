# Student Information Management System (SIMS)

SIMS is a Java 17 desktop application built with Swing, Maven, JDBC, and MySQL for basic student administration and academic registration.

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
4. Run the application. Startup creates missing tables and adds the new status/account-link columns to existing databases without dropping data.

The example is deliberately outside `src/main/java` so Maven does not compile it as a second `DBConnection` class. Keep real credentials out of Git.

## Run
From the `sims/` directory:

```bash
mvn clean compile
mvn exec:java
```

## Initial account
- Username: `admin`
- Password: `admin123`

Change the demo password before real use.

## Current workflows
- **Admin:** manage student records; create ADMIN, REGISTRATION_OFFICER, and STUDENT accounts; add departments, programmes, course units, and academic periods; view student totals grouped by programme and status.
- **Registration Officer:** register, search, update, change status, and delete student records.
- **Student:** view their linked student record and submit course registrations for their own student number.
- **Course registration:** associates a student, course unit, and academic period; duplicate combinations are prevented by the database.
- Student records include student number, name, programme, year of study, and status (ACTIVE, SUSPENDED, GRADUATED, or WITHDRAWN).

## Important limitations
This is a learning-project implementation, not production-ready software. Passwords are currently stored as plain text to match the existing project schema; do not use real credentials. Course registration currently asks for database IDs for course units and academic periods. The reports are basic student counts, not a full academic reporting suite. Fees, exams, payroll, and hostel management are not included.
