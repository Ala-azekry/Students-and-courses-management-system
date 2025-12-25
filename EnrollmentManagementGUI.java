package stdmanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public class EnrollmentManagementGUI {
    private Connection connection;
    private JTable tableView;
    private DefaultTableModel tableModel;
    private JComboBox<Student> studentComboBox;
    private JComboBox<Course> courseComboBox;
    private JTextField enrollmentDateField;
    private JTextField enrollmentIdField;
    private DefaultComboBoxModel<Student> studentComboModel;
    private DefaultComboBoxModel<Course> courseComboModel;

    public EnrollmentManagementGUI(Connection connection) {
        this.connection = connection;
        this.studentComboModel = new DefaultComboBoxModel<>();
        this.courseComboModel = new DefaultComboBoxModel<>();
    }

    public JPanel getContent() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Enrollment ID:"), gbc);
        enrollmentIdField = new JTextField(15);
        enrollmentIdField.setEditable(false);
        gbc.gridx = 1;
        formPanel.add(enrollmentIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Student:"), gbc);
        studentComboBox = new JComboBox<>(studentComboModel);
        studentComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Student) {
                    setText(((Student) value).getFullName() + " (ID: " + ((Student) value).getId() + ")");
                }
                return this;
            }
        });
        gbc.gridx = 1;
        formPanel.add(studentComboBox, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Course:"), gbc);
        courseComboBox = new JComboBox<>(courseComboModel);
        courseComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Course) {
                    setText(((Course) value).getName() + " (ID: " + ((Course) value).getCourseId() + ")");
                }
                return this;
            }
        });
        gbc.gridx = 1;
        formPanel.add(courseComboBox, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Enrollment Date (YYYY-MM-DD):"), gbc);
        enrollmentDateField = new JTextField(15);
        enrollmentDateField.setText(new Date(System.currentTimeMillis()).toString());
        gbc.gridx = 1;
        formPanel.add(enrollmentDateField, gbc);

        loadStudents();
        loadCourses();

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(new JButton("Add") {{ addActionListener(e -> addEnrollment()); }});
        buttonPanel.add(new JButton("Update") {{ addActionListener(e -> updateEnrollment()); }});
        buttonPanel.add(new JButton("Delete") {{ addActionListener(e -> deleteEnrollment()); }});
        buttonPanel.add(new JButton("Clear") {{ addActionListener(e -> clearForm()); }});
        buttonPanel.add(new JButton("Refresh") {{ addActionListener(e -> refreshTable()); }});

        String[] columnNames = {"Enrollment ID", "Student", "Course", "Credits", "Date"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tableView = new JTable(tableModel);
        tableView.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableView.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tableView.getSelectedRow() >= 0) {
                fillForm(tableView.getSelectedRow());
            }
        });

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.CENTER);

        root.add(topPanel, BorderLayout.NORTH);
        root.add(new JScrollPane(tableView), BorderLayout.CENTER);

        refreshTable();
        return root;
    }

    private void loadStudents() {
        try {
            StudentDAO dao = new StudentDAO(connection);
            List<Student> students = dao.selectAll();
            studentComboModel.removeAllElements();
            for (Student s : students) {
                studentComboModel.addElement(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadCourses() {
        try {
            CourseDAO dao = new CourseDAO(connection);
            List<Course> courses = dao.selectAll();
            courseComboModel.removeAllElements();
            for (Course c : courses) {
                courseComboModel.addElement(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void addEnrollment() {
        if (!validateInput()) return;
        try {
            EnrollmentDAO dao = new EnrollmentDAO(connection);
            int nextId = getNextId("Enrollment", "enrollment_id");
            Student student = (Student) studentComboBox.getSelectedItem();
            Course course = (Course) courseComboBox.getSelectedItem();
            Date date = Date.valueOf(enrollmentDateField.getText().trim());
            dao.insert(nextId, student.getId(), course.getCourseId(), date);
            JOptionPane.showMessageDialog(null, "Enrollment added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Failed to add enrollment: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateEnrollment() {
        if (enrollmentIdField.getText().trim().isEmpty() || !validateInput()) return;
        try {
            EnrollmentDAO dao = new EnrollmentDAO(connection);
            int id = Integer.parseInt(enrollmentIdField.getText().trim());
            Student student = (Student) studentComboBox.getSelectedItem();
            Course course = (Course) courseComboBox.getSelectedItem();
            Date date = Date.valueOf(enrollmentDateField.getText().trim());
            dao.update(id, student.getId(), course.getCourseId(), date);
            JOptionPane.showMessageDialog(null, "Enrollment updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Failed to update enrollment: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteEnrollment() {
        if (enrollmentIdField.getText().trim().isEmpty()) return;
        if (JOptionPane.showConfirmDialog(null, "Are you sure?", "Confirm Delete", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                EnrollmentDAO dao = new EnrollmentDAO(connection);
                dao.delete(Integer.parseInt(enrollmentIdField.getText().trim()));
                JOptionPane.showMessageDialog(null, "Enrollment deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                refreshTable();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Failed to delete enrollment: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void refreshTable() {
        try {
            EnrollmentDAO dao = new EnrollmentDAO(connection);
            List<Object[]> enrollments = dao.getEnrollmentsWithDetails();
            tableModel.setRowCount(0);
            for (Object[] row : enrollments) {
                tableModel.addRow(new Object[]{
                    row[0], // enrollment_id
                    row[2] + " " + row[3], // student name
                    row[5], // course name
                    row[6], // credits
                    row[7]  // date
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Failed to load enrollments: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fillForm(int row) {
        enrollmentIdField.setText(tableModel.getValueAt(row, 0).toString());
        String studentName = tableModel.getValueAt(row, 1).toString();
        String courseName = tableModel.getValueAt(row, 2).toString();
        enrollmentDateField.setText(tableModel.getValueAt(row, 4).toString());
        // Try to select in combos
        for (int i = 0; i < studentComboModel.getSize(); i++) {
            Student s = studentComboModel.getElementAt(i);
            if (studentName.contains(s.getFullName())) {
                studentComboBox.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < courseComboModel.getSize(); i++) {
            Course c = courseComboModel.getElementAt(i);
            if (courseName.contains(c.getName())) {
                courseComboBox.setSelectedIndex(i);
                break;
            }
        }
    }

    private void clearForm() {
        enrollmentIdField.setText("");
        studentComboBox.setSelectedIndex(-1);
        courseComboBox.setSelectedIndex(-1);
        enrollmentDateField.setText(new Date(System.currentTimeMillis()).toString());
        tableView.clearSelection();
    }

    private boolean validateInput() {
        if (studentComboBox.getSelectedItem() == null || courseComboBox.getSelectedItem() == null || 
            enrollmentDateField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "All fields are required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            Date.valueOf(enrollmentDateField.getText().trim());
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, "Date must be in YYYY-MM-DD format!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private int getNextId(String table, String column) throws SQLException {
        String sql = "SELECT ISNULL(MAX(" + column + "), 0) + 1 AS nextId FROM dbo." + table;
        try (var st = connection.createStatement(); var rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt("nextId") : 1;
        }
    }
}
