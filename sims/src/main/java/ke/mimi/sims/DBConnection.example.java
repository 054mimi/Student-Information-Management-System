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
                        role VARCHAR(20) NOT NULL
                    )
                    """);

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS Student (
                        student_no VARCHAR(30) PRIMARY KEY,
                        full_name VARCHAR(100) NOT NULL,
                        programme VARCHAR(100) NOT NULL,
                        year_of_study INT NOT NULL
                    )
                    """);

            statement.executeUpdate("""
                    INSERT IGNORE INTO UserAccount (username, password, role)
                    VALUES ('admin', 'admin123', 'ADMIN')
                    """);
        }
    }
}
