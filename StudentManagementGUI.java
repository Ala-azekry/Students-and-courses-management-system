package stdmanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Vector;

public class StudentManagementGUI {
    private Connection connection;
    private JTable tableView;
    private DefaultTableModel tableModel;
    private JTextField idField, firstNameField, lastNameField, emailField, nationalIdField, levelField;

    public StudentManagementGUI(Connection connection) {
        this.connection = connection;
    }

    public JPanel getContent() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form section
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Form fields
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("ID:"), gbc);
        idField = new JTextField(15);
        idField.setEditable(false);
        gbc.gridx = 1;
        formPanel.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("First Name:"), gbc);
        firstNameField = new JTextField(15);
        gbc.gridx = 1;
        formPanel.add(firstNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Last Name:"), gbc);
        lastNameField = new JTextField(15);
        gbc.gridx = 1;
        formPanel.add(lastNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Email:"), gbc);
        emailField = new JTextField(15);
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("National ID:"), gbc);
        nationalIdField = new JTextField(15);
        gbc.gridx = 1;
        formPanel.add(nationalIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Level:"), gbc);
        levelField = new JTextField(15);
        gbc.gridx = 1;
        formPanel.add(levelField, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> addStudent());
        updateButton.addActionListener(e -> updateStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        clearButton.addActionListener(e -> clearForm());
        refreshButton.addActionListener(e -> refreshTable());

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(refreshButton);

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search:"));
        JTextField searchField = new JTextField(20);
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> {
            String keyword = searchField.getText().trim();
            if (!keyword.isEmpty()) {
                searchStudents(keyword);
            } else {
                refreshTable();
            }
        });
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);

        // Table
        String[] columnNames = {"ID", "First Name", "Last Name", "Email", "National ID", "Level"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableView = new JTable(tableModel);
        tableView.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableView.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = tableView.getSelectedRow();
                if (selectedRow >= 0) {
                    fillForm(selectedRow);
                }
            }
        });
        JScrollPane scrollPane = new JScrollPane(tableView);

        // Layout
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.CENTER);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        root.add(topPanel, BorderLayout.NORTH);
        root.add(scrollPane, BorderLayout.CENTER);

        refreshTable();
        return root;
    }

    private void addStudent() {
        if (!validateInput()) return;

        try {
            StudentDAO dao = new StudentDAO(connection);
            int nextId = getNextId("Students", "student_id");
            int level = Integer.parseInt(levelField.getText().trim());

            if (level < 1 || level > 4) {
                JOptionPane.showMessageDialog(null, "Level must be between 1 and 4!", 
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            dao.insert(nextId, firstNameField.getText().trim(), lastNameField.getText().trim(),
                      nationalIdField.getText().trim(), emailField.getText().trim(), level);
            JOptionPane.showMessageDialog(null, "Student added successfully!", 
                "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Failed to add student: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void updateStudent() {
        if (idField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please select a student to update!", 
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validateInput()) return;

        try {
            StudentDAO dao = new StudentDAO(connection);
            int id = Integer.parseInt(idField.getText().trim());
            int level = Integer.parseInt(levelField.getText().trim());

            if (level < 1 || level > 4) {
                JOptionPane.showMessageDialog(null, "Level must be between 1 and 4!", 
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            dao.update(id, firstNameField.getText().trim(), lastNameField.getText().trim(),
                      nationalIdField.getText().trim(), emailField.getText().trim(), level);
            JOptionPane.showMessageDialog(null, "Student updated successfully!", 
                "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Failed to update student: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void deleteStudent() {
        if (idField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please select a student to delete!", 
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(null, 
            "Are you sure you want to delete this student?", 
            "Confirm Delete", 
            JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                StudentDAO dao = new StudentDAO(connection);
                int id = Integer.parseInt(idField.getText().trim());
                dao.delete(id);
                JOptionPane.showMessageDialog(null, "Student deleted successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                refreshTable();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Failed to delete student: " + e.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private void searchStudents(String keyword) {
        try {
            StudentDAO dao = new StudentDAO(connection);
            List<Student> results = dao.search(keyword);
            tableModel.setRowCount(0);
            for (Student s : results) {
                tableModel.addRow(new Object[]{
                    s.getId(), s.getFirstName(), s.getLastName(), 
                    s.getEmail(), s.getNationalId(), s.getLevel()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Search failed: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void refreshTable() {
        try {
            StudentDAO dao = new StudentDAO(connection);
            List<Student> students = dao.selectAll();
            tableModel.setRowCount(0);
            for (Student s : students) {
                tableModel.addRow(new Object[]{
                    s.getId(), s.getFirstName(), s.getLastName(), 
                    s.getEmail(), s.getNationalId(), s.getLevel()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Failed to load students: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void fillForm(int row) {
        idField.setText(tableModel.getValueAt(row, 0).toString());
        firstNameField.setText(tableModel.getValueAt(row, 1).toString());
        lastNameField.setText(tableModel.getValueAt(row, 2).toString());
        emailField.setText(tableModel.getValueAt(row, 3).toString());
        nationalIdField.setText(tableModel.getValueAt(row, 4).toString());
        levelField.setText(tableModel.getValueAt(row, 5).toString());
    }

    private void clearForm() {
        idField.setText("");
        firstNameField.setText("");
        lastNameField.setText("");
        emailField.setText("");
        nationalIdField.setText("");
        levelField.setText("");
        tableView.clearSelection();
    }

    private boolean validateInput() {
        if (firstNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "First name is required!", 
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (lastNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Last name is required!", 
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (emailField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Email is required!", 
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (nationalIdField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "National ID is required!", 
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (levelField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Level is required!", 
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            int level = Integer.parseInt(levelField.getText().trim());
            if (level < 1 || level > 4) {
                JOptionPane.showMessageDialog(null, "Level must be between 1 and 4!", 
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Level must be a number!", 
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private int getNextId(String table, String column) throws SQLException {
        String sql = "SELECT ISNULL(MAX(" + column + "), 0) + 1 AS nextId FROM dbo." + table;
        try (var st = connection.createStatement();
             var rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("nextId");
            }
        }
        return 1;
    }
}
