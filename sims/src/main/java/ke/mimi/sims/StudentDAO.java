package ke.mimi.sims;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public void addStudent(Student student) throws SQLException {
        String sql = """
                INSERT INTO Student (student_no, full_name, programme, year_of_study, status)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, student.getStudentNo());
            statement.setString(2, student.getFullName());
            statement.setString(3, student.getProgramme());
            statement.setInt(4, student.getYearOfStudy());
            statement.setString(5, student.getStatus());
            statement.executeUpdate();
        }
    }

    public List<Student> getStudents(String search) throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = """
                SELECT student_no, full_name, programme, year_of_study, status
                FROM Student
                WHERE student_no LIKE ? OR full_name LIKE ?
                ORDER BY full_name
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String value = "%" + search + "%";
            statement.setString(1, value);
            statement.setString(2, value);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    students.add(new Student(result.getString("student_no"),
                            result.getString("full_name"), result.getString("programme"),
                            result.getInt("year_of_study"), result.getString("status")));
                }
            }
        }
        return students;
    }

    public void updateStudent(Student student) throws SQLException {
        String sql = """
                UPDATE Student
                SET full_name = ?, programme = ?, year_of_study = ?, status = ?
                WHERE student_no = ?
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, student.getFullName());
            statement.setString(2, student.getProgramme());
            statement.setInt(3, student.getYearOfStudy());
            statement.setString(4, student.getStatus());
            statement.setString(5, student.getStudentNo());
            statement.executeUpdate();
        }
    }

    public void deleteStudent(String studentNo) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM Student WHERE student_no = ?")) {
            statement.setString(1, studentNo);
            statement.executeUpdate();
        }
    }
}