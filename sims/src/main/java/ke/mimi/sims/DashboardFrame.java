package ke.mimi.sims;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.List;

public class DashboardFrame extends JFrame {
    private final String username;
    private final String role;
    private final String linkedStudentNo;
    private final StudentDAO studentDAO = new StudentDAO();
    private final DefaultTableModel studentsModel = new DefaultTableModel(
            new String[]{"Student No.", "Full Name", "Programme", "Year", "Status"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable studentsTable = new JTable(studentsModel);
    private final JTextField searchField = new JTextField(15);

    public DashboardFrame(String username, String role, String linkedStudentNo) {
        this.username = username;
        this.role = role == null ? "" : role.toUpperCase();
        this.linkedStudentNo = linkedStudentNo;
        setTitle("SIMS - " + this.role.replace('_', ' ') + " Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        if ("STUDENT".equals(this.role)) {
            tabs.addTab("My Record", studentSelfPanel());
            tabs.addTab("Course Registration", courseRegistrationPanel());
        } else {
            tabs.addTab("Student Records", studentManagementPanel());
            if ("ADMIN".equals(this.role)) {
                tabs.addTab("User Accounts", userAccountsPanel());
                tabs.addTab("Academic Setup", academicPanel());
                tabs.addTab("Reports", reportsPanel());
            }
            tabs.addTab("Course Registration", courseRegistrationPanel());
        }
        JButton logout = new JButton("Log Out");
        logout.addActionListener(e -> { new LoginFrame().setVisible(true); dispose(); });
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(new JLabel("Signed in: " + username + " (" + this.role + ")"));
        bottom.add(logout);
        add(tabs, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private JPanel studentManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel top = new JPanel();
        JButton search = new JButton("Search");
        JButton all = new JButton("Show All");
        JButton add = new JButton("Register Student");
        JButton edit = new JButton("Update Selected");
        JButton status = new JButton("Change Status");
        JButton delete = new JButton("Delete Selected");
        top.add(new JLabel("Search number/name:")); top.add(searchField);
        top.add(search); top.add(all); top.add(add); top.add(edit); top.add(status); top.add(delete);
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(studentsTable), BorderLayout.CENTER);
        search.addActionListener(e -> loadStudents(searchField.getText().trim()));
        searchField.addActionListener(e -> loadStudents(searchField.getText().trim()));
        all.addActionListener(e -> { searchField.setText(""); loadStudents(""); });
        add.addActionListener(e -> addStudent());
        edit.addActionListener(e -> updateStudent());
        status.addActionListener(e -> changeStatus());
        delete.addActionListener(e -> deleteStudent());
        loadStudents("");
        return panel;
    }

    private void loadStudents(String search) {
        try {
            studentsModel.setRowCount(0);
            for (Student s : studentDAO.getStudents(search))
                studentsModel.addRow(new Object[]{s.getStudentNo(), s.getFullName(),
                        s.getProgramme(), s.getYearOfStudy(), s.getStatus()});
        } catch (SQLException ex) { error("Could not load students", ex); }
    }

    private void addStudent() {
        JTextField no = new JTextField(), name = new JTextField(), programme = new JTextField();
        JSpinner year = new JSpinner(new SpinnerNumberModel(1, 1, 8, 1));
        Object[] fields = {"Student number:", no, "Full name:", name, "Programme:", programme,
                "Year of study:", year};
        if (JOptionPane.showConfirmDialog(this, fields, "Register Student",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        if (no.getText().isBlank() || name.getText().isBlank() || programme.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "All fields are required."); return;
        }
        try {
            studentDAO.addStudent(new Student(no.getText().trim(), name.getText().trim(),
                    programme.getText().trim(), (Integer) year.getValue()));
            loadStudents("");
            JOptionPane.showMessageDialog(this, "Student registered.");
        } catch (SQLException ex) { error("Could not register student (student number may already exist)", ex); }
    }

    private String selectedStudentNo() {
        int row = studentsTable.getSelectedRow();
        return row < 0 ? null : studentsModel.getValueAt(studentsTable.convertRowIndexToModel(row), 0).toString();
    }

    private void updateStudent() {
        String no = selectedStudentNo();
        if (no == null) { JOptionPane.showMessageDialog(this, "Select a student first."); return; }
        int row = studentsTable.convertRowIndexToModel(studentsTable.getSelectedRow());
        JTextField name = new JTextField(studentsModel.getValueAt(row, 1).toString());
        JTextField programme = new JTextField(studentsModel.getValueAt(row, 2).toString());
        JSpinner year = new JSpinner(new SpinnerNumberModel(
                Integer.parseInt(studentsModel.getValueAt(row, 3).toString()), 1, 8, 1));
        Object[] fields = {"Full name:", name, "Programme:", programme, "Year:", year};
        if (JOptionPane.showConfirmDialog(this, fields, "Update Student",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            studentDAO.updateStudent(new Student(no, name.getText().trim(), programme.getText().trim(),
                    (Integer) year.getValue(), studentsModel.getValueAt(row, 4).toString()));
            loadStudents(searchField.getText().trim());
        } catch (SQLException ex) { error("Could not update student", ex); }
    }

    private void changeStatus() {
        String no = selectedStudentNo();
        if (no == null) { JOptionPane.showMessageDialog(this, "Select a student first."); return; }
        String[] statuses = {"ACTIVE", "SUSPENDED", "GRADUATED", "WITHDRAWN"};
        String selected = (String) JOptionPane.showInputDialog(this, "Select status:", "Student Status",
                JOptionPane.QUESTION_MESSAGE, null, statuses, statuses[0]);
        if (selected == null) return;
        int row = studentsTable.convertRowIndexToModel(studentsTable.getSelectedRow());
        try {
            studentDAO.updateStudent(new Student(no, studentsModel.getValueAt(row, 1).toString(),
                    studentsModel.getValueAt(row, 2).toString(),
                    Integer.parseInt(studentsModel.getValueAt(row, 3).toString()), selected));
            loadStudents(searchField.getText().trim());
        } catch (SQLException ex) { error("Could not update status", ex); }
    }

    private void deleteStudent() {
        String no = selectedStudentNo();
        if (no == null) { JOptionPane.showMessageDialog(this, "Select a student first."); return; }
        if (JOptionPane.showConfirmDialog(this, "Delete student " + no + "?",
                "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { studentDAO.deleteStudent(no); loadStudents(""); }
        catch (SQLException ex) { error("Could not delete student", ex); }
    }

    private JPanel userAccountsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTextArea info = new JTextArea("Create administrator, registration officer, or student login accounts.\n"
                + "Student accounts must be linked to an existing student number.");
        info.setEditable(false);
        JButton create = new JButton("Create Account");
        create.addActionListener(e -> createAccount());
        panel.add(info, BorderLayout.CENTER); panel.add(create, BorderLayout.SOUTH);
        return panel;
    }

    private void createAccount() {
        JTextField user = new JTextField(), password = new JTextField(), studentNo = new JTextField();
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"ADMIN", "REGISTRATION_OFFICER", "STUDENT"});
        Object[] fields = {"Username:", user, "Password:", password, "Role:", roleBox,
                "Linked student number (student role):", studentNo};
        if (JOptionPane.showConfirmDialog(this, fields, "Create Account",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        if (user.getText().isBlank() || password.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Username and password are required."); return;
        }
        try (Connection c = DBConnection.getConnection();
             PreparedStatement p = c.prepareStatement(
                     "INSERT INTO UserAccount(username,password,role,linked_student_no) VALUES(?,?,?,?)")) {
            p.setString(1, user.getText().trim()); p.setString(2, password.getText());
            p.setString(3, roleBox.getSelectedItem().toString());
            p.setString(4, "STUDENT".equals(roleBox.getSelectedItem()) ? studentNo.getText().trim() : null);
            p.executeUpdate();
            JOptionPane.showMessageDialog(this, "Account created.");
        } catch (SQLException ex) { error("Could not create account", ex); }
    }

    private JPanel academicPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.add(new JLabel("Maintain departments, programmes, course units, and academic periods."));
        JButton department = new JButton("Add Department");
        JButton programme = new JButton("Add Programme");
        JButton course = new JButton("Add Course Unit");
        JButton period = new JButton("Add Academic Year / Semester");
        department.addActionListener(e -> addAcademic("Department", "department_name", "Department name"));
        programme.addActionListener(e -> addAcademic("Programme", "programme_name", "Programme name"));
        course.addActionListener(e -> addCourse());
        period.addActionListener(e -> addPeriod());
        panel.add(department); panel.add(programme); panel.add(course); panel.add(period);
        return panel;
    }

    private void addAcademic(String table, String column, String prompt) {
        String value = JOptionPane.showInputDialog(this, prompt + ":");
        if (value == null || value.isBlank()) return;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement p = c.prepareStatement("INSERT INTO " + table + "(" + column + ") VALUES(?)")) {
            p.setString(1, value.trim()); p.executeUpdate();
            JOptionPane.showMessageDialog(this, "Saved.");
        } catch (SQLException ex) { error("Could not save academic item", ex); }
    }

    private void addCourse() {
        JTextField code = new JTextField(), name = new JTextField();
        Object[] fields = {"Course code:", code, "Course name:", name};
        if (JOptionPane.showConfirmDialog(this, fields, "Add Course Unit",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement p = c.prepareStatement("INSERT INTO CourseUnit(course_code,course_name) VALUES(?,?)")) {
            p.setString(1, code.getText().trim()); p.setString(2, name.getText().trim()); p.executeUpdate();
            JOptionPane.showMessageDialog(this, "Course unit saved.");
        } catch (SQLException ex) { error("Could not save course unit", ex); }
    }

    private void addPeriod() {
        JTextField year = new JTextField(), semester = new JTextField();
        Object[] fields = {"Academic year (e.g. 2026/2027):", year, "Semester:", semester};
        if (JOptionPane.showConfirmDialog(this, fields, "Add Academic Period",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement p = c.prepareStatement("INSERT INTO AcademicPeriod(academic_year,semester) VALUES(?,?)")) {
            p.setString(1, year.getText().trim()); p.setString(2, semester.getText().trim()); p.executeUpdate();
            JOptionPane.showMessageDialog(this, "Academic period saved.");
        } catch (SQLException ex) { error("Could not save academic period", ex); }
    }

    private JPanel courseRegistrationPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JTextArea instructions = new JTextArea("Course registration records connect a student, course unit, and academic period.\n"
                + "Use the form to enter their existing database IDs.");
        instructions.setEditable(false);
        JButton register = new JButton("Register Student for Course");
        register.addActionListener(e -> registerCourse());
        panel.add(instructions, BorderLayout.CENTER); panel.add(register, BorderLayout.SOUTH);
        return panel;
    }

    private void registerCourse() {
        JComboBox<String> student = new JComboBox<>();
        JComboBox<String> course = new JComboBox<>();
        JComboBox<String> period = new JComboBox<>();
        try (Connection c = DBConnection.getConnection(); Statement s = c.createStatement()) {
            try (ResultSet r = s.executeQuery("SELECT student_no,full_name FROM Student WHERE status='ACTIVE' ORDER BY full_name")) {
                while (r.next()) student.addItem(r.getString(1) + " — " + r.getString(2));
            }
            try (ResultSet r = s.executeQuery("SELECT course_id,course_code,course_name FROM CourseUnit ORDER BY course_code")) {
                while (r.next()) course.addItem(r.getInt(1) + " — " + r.getString(2) + " " + r.getString(3));
            }
            try (ResultSet r = s.executeQuery("SELECT period_id,academic_year,semester FROM AcademicPeriod ORDER BY academic_year DESC,semester")) {
                while (r.next()) period.addItem(r.getInt(1) + " — " + r.getString(2) + " " + r.getString(3));
            }
        } catch (SQLException ex) { error("Could not load registration choices", ex); return; }

        if ("STUDENT".equals(role)) {
            boolean found = false;
            for (int i = 0; i < student.getItemCount(); i++) {
                if (student.getItemAt(i).startsWith(linkedStudentNo + " — ")) {
                    student.setSelectedIndex(i); found = true; break;
                }
            }
            student.setEnabled(false);
            if (!found) {
                JOptionPane.showMessageDialog(this, "Your account is not linked to an active student record.");
                return;
            }
        }
        if (student.getItemCount() == 0 || course.getItemCount() == 0 || period.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "Add an active student, course unit, and academic period before registering.");
            return;
        }
        Object[] fields = {"Student:", student, "Course unit:", course, "Academic period:", period};
        if (JOptionPane.showConfirmDialog(this, fields, "Course Registration",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement p = c.prepareStatement(
                     "INSERT INTO CourseRegistration(student_no,course_id,period_id) VALUES(?,?,?)")) {
            p.setString(1, student.getSelectedItem().toString().split(" — ", 2)[0]);
            p.setInt(2, Integer.parseInt(course.getSelectedItem().toString().split(" — ", 2)[0]));
            p.setInt(3, Integer.parseInt(period.getSelectedItem().toString().split(" — ", 2)[0]));
            p.executeUpdate();
            JOptionPane.showMessageDialog(this, "Course registered.");
        } catch (SQLException ex) { error("Could not register course (it may already be registered)", ex); }
    }

    private JPanel reportsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTextArea output = new JTextArea(); output.setEditable(false);
        JButton refresh = new JButton("Generate Student Summary");
        refresh.addActionListener(e -> {
            try (Connection c = DBConnection.getConnection();
                 Statement s = c.createStatement();
                 ResultSet r = s.executeQuery("SELECT programme,status,COUNT(*) total FROM Student GROUP BY programme,status ORDER BY programme,status")) {
                StringBuilder text = new StringBuilder("Student totals by programme and status\n\n");
                while (r.next()) text.append(r.getString(1)).append(" | ").append(r.getString(2))
                        .append(" | ").append(r.getInt(3)).append("\n");
                output.setText(text.toString());
            } catch (SQLException ex) { error("Could not generate report", ex); }
        });
        panel.add(refresh, BorderLayout.NORTH); panel.add(new JScrollPane(output), BorderLayout.CENTER);
        return panel;
    }

    private void error(String message, Exception ex) {
        JOptionPane.showMessageDialog(this, message + ":\n" + ex.getMessage(),
                "SIMS Error", JOptionPane.ERROR_MESSAGE);
    }

    private JPanel studentSelfPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTextArea area = new JTextArea(); area.setEditable(false);
        try (Connection c = DBConnection.getConnection();
             PreparedStatement p = c.prepareStatement(
                     "SELECT student_no,full_name,programme,year_of_study,status FROM Student WHERE student_no=?")) {
            p.setString(1, linkedStudentNo);
            try (ResultSet r = p.executeQuery()) {
                if (r.next()) area.setText("Student Number: " + r.getString(1) + "\nName: " + r.getString(2)
                        + "\nProgramme: " + r.getString(3) + "\nYear: " + r.getInt(4) + "\nStatus: " + r.getString(5));
                else area.setText("No student record is linked to this account.");
            }
        } catch (SQLException ex) { area.setText("Could not load student record: " + ex.getMessage()); }
        panel.add(area, BorderLayout.CENTER); return panel;
    }
}