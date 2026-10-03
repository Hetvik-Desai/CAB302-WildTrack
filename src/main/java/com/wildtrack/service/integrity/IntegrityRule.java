package com.wildtrack.service.integrity;

import java.util.List;

/**
 * One data-integrity check (US-A11). Each rule is its own class, so a new check
 * can be added without changing DataIntegrityService.
 */
public interface IntegrityRule {

    /** Short name shown to the admin next to each problem. */
    String getName();

    /** Looks for problems and returns them; an empty list means the data is fine. */
    List<IntegrityIssue> check();
}