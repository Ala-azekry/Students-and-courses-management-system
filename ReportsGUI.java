package stdmanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class ReportsGUI {
    private Connection connection;
    private JTable tableView;
    private DefaultTableModel tableModel;
    private JComboBox<Student> studentComboBox;
    private DefaultComboBoxModel<Student> studentComboModel;

    public ReportsGUI(Connection connection) {
        this.connection = connection;
        this.studentComboModel = new DefaultComboBoxModel<>();
    }

    public JPanel getContent() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Reports & Queries");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));

        JPanel queryPanel = new JPanel(new FlowLayout());
        queryPanel.add(new JButton("Query 1: Courses with Teachers (JOIN)") {{ 
            addActionListener(e -> showCoursesWithTeachers()); 
        }});
        queryPanel.add(new JButton("Query 2: Enrollments with Details (JOIN)") {{ 
            addActionListener(e -> showEnrollmentsWithDetails()); 
        }});
        queryPanel.add(new JButton("Query 3: Student Enrollments") {{ 
            addActionListener(e -> showStudentEnrollments()); 
        }});
        queryPanel.add(new JButton("Clear") {{ 
            addActionListener(e -> clearTable()); 
        }});

        JPanel studentPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        studentPanel.add(new JLabel("Select Student:"));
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
        studentPanel.add(studentComboBox);
        studentPanel.add(new JButton("View Enrollments") {{ 
            addActionListener(e -> {
                if (studentComboBox.getSelectedItem() != null) {
                    showStudentEnrollments(((Student) studentComboBox.getSelectedItem()).getId());
                } else {
                    JOptionPane.showMessageDialog(null, "Please select a student first!", "Selection Required", JOptionPane.WARNING_MESSAGE);
                }
            });
        }});

        loadStudents();

        tableModel = new DefaultTableModel();
        tableView = new JTable(tableModel);
        tableView.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(titleLabel, BorderLayout.NORTH);
        topPanel.add(queryPanel, BorderLayout.CENTER);
        topPanel.add(studentPanel, BorderLayout.SOUTH);

        root.add(topPanel, BorderLayout.NORTH);
        root.add(new JScrollPane(tableView), BorderLayout.CENTER);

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

    private void showCoursesWithTeachers() {
        try {
            CourseDAO dao = new CourseDAO(connection);
            List<Object[]> results = dao.getCoursesWithTeachers();
            String[] columnNames = {"Course ID", "Course Name", "Credits", "Teacher ID", "Teacher First Name", "Teacher Last Name", "Specialization"};
            tableModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) { return false; }
            };
            for (Object[] row : results) {
                tableModel.addRow(new Object[]{
                    row[0], row[1], row[2], row[3], row[4], row[5], row[6]
                });
            }
            tableView.setModel(tableModel);
            JOptionPane.showMessageDialog(null, "Found " + results.size() + " courses with teacher information.", "Query Result", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Failed to execute query: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showEnrollmentsWithDetails() {
        try {
            EnrollmentDAO dao = new EnrollmentDAO(connection);
            List<Object[]> results = dao.getEnrollmentsWithDetails();
            String[] columnNames = {"Enrollment ID", "Student ID", "Student First Name", "Student Last Name", "Course ID", "Course Name", "Credits", "Enrollment Date"};
            tableModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) { return false; }
            };
            for (Object[] row : results) {
                tableModel.addRow(row);
            }
            tableView.setModel(tableModel);
            JOptionPane.showMessageDialog(null, "Found " + results.size() + " enrollments with details.", "Query Result", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Failed to execute query: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showStudentEnrollments() {
        if (studentComboBox.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(null, "Please select a student first!", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        showStudentEnrollments(((Student) studentComboBox.getSelectedItem()).getId());
    }

    private void showStudentEnrollments(int studentId) {
        try {
            EnrollmentDAO dao = new EnrollmentDAO(connection);
            List<Object[]> results = dao.getEnrollmentsByStudent(studentId);
            String[] columnNames = {"Enrollment ID", "Course ID", "Course Name", "Credits", "Enrollment Date"};
            tableModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) { return false; }
            };
            for (Object[] row : results) {
                tableModel.addRow(row);
            }
            tableView.setModel(tableModel);
            Student student = (Student) studentComboBox.getSelectedItem();
            String studentName = student != null ? student.getFullName() : "Student";
            JOptionPane.showMessageDialog(null, "Found " + results.size() + " enrollments for " + studentName + ".", "Query Result", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Failed to execute query: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearTable() {
        tableModel = new DefaultTableModel();
        tableView.setModel(tableModel);
    }
}
