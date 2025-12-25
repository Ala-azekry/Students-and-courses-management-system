
package stdmanagement;

public class UserAccount {
    private String username;
    private String passwordHash;
    private String role;
    private String ownerName;

    public UserAccount(String username, String password, String role, String ownerName) {
        this.username = username;
        // Hash password if provided, otherwise assume it's already hashed
        if (password != null && !password.isEmpty()) {
            this.passwordHash = Integer.toString(password.hashCode());
        } else {
            this.passwordHash = "";
        }
        this.role = role;
        this.ownerName = ownerName;
    }

    // Constructor for creating from database (with already hashed password)
    public UserAccount(String username, String passwordHash, String role, String ownerName, boolean isHashed) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.ownerName = ownerName;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getRole() {
        return role;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public boolean checkPassword(String password) {
        if (password == null || password.isEmpty()) {
            return false;
        }
        return Integer.toString(password.hashCode()).equals(passwordHash);
    }
}