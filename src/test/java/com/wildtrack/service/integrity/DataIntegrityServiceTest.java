package com.wildtrack.service.integrity;

import com.wildtrack.model.User;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for US-A11: DataIntegrityService runs every rule, combines their findings,
 * is admin-only, and keeps going if one rule breaks.
 */
class DataIntegrityServiceTest {

    private User makeUser(User.Role role, boolean active) {
        User user = new User();
        user.setUserId(1);
        user.setUsername("tester");
        user.setRole(role);
        user.setActive(active);
        return user;
    }

    private IntegrityIssue issue(String ruleName, int recordId) {
        return new IntegrityIssue(ruleName, recordId, "Problem with record " + recordId);
    }

    @Test
    void adminGetsIssuesFromAllRulesInOrder() {
        FakeRule first = new FakeRule("Rule A", List.of(issue("Rule A", 1), issue("Rule A", 2)), false);
        FakeRule second = new FakeRule("Rule B", List.of(issue("Rule B", 7)), false);
        DataIntegrityService service = new DataIntegrityService(List.of(first, second));

        List<IntegrityIssue> issues = service.runAll(makeUser(User.Role.ADMIN, true));

        assertEquals(3, issues.size());
        assertEquals("Rule A", issues.get(0).ruleName());
        assertEquals(2, issues.get(1).recordId());
        assertEquals("Rule B", issues.get(2).ruleName());
    }

    @Test
    void noRulesMeansNoIssues() {
        DataIntegrityService service = new DataIntegrityService(List.of());

        assertTrue(service.runAll(makeUser(User.Role.ADMIN, true)).isEmpty());
    }

    @Test
    void explorerCannotRunChecks() {
        FakeRule rule = new FakeRule("Rule A", List.of(), false);
        DataIntegrityService service = new DataIntegrityService(List.of(rule));
        User explorer = makeUser(User.Role.EXPLORER, true);

        assertThrows(SecurityException.class, () -> service.runAll(explorer));
        assertEquals(0, rule.runCount);
    }

    @Test
    void researcherCannotRunChecks() {
        FakeRule rule = new FakeRule("Rule A", List.of(), false);
        DataIntegrityService service = new DataIntegrityService(List.of(rule));
        User researcher = makeUser(User.Role.RESEARCHER, true);

        assertThrows(SecurityException.class, () -> service.runAll(researcher));
        assertEquals(0, rule.runCount);
    }

    @Test
    void nullUserCannotRunChecks() {
        FakeRule rule = new FakeRule("Rule A", List.of(), false);
        DataIntegrityService service = new DataIntegrityService(List.of(rule));

        assertThrows(SecurityException.class, () -> service.runAll(null));
        assertEquals(0, rule.runCount);
    }

    @Test
    void disabledAdminCannotRunChecks() {
        FakeRule rule = new FakeRule("Rule A", List.of(), false);
        DataIntegrityService service = new DataIntegrityService(List.of(rule));
        User disabledAdmin = makeUser(User.Role.ADMIN, false);

        assertThrows(SecurityException.class, () -> service.runAll(disabledAdmin));
        assertEquals(0, rule.runCount);
    }

    @Test
    void failingRuleIsReportedAndOtherRulesStillRun() {
        FakeRule broken = new FakeRule("Broken rule", List.of(), true);
        FakeRule working = new FakeRule("Working rule", List.of(issue("Working rule", 5)), false);
        DataIntegrityService service = new DataIntegrityService(List.of(broken, working));

        List<IntegrityIssue> issues = service.runAll(makeUser(User.Role.ADMIN, true));

        // the working rule's finding is still there
        assertTrue(issues.stream().anyMatch(i -> i.ruleName().equals("Working rule") && i.recordId() == 5));
        // the broken rule shows up as a problem, with no technical detail leaking out (US-S05)
        IntegrityIssue failure = issues.stream()
                .filter(i -> i.ruleName().equals("Broken rule"))
                .findFirst().orElseThrow();
        assertFalse(failure.message().isBlank());
        assertFalse(failure.message().contains("secret"));
        assertFalse(failure.message().contains("Exception"));
    }

    // Fake rule: returns fixed issues, counts how often it ran, and can be told to crash
    private static class FakeRule implements IntegrityRule {
        private final String name;
        private final List<IntegrityIssue> issues;
        private final boolean fails;
        int runCount = 0;

        FakeRule(String name, List<IntegrityIssue> issues, boolean fails) {
            this.name = name;
            this.issues = issues;
            this.fails = fails;
        }

        @Override public String getName() { return name; }

        @Override
        public List<IntegrityIssue> check() {
            runCount++;
            if (fails) throw new IllegalStateException("boom: secret database detail");
            return issues;
        }
    }
}