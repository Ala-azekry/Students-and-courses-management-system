package stdmanagement;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;

public class MainGUI extends JFrame {
    private Connection connection;
    private UserAccount currentUser;
    private JTabbedPane tabPane;

    public MainGUI(Connection connection, UserAccount user) {
        this.connection = connection;
        this.currentUser = user;
        initialize();
    }

    private void initialize() {
        setTitle("Student Management System - Welcome, " + currentUser.getOwnerName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        // Create menu bar
        setJMenuBar(createMenuBar());

        // Create tab pane for different modules
        tabPane = new JTabbedPane();

        // Student Management Tab
        tabPane.addTab("Student Management", new StudentManagementGUI(connection).getContent());

        // Teacher Management Tab
        tabPane.addTab("Teacher Management", new TeacherManagementGUI(connection).getContent());

        // Course Management Tab
        tabPane.addTab("Course Management", new CourseManagementGUI(connection).getContent());

        // Enrollment Management Tab
        tabPane.addTab("Enrollment Management", new EnrollmentManagementGUI(connection).getContent());

        // Reports Tab (with join queries)
        tabPane.addTab("Reports & Queries", new ReportsGUI(connection).getContent());

        add(tabPane, BorderLayout.CENTER);
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // File menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new LoginGUI().setVisible(true);
            }
        });
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        fileMenu.add(logoutItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // Help menu
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(MainGUI.this,
                    "Student Management System\nOOP & Database Project\nVersion 1.0",
                    "About",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        return menuBar;
    }
}
