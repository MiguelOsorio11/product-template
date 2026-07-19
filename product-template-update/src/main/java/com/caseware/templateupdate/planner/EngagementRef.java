package com.caseware.templateupdate.planner;

/**
 * One engagement affected by a template publish, as read from the engagement index:
 * its id and the template version it currently has applied. Deliberately carries no
 * engagement content — planning never loads an engagement file.
 */
public record EngagementRef(String engagementId, int appliedVersion) {
}
