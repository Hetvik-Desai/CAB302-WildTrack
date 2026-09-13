package com.wildtrack.controller;

import com.wildtrack.dao.DataAccessException;
import com.wildtrack.dao.UserDAO;
import com.wildtrack.model.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Unit tests for LoginController's authentication logic (US-S01).
 * Uses a fake UserDAO instead of SqliteUserDAO so these tests run fast
 * and don't depend on the real wildtrack.db or its seed data.
 */
class LoginControllerTest {

    private static final String RAW_PASSWORD = "Password123!";

    private LoginController controller;
    private FakeUserDAO fakeUserDAO;

    @BeforeEach
    void setUp() {
        controller = new LoginController();
        fakeUserDAO = new FakeUserDAO();
        controller.setUserDAO(fakeUserDAO);

        String hash = BCrypt.hashpw(RAW_PASSWORD, BCrypt.gensalt());

        fakeUserDAO.addUser(new User(1, "dr_asha", "asha@wildtrack.test", hash,
                User.Role.RESEARCHER, true, "now", "now"));
        fakeUserDAO.addUser(new User(2, "explorer_casey", "casey@wildtrack.test", hash,
                User.Role.EXPLORER, false, "now", "now")); // deactivated account
    }

    @Test
    void correctEmailAndPassword_returnsSuccess() {
        LoginController.AuthResult result = controller.authenticate("asha@wildtrack.test", RAW_PASSWORD);

        assertEquals(LoginController.AuthOutcome.SUCCESS, result.outcome);
        assertEquals("dr_asha", result.user.getUsername());
    }

    @Test
    void wrongPassword_returnsWrongPassword() {
        LoginController.AuthResult result = controller.authenticate("asha@wildtrack.test", "not-the-password");

        assertEquals(LoginController.AuthOutcome.WRONG_PASSWORD, result.outcome);
    }

    @Test
    void unknownEmail_returnsNotFound() {
        LoginController.AuthResult result = controller.authenticate("nobody@wildtrack.test", RAW_PASSWORD);

        assertEquals(LoginController.AuthOutcome.NOT_FOUND, result.outcome);
        assertNull(result.user);
    }

    @Test
    void deactivatedAccount_returnsInactive() {
        LoginController.AuthResult result = controller.authenticate("casey@wildtrack.test", RAW_PASSWORD);

        assertEquals(LoginController.AuthOutcome.INACTIVE, result.outcome);
    }

    @Test
    void blankEmail_returnsEmptyFields() {
        LoginController.AuthResult result = controller.authenticate("", RAW_PASSWORD);

        assertEquals(LoginController.AuthOutcome.EMPTY_FIELDS, result.outcome);
    }

    @Test
    void blankPassword_returnsEmptyFields() {
        LoginController.AuthResult result = controller.authenticate("asha@wildtrack.test", "");

        assertEquals(LoginController.AuthOutcome.EMPTY_FIELDS, result.outcome);
    }

    @Test
    void databaseFailure_returnsDbError() {
        fakeUserDAO.setShouldThrow(true);

        LoginController.AuthResult result = controller.authenticate("asha@wildtrack.test", RAW_PASSWORD);

        assertEquals(LoginController.AuthOutcome.DB_ERROR, result.outcome);
    }

    // =====================================================================
    // Fake DAO used only in tests, so we don't touch the real database.
    // LoginController only calls findByEmail - everything else here
    // just throws since it should never be called.
    // =====================================================================
    private static class FakeUserDAO implements UserDAO {
        private final Map<String, User> usersByEmail = new HashMap<>();
        private boolean shouldThrow = false;

        void addUser(User user) {
            usersByEmail.put(user.getEmail(), user);
        }

        void setShouldThrow(boolean shouldThrow) {
            this.shouldThrow = shouldThrow;
        }

        @Override
        public Optional<User> findByEmail(String email) {
            if (shouldThrow) {
                throw new DataAccessException("Simulated database failure", null);
            }
            return Optional.ofNullable(usersByEmail.get(email));
        }

        @Override
        public Optional<User> findByUsername(String username) {
            throw new UnsupportedOperationException("Not used by LoginController");
        }

        @Override
        public Optional<User> findById(int userId) {
            throw new UnsupportedOperationException("Not used by LoginController");
        }

        @Override
        public List<User> findAll() {
            return new ArrayList<>(usersByEmail.values());
        }

        @Override
        public User insert(User user) {
            throw new UnsupportedOperationException("Not used by LoginController");
        }

        @Override
        public boolean updateRole(int userId, User.Role newRole) {
            throw new UnsupportedOperationException("Not used by LoginController");
        }

        @Override
        public void setActive(int userId, boolean active) {
            throw new UnsupportedOperationException("Not used by LoginController");
        }
    }
}