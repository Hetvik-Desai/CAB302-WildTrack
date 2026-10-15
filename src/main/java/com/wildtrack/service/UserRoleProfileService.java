package com.wildtrack.service;

import com.wildtrack.model.User;

/** Builds the single role summary shown on a user's profile. */
public class UserRoleProfileService {

    public RolePresentation profileFor(User.Role role) {
        if (role == null) {
            return new RolePresentation(
                    "User",
                    "Your account role is not available.",
                    "👤",
                    "Contact an administrator if you need help with your account access."
            );
        }

        return new RolePresentation(
                "Explorer",
                "Explore species, log sightings",
                "🧭",
                "Browse species, explore migration routes and submit wildlife sightings."
        );
    }

    public record RolePresentation(String label, String description, String icon, String details) {
    }
}
