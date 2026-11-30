# Student Information Management System (SIMS)

A Java desktop application for managing student records.

## Requirements

- Java JDK 17 or later
- Apache Maven
- MySQL Server
- MySQL Workbench (optional, for managing the database)

## Project Structure

The Maven project is inside the `sims/` directory. Its Java source files are in:

`sims/src/main/java/ke/mimi/sims/`

The application uses the following classes:

- `Main` — initializes the database and starts the login window
- `DBConnection` — database connection and initialization
- `LoginFrame` — staff login
- `DashboardFrame` — student record interface
- `Student` — student record model
- `StudentDAO` — database operations for student records

## Database Configuration

The real `DBConnection.java` is excluded from version control because it contains local database credentials. A safe template, `DBConnection.example.java`, is included.

1. Copy `sims/src/main/java/ke/mimi/sims/DBConnection.example.java` to `sims/src/main/java/ke/mimi/sims/DBConnection.java`.
2. Replace `YOUR_MYSQL_USERNAME` and `YOUR_MYSQL_PASSWORD` with your local MySQL credentials.
3. Make sure MySQL Server is running. The application creates the `sims` database and required tables on startup if they do not exist.

## Run the Application

Open a terminal in the `sims/` directory, then compile:

```bash
mvn clean compile
```

Run:

```bash
mvn exec:java
```

## Demo Login

| Username | Password |
|---|---|
| `admin` | `admin123` |

Change the demo password before using the application in a real environment.

## Current Functionality

- Login using the demo administrator account
- Add student records
- Display all student records
- Search records by student number or full name
- Delete a selected student record

Student records contain a student number, full name, programme, and year of study. Records are not preloaded, so the list is initially empty; add records through the application to populate it.

## Notes

- MySQL must be running for the application to connect to the database.
- Database credentials are configured locally in `DBConnection.java`.
- This is the basic admin-only version; additional roles and permissions are outside the current scope.
