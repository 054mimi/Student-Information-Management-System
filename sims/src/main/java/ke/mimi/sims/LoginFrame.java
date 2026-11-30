package ke.mimi.sims;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);

    public LoginFrame() {
        setTitle("SIMS - Administrator Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(350, 200);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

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
                SELECT username
                FROM UserAccount
                WHERE username = ? AND password = ? AND role = 'ADMIN'
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, usernameField.getText().trim());
            statement.setString(2, new String(passwordField.getPassword()));

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    new DashboardFrame().setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(
                            this,
                            "Invalid administrator username or password."
                    );
                }
            }

        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Login failed:\n" + exception.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
