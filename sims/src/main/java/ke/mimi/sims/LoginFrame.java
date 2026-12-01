package ke.mimi.sims;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Login window: authenticates a user and opens the dashboard for their assigned role. */
public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);

    public LoginFrame() {
        setTitle("SIMS - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(370, 210);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel description = new JLabel("Sign in to access your SIMS workspace.");
        panel.add(description);
        panel.add(new JLabel());
        JButton loginButton = new JButton("Login");

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(new JLabel());
        panel.add(loginButton);

        loginButton.addActionListener(event -> login());
        passwordField.addActionListener(event -> login());
        add(panel);
    }

    private void login() {
        String sql = """
                SELECT username, role, linked_student_no
                FROM UserAccount
                WHERE username = ? AND password = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, usernameField.getText().trim());
            statement.setString(2, new String(passwordField.getPassword()));

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    String username = result.getString("username");
                    String role = result.getString("role");
                    String studentNo = result.getString("linked_student_no");
                    new DashboardFrame(username, role, studentNo).setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid username or password.");
                }
            }
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(this, "Login failed:\n" + exception.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}