package com.wildtrack.service.integrity;

import com.wildtrack.model.User;

import java.util.ArrayList;
import java.util.List;

/**
 * Runs a set of IntegrityRules and collects their findings (US-A11).
 * Admin-only. Each rule is its own class (Strategy pattern), so a new check
 * is added by writing a new rule, not by changing this service.
 */
public class DataIntegrityService {

    private final List<IntegrityRule> rules;

    public DataIntegrityService(List<IntegrityRule> rules) {
        this.rules = rules;
    }

    /** Runs every rule in order and returns all problems found. Only an active Admin may run it. */
    public List<IntegrityIssue> runAll(User actingUser) {
        requireActiveAdmin(actingUser);

        List<IntegrityIssue> issues = new ArrayList<>();
        for (IntegrityRule rule : rules) {
            try {
                issues.addAll(rule.check());
            } catch (RuntimeException e) {
                // One broken rule must not stop the others. The admin gets a plain
                // message with no technical detail (US-S05).
                issues.add(new IntegrityIssue(rule.getName(), 0,
                        "This check could not be completed. Please try again later."));
            }
        }
        return issues;
    }

    private void requireActiveAdmin(User user) {
        if (user == null || user.getRole() != User.Role.ADMIN || !user.isActive()) {
            throw new SecurityException("Only active administrators can run data integrity checks.");
        }
    }
}