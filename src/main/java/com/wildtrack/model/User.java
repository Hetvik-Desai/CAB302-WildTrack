package com.wildtrack.model;
import java.util.Objects;

/**
 * Represents one account in WildTrack. This object is used to move user data
 * between the database layer and the rest of the application.
 */
public class User {

    // =====================================================================
    // Nested Types
    // =====================================================================

    /** Roles determine which features a user can access. */
    public enum Role {
        EXPLORER,
        RESEARCHER,
        ADMIN
    }

    // =====================================================================
    // Fields
    // =====================================================================

    // Primary key. 0 until the row has actually been inserted and the DB assigns a real id.
    private int userId;

    private String username;
    private String email;

    // A bcrypt hash, this field must never hold a plaintext password.
    private String passwordHash;

    private Role role;
    private boolean active;
    private String createdAt;
    private String updatedAt;

    // =====================================================================
    // Constructors
    // =====================================================================

    /** Creates an empty user for code that populates fields one at a time. */
    public User() {
    }

    /**
     * Creates a fully populated user, usually after reading a row from the database.
     * Passwords are represented only by their stored bcrypt hash.
     */
    public User(int userId, String username, String email, String passwordHash, Role role, boolean active, String createdAt, String updatedAt) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // =====================================================================
    // Getters and Setters
    // =====================================================================

    public int getUserId()
    {
        return userId;
    }

    public void setUserId(int userId)
    {
        this.userId = userId;
    }

    public String getUsername()
    {
        return username;
    }

    public void setUsername(String username)
    {
        this.username = username;
    }

    public String getEmail()
    {
        return email;
    }

    public void setEmail(String email)
    {
        this.email = email;
    }

    public String getPasswordHash()
    {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash)
    {
        this.passwordHash = passwordHash;
    }

    public Role getRole()
    {
        return role;
    }

    public void setRole(Role role)
    {
        this.role = role;
    }

    public boolean isActive()
    {
        return active;
    }

    public void setActive(boolean active)
    {
        this.active = active;
    }

    public String getCreatedAt()
    {
        return createdAt;
    }

    public void setCreatedAt(String createdAt)
    {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt()
    {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt)
    {
        this.updatedAt = updatedAt;
    }

    // =====================================================================
    // Identity and Equality
    // =====================================================================

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof User)) {
            return false;
        }
        User that = (User) other;
        // New users have no database identity yet, so they must not compare as equal.
        if (this.userId == 0 || that.userId == 0) {
            return false;
        }
        return this.userId == that.userId;
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(userId);
    }

    // =====================================================================
    // Debugging Support
    // =====================================================================

    @Override
    public String toString() {
        // Deliberately excludes passwordHash so diagnostic output does not expose it.
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                ", active=" + active +
                '}';
    }
}
