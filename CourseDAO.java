package stdmanagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CourseDAO {
    private Connection con;

    public CourseDAO(Connection con) {
        this.con = con;
    }

    // Insert operation
    public void insert(int id, String name, int credits, Integer teacherId) throws SQLException {
        String sql = "INSERT INTO dbo.Courses (course_id, name, credits, teacher_id) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setInt(3, credits);
            if (teacherId != null) {
                ps.setInt(4, teacherId);
            } else {
                ps.setNull(4, java.sql.Types.INTEGER);
            }
            ps.executeUpdate();
        }
    }

    // Update operation
    public void update(int id, String name, int credits, Integer teacherId) throws SQLException {
        String sql = "UPDATE dbo.Courses SET name = ?, credits = ?, teacher_id = ? WHERE course_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, credits);
            if (teacherId != null) {
                ps.setInt(3, teacherId);
            } else {
                ps.setNull(3, java.sql.Types.INTEGER);
            }
            ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    // Delete operation
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM dbo.Courses WHERE course_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Select by ID
    public Course selectById(int id) throws SQLException {
        String sql = "SELECT * FROM dbo.Courses WHERE course_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Course(
                        rs.getInt("course_id"),
                        rs.getString("name"),
                        rs.getInt("credits")
                    );
                }
            }
        }
        return null;
    }

    // Select all
    public List<Course> selectAll() throws SQLException {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT * FROM dbo.Courses ORDER BY course_id";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                courses.add(new Course(
                    rs.getInt("course_id"),
                    rs.getString("name"),
                    rs.getInt("credits")
                ));
            }
        }
        return courses;
    }

    // Search operation
    public List<Course> search(String keyword) throws SQLException {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT * FROM dbo.Courses WHERE name LIKE ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            String searchPattern = "%" + keyword + "%";
            ps.setString(1, searchPattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    courses.add(new Course(
                        rs.getInt("course_id"),
                        rs.getString("name"),
                        rs.getInt("credits")
                    ));
                }
            }
        }
        return courses;
    }

    // Join query 1: Get courses with teacher information
    public List<Object[]> getCoursesWithTeachers() throws SQLException {
        List<Object[]> results = new ArrayList<>();
        String sql = "SELECT c.course_id, c.name, c.credits, t.teacher_id, t.first_name, t.last_name, t.specialization " +
                     "FROM dbo.Courses c " +
                     "LEFT JOIN dbo.Teachers t ON c.teacher_id = t.teacher_id " +
                     "ORDER BY c.course_id";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("course_id"),
                    rs.getString("name"),
                    rs.getInt("credits"),
                    rs.getInt("teacher_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("specialization")
                };
                results.add(row);
            }
        }
        return results;
    }
}
