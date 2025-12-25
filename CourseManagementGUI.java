package stdmanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class CourseManagementGUI {
    private Connection connection;
    private JTable tableView;
    private DefaultTableModel tableModel;
    private JTextField idField, nameField, creditsField;
    private JComboBox<Teacher> teacherComboBox;
    private DefaultComboBoxModel<Teacher> teacherComboModel;

    public CourseManagementGUI(Connection connection) {
        this.connection = connection;
        this.teacherComboModel = new DefaultComboBoxModel<>();
    }

    public JPanel getContent() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("ID:"), gbc);
        idField = new JTextField(15);
        idField.setEditable(false);
        gbc.gridx = 1;
        formPanel.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Course Name:"), gbc);
        nameField = new JTextField(15);
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Credits:"), gbc);
        creditsField = new JTextField(15);
        gbc.gridx = 1;
        formPanel.add(creditsField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Teacher:"), gbc);
        teacherComboBox = new JComboBox<>(teacherComboModel);
        teacherComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Teacher) {
                    setText(((Teacher) value).getFullName());
                }
                return this;
            }
        });
        gbc.gridx = 1;
        formPanel.add(teacherComboBox, gbc);

        loadTeachers();

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(new JButton("Add") {{ addActionListener(e -> addCourse()); }});
        buttonPanel.add(new JButton("Update") {{ addActionListener(e -> updateCourse()); }});
        buttonPanel.add(new JButton("Delete") {{ addActionListener(e -> deleteCourse()); }});
        buttonPanel.add(new JButton("Clear") {{ addActionListener(e -> clearForm()); }});
        buttonPanel.add(new JButton("Refresh") {{ addActionListener(e -> refreshTable()); }});

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField searchField = new JTextField(20);
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(new JButton("Search") {{ 
            addActionListener(e -> {
                String keyword = searchField.getText().trim();
                if (!keyword.isEmpty()) searchCourses(keyword);
                else refreshTable();
            });
        }});

        String[] columnNames = {"ID", "Name", "Credits"};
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
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        root.add(topPanel, BorderLayout.NORTH);
        root.add(new JScrollPane(tableView), BorderLayout.CENTER);

        refreshTable();
        return root;
    }

    private void loadTeachers() {
        try {
            TeacherDAO dao = new TeacherDAO(connection);
            List<Teacher> teachers = dao.selectAll();
            teacherComboModel.removeAllElements();
            for (Teacher t : teachers) {
                teacherComboModel.addElement(t);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void addCourse() {
        if (!validateInput()) return;
        try {
            CourseDAO dao = new CourseDAO(connection);
            int nextId = getNextId("Courses", "course_id");
            int credits = Integer.parseInt(creditsField.getText().trim());
            Integer teacherId = teacherComboBox.getSelectedItem() != null ? 
                ((Teacher) teacherComboBox.getSelectedItem()).getId() : null;
            if (credits < 1 || credits > 6) {
                JOptionPane.showMessageDialog(null, "Credits must be between 1 and 6!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            dao.insert(nextId, nameField.getText().trim(), credits, teacherId);
            JOptionPane.showMessageDialog(null, "Course added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Failed to add course: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateCourse() {
        if (idField.getText().trim().isEmpty() || !validateInput()) return;
        try {
            CourseDAO dao = new CourseDAO(connection);
            int id = Integer.parseInt(idField.getText().trim());
            int credits = Integer.parseInt(creditsField.getText().trim());
            Integer teacherId = teacherComboBox.getSelectedItem() != null ? 
                ((Teacher) teacherComboBox.getSelectedItem()).getId() : null;
            if (credits < 1 || credits > 6) {
                JOptionPane.showMessageDialog(null, "Credits must be between 1 and 6!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            dao.update(id, nameField.getText().trim(), credits, teacherId);
            JOptionPane.showMessageDialog(null, "Course updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Failed to update course: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteCourse() {
        if (idField.getText().trim().isEmpty()) return;
        if (JOptionPane.showConfirmDialog(null, "Are you sure?", "Confirm Delete", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                CourseDAO dao = new CourseDAO(connection);
                dao.delete(Integer.parseInt(idField.getText().trim()));
                JOptionPane.showMessageDialog(null, "Course deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                refreshTable();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Failed to delete course: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void searchCourses(String keyword) {
        try {
            CourseDAO dao = new CourseDAO(connection);
            List<Course> results = dao.search(keyword);
            tableModel.setRowCount(0);
            for (Course c : results) {
                tableModel.addRow(new Object[]{c.getCourseId(), c.getName(), c.getCredits()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Search failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTable() {
        try {
            CourseDAO dao = new CourseDAO(connection);
            List<Course> courses = dao.selectAll();
            tableModel.setRowCount(0);
            for (Course c : courses) {
                tableModel.addRow(new Object[]{c.getCourseId(), c.getName(), c.getCredits()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Failed to load courses: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fillForm(int row) {
        idField.setText(tableModel.getValueAt(row, 0).toString());
        nameField.setText(tableModel.getValueAt(row, 1).toString());
        creditsField.setText(tableModel.getValueAt(row, 2).toString());
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        creditsField.setText("");
        teacherComboBox.setSelectedIndex(-1);
        tableView.clearSelection();
    }

    private boolean validateInput() {
        if (nameField.getText().trim().isEmpty() || creditsField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "All fields are required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            int credits = Integer.parseInt(creditsField.getText().trim());
            if (credits < 1 || credits > 6) {
                JOptionPane.showMessageDialog(null, "Credits must be between 1 and 6!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Credits must be a number!", "Validation Error", JOptionPane.WARNING_MESSAGE);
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
