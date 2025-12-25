package stdmanagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserAccountDAO {
    private Connection con;

    public UserAccountDAO(Connection con) {
        this.con = con;
    }

    // Insert operation - password should be hashed before calling this
    public void insert(String username, String passwordHash, String role, String ownerName) throws SQLException {
        String sql = "INSERT INTO dbo.UserAccount (username, password_hash, role, owner_name) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.setString(3, role);
            ps.setString(4, ownerName);
            ps.executeUpdate();
        }
    }

    // Authenticate user
    public UserAccount authenticate(String username, String password) throws SQLException {
        String sql = "SELECT * FROM dbo.UserAccount WHERE username = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    String inputHash = Integer.toString(password.hashCode());
                    if (storedHash.equals(inputHash)) {
                        return new UserAccount(
                            rs.getString("username"),
                            password, // We pass the plain password, UserAccount will hash it
                            rs.getString("role"),
                            rs.getString("owner_name")
                        );
                    }
                }
            }
        }
        return null;
    }

    // Get user by username
    public UserAccount getByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM dbo.UserAccount WHERE username = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Create a dummy UserAccount - we can't retrieve the original password
                    // This is mainly for checking if user exists
                    return new UserAccount(
                        rs.getString("username"),
                        "", // Password not available
                        rs.getString("role"),
                        rs.getString("owner_name")
                    );
                }
            }
        }
        return null;
    }

    // Update password
    public void updatePassword(String username, String newPasswordHash) throws SQLException {
        String sql = "UPDATE dbo.UserAccount SET password_hash = ? WHERE username = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newPasswordHash);
            ps.setString(2, username);
            ps.executeUpdate();
        }
    }

    // Delete user
    public void delete(String username) throws SQLException {
        String sql = "DELETE FROM dbo.UserAccount WHERE username = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.executeUpdate();
        }
    }
}
