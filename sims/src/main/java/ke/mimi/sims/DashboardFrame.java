package ke.mimi.sims;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class DashboardFrame extends JFrame {

    private final StudentDAO studentDAO = new StudentDAO();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Student No.", "Full Name", "Programme", "Year"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable studentTable = new JTable(tableModel);
    private final JTextField searchField = new JTextField(15);

    public DashboardFrame() {
        setTitle("SIMS - Administrator Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(750, 450);
        setLocationRelativeTo(null);

        JButton addButton = new JButton("Add Student");
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");
        JButton deleteButton = new JButton("Delete Selected");
        JButton logoutButton = new JButton("Log Out");

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Search by number or name:"));
        topPanel.add(searchField);
        topPanel.add(searchButton);
        topPanel.add(showAllButton);
        topPanel.add(logoutButton);

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(addButton);
        bottomPanel.add(deleteButton);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(studentTable), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        addButton.addActionListener(event -> addStudent());
        searchButton.addActionListener(event -> loadStudents(searchField.getText().trim()));
        searchField.addActionListener(event -> loadStudents(searchField.getText().trim()));
        showAllButton.addActionListener(event -> {
            searchField.setText("");
            loadStudents("");
        });
        deleteButton.addActionListener(event -> deleteSelectedStudent());
        logoutButton.addActionListener(event -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        loadStudents("");
    }

    private void addStudent() {
        JTextField studentNoField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField programmeField = new JTextField();
        JTextField yearField = new JTextField();

        Object[] fields = {
                "Student Number:", studentNoField,
                "Full Name:", nameField,
                "Programme:", programmeField,
                "Year of Study (1-8):", yearField
        };

        int result = JOptionPane.showConfirmDialog(
                this, fields, "Add Student", JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String studentNo = studentNoField.getText().trim();
        String name = nameField.getText().trim();
        String programme = programmeField.getText().trim();

        if (studentNo.isEmpty() || name.isEmpty() || programme.isEmpty()
                || yearField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "All student fields are required.");
            return;
        }

        try {
            int year = Integer.parseInt(yearField.getText().trim());
            if (year < 1 || year > 8) {
                JOptionPane.showMessageDialog(this, "Year of study must be between 1 and 8.");
                return;
            }

            studentDAO.addStudent(new Student(studentNo, name, programme, year));
            loadStudents("");
            JOptionPane.showMessageDialog(this, "Student added successfully.");

        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(this, "Year of study must be a number.");
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(
                    this, "Could not add student:\n" + exception.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void loadStudents(String search) {
        try {
            tableModel.setRowCount(0);

            List<Student> students = studentDAO.getStudents(search);

            for (Student student : students) {
                tableModel.addRow(new Object[]{
                        student.getStudentNo(),
                        student.getFullName(),
                        student.getProgramme(),
                        student.getYearOfStudy()
                });
            }

            if (students.isEmpty()) {
                String message = search.isEmpty()
                        ? "No student records found. Add a student to get started."
                        : "No students matched your search.";
                setTitle("SIMS - Administrator Dashboard");
                // Keep the table empty and provide a clear status to the user.
                if (!search.isEmpty()) {
                    JOptionPane.showMessageDialog(this, message, "Search Results",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            }

        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(
                    this, "Could not load students:\n" + exception.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void deleteSelectedStudent() {
        int selectedRow = studentTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a student first.");
            return;
        }

        String studentNo = tableModel.getValueAt(selectedRow, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete student " + studentNo + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            studentDAO.deleteStudent(studentNo);
            loadStudents(searchField.getText().trim());
            JOptionPane.showMessageDialog(this, "Student deleted successfully.");
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(
                    this, "Could not delete student:\n" + exception.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
