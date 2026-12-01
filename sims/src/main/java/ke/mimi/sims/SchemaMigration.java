package ke.mimi.sims;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

/** Adds SIMS role and academic tables to an existing local database without dropping records. */
public final class SchemaMigration {
    private SchemaMigration() {}

    public static void apply() throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement()) {
            if (!columnExists(connection, "UserAccount", "linked_student_no")) {
                statement.executeUpdate("ALTER TABLE UserAccount ADD COLUMN linked_student_no VARCHAR(30) NULL");
            }
            if (!columnExists(connection, "Student", "status")) {
                statement.executeUpdate("ALTER TABLE Student ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'");
            }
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
                    FOREIGN KEY (department_id) REFERENCES Department(department_id) ON DELETE SET NULL
                )
                """);
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS CourseUnit (
                    course_id INT AUTO_INCREMENT PRIMARY KEY,
                    course_code VARCHAR(20) NOT NULL UNIQUE,
                    course_name VARCHAR(120) NOT NULL,
                    programme_id INT NULL,
                    FOREIGN KEY (programme_id) REFERENCES Programme(programme_id) ON DELETE SET NULL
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
                CREATE TABLE IF NOT EXISTS CourseRegistration (
                    registration_id INT AUTO_INCREMENT PRIMARY KEY,
                    student_no VARCHAR(30) NOT NULL,
                    course_id INT NOT NULL,
                    period_id INT NOT NULL,
                    registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    UNIQUE (student_no, course_id, period_id),
                    FOREIGN KEY (student_no) REFERENCES Student(student_no) ON DELETE CASCADE,
                    FOREIGN KEY (course_id) REFERENCES CourseUnit(course_id) ON DELETE CASCADE,
                    FOREIGN KEY (period_id) REFERENCES AcademicPeriod(period_id) ON DELETE CASCADE
                )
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