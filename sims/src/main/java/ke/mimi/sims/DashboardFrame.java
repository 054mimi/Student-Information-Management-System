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

    /** Academic setup screen for departments, programmes, degree courses, units, and periods. */
    private JPanel academicPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        JLabel title = new JLabel("Academic Structure");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        JLabel description = new JLabel("Maintain the academic hierarchy used by student records and course registration.");
        JPanel heading = new JPanel(new GridLayout(0, 1, 4, 4));
        heading.add(title); heading.add(description);
        JPanel actions = new JPanel(new GridLayout(0, 2, 10, 10));
        actions.setBorder(BorderFactory.createTitledBorder("Manage Academic Details"));
        JButton department = new JButton("Add Department");
        JButton programme = new JButton("Add Programme");
        JButton course = new JButton("Add Degree / Course");
        JButton unit = new JButton("Add Course Unit");
        JButton period = new JButton("Add Academic Year / Semester");
        department.addActionListener(e -> addAcademic("Department", "department_name", "Department name"));
        programme.addActionListener(e -> addAcademic("Programme", "programme_name", "Programme name"));
        course.addActionListener(e -> addCourse());
        unit.addActionListener(e -> addCourseUnit());
        period.addActionListener(e -> addPeriod());
        actions.add(department); actions.add(programme); actions.add(course); actions.add(unit); actions.add(period);
        panel.add(heading, BorderLayout.NORTH);
        panel.add(actions, BorderLayout.CENTER);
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

    /** Saves a degree/course of study and associates it with a programme. */
    private void addCourse() {
        JTextField code = new JTextField(), name = new JTextField();
        JComboBox<String> programme = new JComboBox<>();
        try (Connection c = DBConnection.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT programme_id,programme_name FROM Programme ORDER BY programme_name")) {
            while (rs.next()) programme.addItem(rs.getInt(1) + " — " + rs.getString(2));
        } catch (SQLException ex) { error("Could not load programmes", ex); return; }
        if (programme.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "Add a programme before adding a course.");
            return;
        }
        Object[] fields = {"Course code:", code, "Course / degree name:", name, "Programme:", programme};
        if (JOptionPane.showConfirmDialog(this, fields, "Add Degree / Course",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        if (code.getText().isBlank() || name.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Course code and name are required."); return;
        }
        try (Connection c = DBConnection.getConnection();
             PreparedStatement p = c.prepareStatement("INSERT INTO Course(course_code,course_name,programme_id) VALUES(?,?,?)")) {
            p.setString(1, code.getText().trim()); p.setString(2, name.getText().trim());
            p.setInt(3, Integer.parseInt(programme.getSelectedItem().toString().split(" — ", 2)[0]));
            p.executeUpdate();
            JOptionPane.showMessageDialog(this, "Course saved.");
        } catch (SQLException ex) { error("Could not save course", ex); }
    }

    /** Saves an individual taught unit and links it to its degree/course and programme. */
    private void addCourseUnit() {
        JTextField code = new JTextField(), name = new JTextField();
        JComboBox<String> course = new JComboBox<>();
        try (Connection c = DBConnection.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT c.course_id,c.course_name,p.programme_id,p.programme_name FROM Course c JOIN Programme p ON p.programme_id=c.programme_id ORDER BY c.course_name")) {
            while (rs.next()) course.addItem(rs.getInt(1) + " — " + rs.getString(2)
                    + " [Programme: " + rs.getString(4) + "]");
        } catch (SQLException ex) { error("Could not load courses", ex); return; }
        if (course.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "Add a degree/course before adding course units.");
            return;
        }
        Object[] fields = {"Unit code:", code, "Unit name:", name, "Degree / course:", course};
        if (JOptionPane.showConfirmDialog(this, fields, "Add Course Unit",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        if (code.getText().isBlank() || name.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Unit code and name are required."); return;
        }
        int courseId = Integer.parseInt(course.getSelectedItem().toString().split(" — ", 2)[0]);
        try (Connection c = DBConnection.getConnection();
             PreparedStatement p = c.prepareStatement(
                     "INSERT INTO CourseUnit(course_code,course_name,programme_id,degree_course_id) SELECT ?,?,programme_id,course_id FROM Course WHERE course_id=?")) {
            p.setString(1, code.getText().trim()); p.setString(2, name.getText().trim()); p.setInt(3, courseId);
            p.executeUpdate();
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

    /**
     * Builds the course-registration workspace. Students see only their own registrations;
     * staff can initiate registrations for any eligible student.
     */
    private JPanel courseRegistrationPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel heading = new JPanel(new BorderLayout(4, 4));
        JLabel title = new JLabel("Course Registration");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        JLabel description = new JLabel("Choose a course unit and academic period to register. Your saved registrations appear below.");
        heading.add(title, BorderLayout.NORTH);
        heading.add(description, BorderLayout.SOUTH);

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Course Code", "Course Unit", "Academic Year", "Semester", "Registered On"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable registrations = new JTable(model);
        JButton register = new JButton("Register for a Course");
        JButton refresh = new JButton("Refresh");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(refresh);
        actions.add(register);
        panel.add(heading, BorderLayout.NORTH);
        panel.add(new JScrollPane(registrations), BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);

        Runnable load = () -> {
            model.setRowCount(0);
            String sql = """
                    SELECT c.course_code, c.course_name, p.academic_year, p.semester,
                           DATE_FORMAT(r.registered_at, '%Y-%m-%d')
                    FROM CourseRegistration r
                    JOIN CourseUnit c ON c.course_id = r.course_id
                    JOIN AcademicPeriod p ON p.period_id = r.period_id
                    WHERE r.student_no = ?
                    ORDER BY p.academic_year DESC, p.semester, c.course_code
                    """;
            try (Connection c = DBConnection.getConnection();
                 PreparedStatement q = c.prepareStatement(sql)) {
                q.setString(1, "STUDENT".equals(role) ? linkedStudentNo : "");
                if (!"STUDENT".equals(role)) {
                    q.close();
                    try (Statement st = c.createStatement();
                         ResultSet rs = st.executeQuery("""
                                 SELECT c.course_code, c.course_name, p.academic_year, p.semester,
                                        DATE_FORMAT(r.registered_at, '%Y-%m-%d')
                                 FROM CourseRegistration r
                                 JOIN CourseUnit c ON c.course_id = r.course_id
                                 JOIN AcademicPeriod p ON p.period_id = r.period_id
                                 ORDER BY p.academic_year DESC, p.semester, c.course_code
                                 """)) {
                        while (rs.next()) model.addRow(new Object[]{rs.getString(1), rs.getString(2),
                                rs.getString(3), rs.getString(4), rs.getString(5)});
                    }
                } else {
                    try (ResultSet rs = q.executeQuery()) {
                        while (rs.next()) model.addRow(new Object[]{rs.getString(1), rs.getString(2),
                                rs.getString(3), rs.getString(4), rs.getString(5)});
                    }
                }
            } catch (SQLException ex) { error("Could not load course registrations", ex); }
        };
        refresh.addActionListener(e -> load.run());
        register.addActionListener(e -> { registerCourse(); load.run(); });
        load.run();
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
            if (linkedStudentNo == null || linkedStudentNo.isBlank()) {
                JOptionPane.showMessageDialog(this, "Your account is not linked to a student record.");
                return;
            }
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

    /** Displays the signed-in student's own record in a readable profile layout. */
    private JPanel studentSelfPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        JLabel heading = new JLabel("My Student Record");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 20f));
        JLabel description = new JLabel("This page shows the student information linked to your login.");
        JPanel header = new JPanel(new GridLayout(0, 1, 4, 4));
        header.add(heading);
        header.add(description);

        JPanel details = new JPanel(new GridLayout(0, 2, 12, 14));
        details.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Personal and Academic Details"),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        String[] labels = {"Student Number", "Full Name", "Programme", "Year of Study", "Status"};
        JLabel[] values = new JLabel[labels.length];
        for (int i = 0; i < labels.length; i++) {
            JLabel key = new JLabel(labels[i] + ":");
            key.setFont(key.getFont().deriveFont(Font.BOLD));
            values[i] = new JLabel("Loading…");
            details.add(key);
            details.add(values[i]);
        }
        panel.add(header, BorderLayout.NORTH);
        panel.add(details, BorderLayout.CENTER);

        try (Connection c = DBConnection.getConnection();
             PreparedStatement p = c.prepareStatement(
                     "SELECT student_no,full_name,programme,year_of_study,status FROM Student WHERE student_no=?")) {
            p.setString(1, linkedStudentNo);
            try (ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    values[0].setText(r.getString(1));
                    values[1].setText(r.getString(2));
                    values[2].setText(r.getString(3));
                    values[3].setText(Integer.toString(r.getInt(4)));
                    values[4].setText(r.getString(5));
                } else {
                    values[0].setText("No linked student record");
                    for (int i = 1; i < values.length; i++) values[i].setText("—");
                }
            }
        } catch (SQLException ex) {
            values[0].setText("Unable to load record");
            for (int i = 1; i < values.length; i++) values[i].setText("—");
            JOptionPane.showMessageDialog(this, "Could not load student record:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        return panel;
    }
}