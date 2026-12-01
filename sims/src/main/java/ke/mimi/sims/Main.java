package ke.mimi.sims;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {
        try {
            DBConnection.initializeDatabase();
            SchemaMigration.apply();

            SwingUtilities.invokeLater(() -> {
                new LoginFrame().setVisible(true);
            });

        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(
                    null,
                    "Database setup failed:\n" + exception.getMessage(),
                    "SIMS Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}