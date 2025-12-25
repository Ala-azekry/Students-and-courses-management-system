package stdmanagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TeacherDAO {
    private Connection con;

    public TeacherDAO(Connection con) {
        this.con = con;
    }

    // Insert operation
    public void insert(int id, String firstName, String lastName, String nationalId, String email, String specialization) throws SQLException {
        String sql = "INSERT INTO dbo.Teachers (teacher_id, first_name, last_name, national_id, email, specialization) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, firstName);
            ps.setString(3, lastName);
            ps.setString(4, nationalId);
            ps.setString(5, email);
            ps.setString(6, specialization);
            ps.executeUpdate();
        }
    }

    // Update operation
    public void update(int id, String firstName, String lastName, String nationalId, String email, String specialization) throws SQLException {
        String sql = "UPDATE dbo.Teachers SET first_name = ?, last_name = ?, national_id = ?, email = ?, specialization = ? WHERE teacher_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setString(3, nationalId);
            ps.setString(4, email);
            ps.setString(5, specialization);
            ps.setInt(6, id);
            ps.executeUpdate();
        }
    }

    // Delete operation
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM dbo.Teachers WHERE teacher_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Select by ID
    public Teacher selectById(int id) throws SQLException {
        String sql = "SELECT * FROM dbo.Teachers WHERE teacher_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Teacher(
                        rs.getInt("teacher_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email"),
                        rs.getString("national_id"),
                        rs.getString("specialization")
                    );
                }
            }
        }
        return null;
    }

    // Select all
    public List<Teacher> selectAll() throws SQLException {
        List<Teacher> teachers = new ArrayList<>();
        String sql = "SELECT * FROM dbo.Teachers ORDER BY teacher_id";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                teachers.add(new Teacher(
                    rs.getInt("teacher_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("email"),
                    rs.getString("national_id"),
                    rs.getString("specialization")
                ));
            }
        }
        return teachers;
    }

    // Search operation
    public List<Teacher> search(String keyword) throws SQLException {
        List<Teacher> teachers = new ArrayList<>();
        String sql = "SELECT * FROM dbo.Teachers WHERE first_name LIKE ? OR last_name LIKE ? OR email LIKE ? OR specialization LIKE ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            String searchPattern = "%" + keyword + "%";
            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);
            ps.setString(3, searchPattern);
            ps.setString(4, searchPattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    teachers.add(new Teacher(
                        rs.getInt("teacher_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email"),
                        rs.getString("national_id"),
                        rs.getString("specialization")
                    ));
                }
            }
        }
        return teachers;
    }
}
