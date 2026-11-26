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
    );

    private final JTable studentTable = new JTable(tableModel);
    private final JTextField searchField = new JTextField(15);

    public DashboardFrame() {
        setTitle("SIMS - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(750, 450);
        setLocationRelativeTo(null);

        JButton addButton = new JButton("Add Student");
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");
        JButton deleteButton = new JButton("Delete Selected");

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Search by number or name:"));
        topPanel.add(searchField);
        topPanel.add(searchButton);
        topPanel.add(showAllButton);

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(addButton);
        bottomPanel.add(deleteButton);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(studentTable), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        addButton.addActionListener(event -> addStudent());
        searchButton.addActionListener(event -> loadStudents(searchField.getText().trim()));
        showAllButton.addActionListener(event -> {
            searchField.setText("");
            loadStudents("");
        });
        deleteButton.addActionListener(event -> deleteSelectedStudent());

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
                "Year of Study:", yearField
        };

        int result = JOptionPane.showConfirmDialog(
                this, fields, "Add Student", JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String studentNo = studentNoField.getText().trim();
            String name = nameField.getText().trim();
            String programme = programmeField.getText().trim();
            int year = Integer.parseInt(yearField.getText().trim());

            if (studentNo.isEmpty() || name.isEmpty() || programme.isEmpty()
                    || year < 1 || year > 8) {
                JOptionPane.showMessageDialog(this, "Enter valid student details.");
                return;
            }

            studentDAO.addStudent(new Student(studentNo, name, programme, year));
            loadStudents("");

        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(this, "Year must be a number.");
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(
                    this, "Could not add student:\n" + exception.getMessage()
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

        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(
                    this, "Could not load students:\n" + exception.getMessage()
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
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(
                    this, "Could not delete student:\n" + exception.getMessage()
            );
        }
    }
}