package com.wildtrack.dao;

import com.wildtrack.model.User;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;

/**
 * Defines the database operations needed to manage user accounts. The rest of
 * the application depends on this interface rather than a particular database.
 */
public interface UserDAO {
    /** Finds one user by their unique username. */
    Optional<User> findByUsername(String username);

    /** Finds one user by their unique email ID. */
    Optional<User> findByEmail(String email);

    /** Finds one user by the database-generated ID. */
    Optional<User> findById(int userId);

    /** Returns every user in a predictable alphabetical order. */
    List<User> findAll();

    /** Stores a new user and returns it with its generated ID populated. */
    User insert(User user);

    /**
     * Changes a user's permission level.
     * @return true if a matching user row was found and updated, false if
     * no user with that ID exists
     */
    boolean updateRole(int userId, User.Role newRole);

    /** Enables or disables an account without deleting its associated data. */
    void setActive(int userId, boolean active);
}
