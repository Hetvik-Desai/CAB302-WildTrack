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

        return switch (role) {
            case EXPLORER -> new RolePresentation(
                    "Explorer",
                    "Explore species, log sightings",
                    "🧭",
                    "Browse species, explore migration routes and submit wildlife sightings."
            );
            case RESEARCHER -> new RolePresentation(
                    "Researcher",
                    "Analyse data, compare migration",
                    "🔬",
                    "Review migration histories, investigate pattern alerts and compare research data."
            );
            case ADMIN -> new RolePresentation(
                    "Admin",
                    "Manage users and species",
                    "🛡",
                    "Manage species records, user accounts and access to administrative tools."
            );
        };
    }

    public record RolePresentation(String label, String description, String icon, String details) {
    }
}
