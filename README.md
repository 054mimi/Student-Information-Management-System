
# Student Information Management System (SIMS)

A Java desktop application for managing student records.

## Requirements

Make sure the following are installed:

- Java JDK 17 or later
- Apache Maven
- MySQL Server
- MySQL Workbench (optional, for managing the database)

## Setup

1. Clone or download the project.
2. Make sure MySQL Server is running.
3. Open `src/main/java/ke/mimi/sims/DBConnection.java`.
4. Set the MySQL username and password to match your local MySQL configuration.
5. Open a terminal in the project directory.

The application connects to a MySQL database named `sims`. On startup, it creates the database and required tables if they do not already exist.

## Run the Application

Compile the project:

```bash
mvn clean compile
```

Run the application:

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
- Search and display student records
- Delete student records

## Database

The application creates the `sims` database and its required tables automatically. Student records are not preloaded, so the student list may initially be empty. Add student records through the application to begin populating it.

## Notes

- MySQL must be running for the application to connect to the database.
- The database connection credentials are configured in `DBConnection.java`.
- This is a basic project implementation; additional user roles and access permissions may be added in future versions.
