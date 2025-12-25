package stdmanagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {
    private Connection con;

    public StudentDAO(Connection con) {
        this.con = con;
    }

    // Insert operation
    public void insert(int id, String firstName, String lastName, String nationalId, String email, int level) throws SQLException {
        String sql = "INSERT INTO dbo.Students (student_id, first_name, last_name, national_id, email, level) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, firstName);
            ps.setString(3, lastName);
            ps.setString(4, nationalId);
            ps.setString(5, email);
            ps.setInt(6, level);
            
            ps.executeUpdate();
        }
    }

    // Update operation
    public void update(int id, String firstName, String lastName, String nationalId, String email, int level) throws SQLException {
        String sql = "UPDATE dbo.Students SET first_name = ?, last_name = ?, national_id = ?, email = ?, level = ? WHERE student_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setString(3, nationalId);
            ps.setString(4, email);
            ps.setInt(5, level);
            ps.setInt(6, id);
            
            ps.executeUpdate();
        }
    }

    // Delete operation
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM dbo.Students WHERE student_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Select by ID
    public Student selectById(int id) throws SQLException {
        String sql = "SELECT * FROM dbo.Students WHERE student_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Student(
                        rs.getInt("student_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email"),
                        rs.getString("national_id"),
                        rs.getInt("level")
                    );
                }
            }
        }
        return null;
    }

    // Select all
    public List<Student> selectAll() throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM dbo.Students ORDER BY student_id";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                students.add(new Student(
                    rs.getInt("student_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("email"),
                    rs.getString("national_id"),
                    rs.getInt("level")
                ));
            }
        }
        return students;
    }

    // Search operation
    public List<Student> search(String keyword) throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM dbo.Students WHERE first_name LIKE ? OR last_name LIKE ? OR email LIKE ? OR national_id LIKE ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            String searchPattern = "%" + keyword + "%";
            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);
            ps.setString(3, searchPattern);
            ps.setString(4, searchPattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(new Student(
                        rs.getInt("student_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email"),
                        rs.getString("national_id"),
                        rs.getInt("level")
                    ));
                }
            }
        }
        return students;
    }
}

