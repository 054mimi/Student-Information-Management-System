package ke.mimi.sims;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/sims";
    private static final String USER = "YOUR_MYSQL_USERNAME";
    private static final String PASSWORD = "YOUR_MYSQL_PASSWORD";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void initializeDatabase() throws SQLException {
        try (Connection connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/", USER, PASSWORD);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE DATABASE IF NOT EXISTS sims");
        }

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS UserAccount (
                    user_id INT AUTO_INCREMENT PRIMARY KEY,
                    username VARCHAR(50) NOT NULL UNIQUE,
                    password VARCHAR(100) NOT NULL,
                    role VARCHAR(30) NOT NULL,
                    linked_student_no VARCHAR(30) NULL
                )
                """);
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Department (
                    department_id INT AUTO_INCREMENT PRIMARY KEY,
                    department_name VARCHAR(100) NOT NULL UNIQUE
                )
                """);
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Programme (
                    programme_id INT AUTO_INCREMENT PRIMARY KEY,
                    programme_name VARCHAR(120) NOT NULL UNIQUE,
                    department_id INT NULL,
                    FOREIGN KEY (department_id) REFERENCES Department(department_id)
                        ON DELETE SET NULL
                )
                """);
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS CourseUnit (
                    course_id INT AUTO_INCREMENT PRIMARY KEY,
                    course_code VARCHAR(20) NOT NULL UNIQUE,
                    course_name VARCHAR(120) NOT NULL,
                    programme_id INT NULL,
                    FOREIGN KEY (programme_id) REFERENCES Programme(programme_id)
                        ON DELETE SET NULL
                )
                """);
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS AcademicPeriod (
                    period_id INT AUTO_INCREMENT PRIMARY KEY,
                    academic_year VARCHAR(20) NOT NULL,
                    semester VARCHAR(30) NOT NULL,
                    is_current BOOLEAN NOT NULL DEFAULT FALSE,
                    UNIQUE (academic_year, semester)
                )
                """);
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Student (
                    student_no VARCHAR(30) PRIMARY KEY,
                    full_name VARCHAR(100) NOT NULL,
                    programme VARCHAR(100) NOT NULL,
                    year_of_study INT NOT NULL,
                    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
                )
                """);
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS CourseRegistration (
                    registration_id INT AUTO_INCREMENT PRIMARY KEY,
                    student_no VARCHAR(30) NOT NULL,
                    course_id INT NOT NULL,
                    period_id INT NOT NULL,
                    registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    UNIQUE (student_no, course_id, period_id),
                    FOREIGN KEY (student_no) REFERENCES Student(student_no)
                        ON DELETE CASCADE,
                    FOREIGN KEY (course_id) REFERENCES CourseUnit(course_id)
                        ON DELETE CASCADE,
                    FOREIGN KEY (period_id) REFERENCES AcademicPeriod(period_id)
                        ON DELETE CASCADE
                )
                """);
            if (!columnExists(connection, "UserAccount", "linked_student_no")) {
                statement.executeUpdate("ALTER TABLE UserAccount ADD COLUMN linked_student_no VARCHAR(30) NULL");
            }
            if (!columnExists(connection, "Student", "status")) {
                statement.executeUpdate("ALTER TABLE Student ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'");
            }
            statement.executeUpdate("""
                INSERT IGNORE INTO UserAccount (username, password, role)
                VALUES ('admin', 'admin123', 'ADMIN')
                """);
        }
    }

    private static boolean columnExists(Connection connection, String table, String column)
            throws SQLException {
        try (ResultSet columns = connection.getMetaData().getColumns(
                connection.getCatalog(), null, table, column)) {
            return columns.next();
        }
    }
}