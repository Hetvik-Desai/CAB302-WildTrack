package com.wildtrack.service;

import com.wildtrack.dao.UserDAO;
import com.wildtrack.dao.SqliteUserDAO;
import com.wildtrack.database.DatabaseConnection;
import com.wildtrack.model.User;

import java.util.List;

/**
 * Business logic for viewing and managing user accounts, including
 * Admin-only role assignment.
 * @author M5 (Hetvik)
 */
public class UserService {

    private final UserDAO userDAO;

    /** Creates a UserService backed by the real SQLite database. */
    public UserService() {
        this.userDAO = new SqliteUserDAO(DatabaseConnection.getInstance());
    }

    /**
     * Creates a UserService backed by the given DAO. Used by tests to
     * inject a fake in-memory DAO instead of the real database.
     */
    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /**
     * Returns every user account. No permission check yet - viewing the
     * list is gated at the navigation level (only Admins can reach the
     * User Management screen in the first place).
     */
    public List<User> getAllUsers() {
        return userDAO.findAll();
    }

    /**
     * Attempts to change a target user's role.
     *
     * @param currentUser  the user performing this action (must be Admin)
     * @param targetUserId the id of the user whose role is being changed
     * @param newRole      the role to assign
     * @return true if the role was changed, false if the request was
     *         rejected or no matching user was found
     */
    public boolean assignRole(User currentUser, int targetUserId, User.Role newRole) {
        // Rule 1: only Admins may assign roles. This is the real
        // enforcement point - the UI should also hide/disable this
        // action for non-Admins, but that alone is not secure.
        if (currentUser == null || currentUser.getRole() != User.Role.ADMIN) {
            return false;
        }

        // Rule 2: the role must be a real, non-null value.
        // (Using the User.Role enum means we cannot receive garbage like
        // "Superadmin" - the compiler already rules that out for us.
        // This null check just covers callers that pass no selection.)
        if (newRole == null) {
            return false;
        }

        // Rule 3: do not let an Admin remove their own Admin access.
        // Without this, an Admin could accidentally lock themselves
        // (and potentially the whole team) out of Admin tools.
        if (currentUser.getUserId() == targetUserId && newRole != User.Role.ADMIN) {
            return false;
        }

        return userDAO.updateRole(targetUserId, newRole);
    }
}