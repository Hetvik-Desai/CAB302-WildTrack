package com.wildtrack.service;

import com.wildtrack.model.User;

/**
 * Shared authorisation check for Admin-only service actions (US-A04, US-A11).
 * Kept in one place so every admin-only service applies exactly the same rule.
 */
public final class AdminGuard {

    private AdminGuard() { }

    /** Throws SecurityException unless the user is an active Admin. */
    public static void requireActiveAdmin(User user) {
        if (user == null || user.getRole() != User.Role.ADMIN || !user.isActive()) {
            throw new SecurityException("Only active administrators can perform this action.");
        }
    }
}
