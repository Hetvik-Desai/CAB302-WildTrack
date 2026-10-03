package com.wildtrack.service.integrity;

/**
 * One problem found by an integrity check.
 *
 * @param ruleName name of the rule that found it
 * @param recordId id of the offending record (0 if not tied to one record)
 * @param message plain-language description for the admin
 */
public record IntegrityIssue(String ruleName, int recordId, String message) { }