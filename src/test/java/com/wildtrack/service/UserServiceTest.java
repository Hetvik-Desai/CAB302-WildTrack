package com.wildtrack.service;

import com.wildtrack.dao.UserDAO;
import com.wildtrack.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author M5 (Hetvik)
 */
class UserServiceTest {

    private FakeUserDAO fakeDAO;
    private UserService userService;

    private User admin;
    private User explorer;

    @BeforeEach
    void setUp() {
        fakeDAO = new FakeUserDAO();
        userService = new UserService(fakeDAO);

        admin = new User(1, "adminUser", "admin@test.com", "hash1",
                User.Role.ADMIN, true, "2024-01-01", "2024-01-01");
        explorer = new User(2, "explorerUser", "explorer@test.com", "hash2",
                User.Role.EXPLORER, true, "2024-01-01", "2024-01-01");

        fakeDAO.seed(admin);
        fakeDAO.seed(explorer);
    }

    // =====================================================================
    // getAllUsers()
    // =====================================================================

    @Test
    void getAllUsers_returnsEveryUserFromDAO() {
        List<User> result = userService.getAllUsers();

        assertEquals(2, result.size());
        assertTrue(result.contains(admin));
        assertTrue(result.contains(explorer));
    }

    // =====================================================================
    // assignRole() - success case
    // =====================================================================

    @Test
    void assignRole_adminChangesAnotherUsersRole_succeeds() {
        boolean result = userService.assignRole(admin, explorer.getUserId(), User.Role.RESEARCHER);

        assertTrue(result);
        assertEquals(User.Role.RESEARCHER, fakeDAO.findById(explorer.getUserId()).get().getRole());
    }

    // =====================================================================
    // assignRole() - rejection cases
    // =====================================================================

    @Test
    void assignRole_nonAdminCaller_isRejected() {
        boolean result = userService.assignRole(explorer, admin.getUserId(), User.Role.RESEARCHER);

        assertFalse(result);
        // Confirm nothing changed in the "database"
        assertEquals(User.Role.ADMIN, fakeDAO.findById(admin.getUserId()).get().getRole());
    }

    @Test
    void assignRole_nullCurrentUser_isRejected() {
        boolean result = userService.assignRole(null, explorer.getUserId(), User.Role.RESEARCHER);

        assertFalse(result);
        assertEquals(User.Role.EXPLORER, fakeDAO.findById(explorer.getUserId()).get().getRole());
    }

    @Test
    void assignRole_nullNewRole_isRejected() {
        boolean result = userService.assignRole(admin, explorer.getUserId(), null);

        assertFalse(result);
        assertEquals(User.Role.EXPLORER, fakeDAO.findById(explorer.getUserId()).get().getRole());
    }

    @Test
    void assignRole_adminDemotesSelf_isRejected() {
        boolean result = userService.assignRole(admin, admin.getUserId(), User.Role.RESEARCHER);

        assertFalse(result);
        assertEquals(User.Role.ADMIN, fakeDAO.findById(admin.getUserId()).get().getRole());
    }

    @Test
    void assignRole_targetUserDoesNotExist_isRejected() {
        int missingUserId = 999;

        boolean result = userService.assignRole(admin, missingUserId, User.Role.RESEARCHER);

        assertFalse(result);
    }

    // =====================================================================
    // Fake DAO
    // =====================================================================

    /**
     * Only the methods UserService actually calls
     * are meaningfully implemented, the rest throw to catch accidental use.
     */
    private static class FakeUserDAO implements UserDAO {
        private final Map<Integer, User> usersById = new HashMap<>();

        void seed(User user) {
            usersById.put(user.getUserId(), user);
        }

        @Override
        public List<User> findAll() {
            return new ArrayList<>(usersById.values());
        }

        @Override
        public Optional<User> findById(int userId) {
            return Optional.ofNullable(usersById.get(userId));
        }

        @Override
        public boolean updateRole(int userId, User.Role newRole) {
            User user = usersById.get(userId);
            if (user == null) {
                return false;
            }
            user.setRole(newRole);
            return true;
        }

        @Override
        public Optional<User> findByUsername(String username) {
            throw new UnsupportedOperationException("Not needed for UserService tests");
        }

        @Override
        public Optional<User> findByEmail(String email) {
            throw new UnsupportedOperationException("Not needed for UserService tests");
        }

        @Override
        public User insert(User user) {
            throw new UnsupportedOperationException("Not needed for UserService tests");
        }

        @Override
        public void setActive(int userId, boolean active) {
            throw new UnsupportedOperationException("Not needed for UserService tests");
        }
    }
}