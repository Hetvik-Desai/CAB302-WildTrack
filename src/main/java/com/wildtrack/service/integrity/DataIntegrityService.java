package com.wildtrack.service.integrity;

import com.wildtrack.model.User;

import java.util.List;

/**
 * Runs a set of IntegrityRules and collects their findings (US-A11).
 */
public class DataIntegrityService {

    private final List<IntegrityRule> rules;

    public DataIntegrityService(List<IntegrityRule> rules) {
        this.rules = rules;
    }

    // Not implemented yet - added so the tests can run and fail (red step).
    public List<IntegrityIssue> runAll(User actingUser) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}