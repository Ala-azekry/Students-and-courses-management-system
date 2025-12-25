package stdmanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class TeacherManagementGUI {
    private Connection connection;
    private JTable tableView;
    private DefaultTableModel tableModel;
    private JTextField idField, firstNameField, lastNameField, emailField, nationalIdField, specializationField;

    public TeacherManagementGUI(Connection connection) {
        this.connection = connection;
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
        formPanel.add(new JLabel("Specialization:"), gbc);
        specializationField = new JTextField(15);
        gbc.gridx = 1;
        formPanel.add(specializationField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(new JButton("Add") {{ addActionListener(e -> addTeacher()); }});
        buttonPanel.add(new JButton("Update") {{ addActionListener(e -> updateTeacher()); }});
        buttonPanel.add(new JButton("Delete") {{ addActionListener(e -> deleteTeacher()); }});
        buttonPanel.add(new JButton("Clear") {{ addActionListener(e -> clearForm()); }});
        buttonPanel.add(new JButton("Refresh") {{ addActionListener(e -> refreshTable()); }});

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField searchField = new JTextField(20);
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(new JButton("Search") {{ 
            addActionListener(e -> {
                String keyword = searchField.getText().trim();
                if (!keyword.isEmpty()) searchTeachers(keyword);
                else refreshTable();
            });
        }});

        String[] columnNames = {"ID", "First Name", "Last Name", "Email", "National ID", "Specialization"};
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

    private void addTeacher() {
        if (!validateInput()) return;
        try {
            TeacherDAO dao = new TeacherDAO(connection);
            int nextId = getNextId("Teachers", "teacher_id");
            dao.insert(nextId, firstNameField.getText().trim(), lastNameField.getText().trim(),
                      nationalIdField.getText().trim(), emailField.getText().trim(), 
                      specializationField.getText().trim());
            JOptionPane.showMessageDialog(null, "Teacher added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Failed to add teacher: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTeacher() {
        if (idField.getText().trim().isEmpty() || !validateInput()) return;
        try {
            TeacherDAO dao = new TeacherDAO(connection);
            int id = Integer.parseInt(idField.getText().trim());
            dao.update(id, firstNameField.getText().trim(), lastNameField.getText().trim(),
                      nationalIdField.getText().trim(), emailField.getText().trim(), 
                      specializationField.getText().trim());
            JOptionPane.showMessageDialog(null, "Teacher updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Failed to update teacher: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteTeacher() {
        if (idField.getText().trim().isEmpty()) return;
        if (JOptionPane.showConfirmDialog(null, "Are you sure?", "Confirm Delete", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                TeacherDAO dao = new TeacherDAO(connection);
                dao.delete(Integer.parseInt(idField.getText().trim()));
                JOptionPane.showMessageDialog(null, "Teacher deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                refreshTable();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Failed to delete teacher: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void searchTeachers(String keyword) {
        try {
            TeacherDAO dao = new TeacherDAO(connection);
            List<Teacher> results = dao.search(keyword);
            tableModel.setRowCount(0);
            for (Teacher t : results) {
                tableModel.addRow(new Object[]{t.getId(), t.getFirstName(), t.getLastName(), 
                    t.getEmail(), t.getNationalId(), t.getSpecialization()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Search failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTable() {
        try {
            TeacherDAO dao = new TeacherDAO(connection);
            List<Teacher> teachers = dao.selectAll();
            tableModel.setRowCount(0);
            for (Teacher t : teachers) {
                tableModel.addRow(new Object[]{t.getId(), t.getFirstName(), t.getLastName(), 
                    t.getEmail(), t.getNationalId(), t.getSpecialization()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Failed to load teachers: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fillForm(int row) {
        idField.setText(tableModel.getValueAt(row, 0).toString());
        firstNameField.setText(tableModel.getValueAt(row, 1).toString());
        lastNameField.setText(tableModel.getValueAt(row, 2).toString());
        emailField.setText(tableModel.getValueAt(row, 3).toString());
        nationalIdField.setText(tableModel.getValueAt(row, 4).toString());
        specializationField.setText(tableModel.getValueAt(row, 5).toString());
    }

    private void clearForm() {
        idField.setText("");
        firstNameField.setText("");
        lastNameField.setText("");
        emailField.setText("");
        nationalIdField.setText("");
        specializationField.setText("");
        tableView.clearSelection();
    }

    private boolean validateInput() {
        if (firstNameField.getText().trim().isEmpty() || lastNameField.getText().trim().isEmpty() ||
            emailField.getText().trim().isEmpty() || nationalIdField.getText().trim().isEmpty() ||
            specializationField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "All fields are required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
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
