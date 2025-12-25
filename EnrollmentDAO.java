package stdmanagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class EnrollmentDAO {
    private Connection con;

    public EnrollmentDAO(Connection con) {
        this.con = con;
    }

    // Insert operation
    public void insert(int enrollmentId, int studentId, int courseId, Date date) throws SQLException {
        String sql = "INSERT INTO dbo.Enrollment (enrollment_id, student_id, course_id, enrollment_date) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, enrollmentId);
            ps.setInt(2, studentId);
            ps.setInt(3, courseId);
            ps.setDate(4, date);
            ps.executeUpdate();
        }
    }

    // Update operation
    public void update(int enrollmentId, int studentId, int courseId, Date date) throws SQLException {
        String sql = "UPDATE dbo.Enrollment SET student_id = ?, course_id = ?, enrollment_date = ? WHERE enrollment_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.setDate(3, date);
            ps.setInt(4, enrollmentId);
            ps.executeUpdate();
        }
    }

    // Delete operation
    public void delete(int enrollmentId) throws SQLException {
        String sql = "DELETE FROM dbo.Enrollment WHERE enrollment_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, enrollmentId);
            ps.executeUpdate();
        }
    }

    // Delete by student and course
    public void deleteByStudentAndCourse(int studentId, int courseId) throws SQLException {
        String sql = "DELETE FROM dbo.Enrollment WHERE student_id = ? AND course_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.executeUpdate();
        }
    }

    // Select all
    public List<Object[]> selectAll() throws SQLException {
        List<Object[]> enrollments = new ArrayList<>();
        String sql = "SELECT * FROM dbo.Enrollment ORDER BY enrollment_id";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("enrollment_id"),
                    rs.getInt("student_id"),
                    rs.getInt("course_id"),
                    rs.getDate("enrollment_date")
                };
                enrollments.add(row);
            }
        }
        return enrollments;
    }

    // Join query 2: Get enrollments with student and course details
    public List<Object[]> getEnrollmentsWithDetails() throws SQLException {
        List<Object[]> results = new ArrayList<>();
        String sql = "SELECT e.enrollment_id, " +
                     "s.student_id, s.first_name AS student_first_name, s.last_name AS student_last_name, " +
                     "c.course_id, c.name AS course_name, c.credits, " +
                     "e.enrollment_date " +
                     "FROM dbo.Enrollment e " +
                     "INNER JOIN dbo.Students s ON e.student_id = s.student_id " +
                     "INNER JOIN dbo.Courses c ON e.course_id = c.course_id " +
                     "ORDER BY e.enrollment_date DESC";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("enrollment_id"),
                    rs.getInt("student_id"),
                    rs.getString("student_first_name"),
                    rs.getString("student_last_name"),
                    rs.getInt("course_id"),
                    rs.getString("course_name"),
                    rs.getInt("credits"),
                    rs.getDate("enrollment_date")
                };
                results.add(row);
            }
        }
        return results;
    }

    // Get enrollments by student ID
    public List<Object[]> getEnrollmentsByStudent(int studentId) throws SQLException {
        List<Object[]> results = new ArrayList<>();
        String sql = "SELECT e.enrollment_id, c.course_id, c.name AS course_name, c.credits, e.enrollment_date " +
                     "FROM dbo.Enrollment e " +
                     "INNER JOIN dbo.Courses c ON e.course_id = c.course_id " +
                     "WHERE e.student_id = ? " +
                     "ORDER BY e.enrollment_date DESC";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object[] row = {
                        rs.getInt("enrollment_id"),
                        rs.getInt("course_id"),
                        rs.getString("course_name"),
                        rs.getInt("credits"),
                        rs.getDate("enrollment_date")
                    };
                    results.add(row);
                }
            }
        }
        return results;
    }
}
