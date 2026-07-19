package com.caseware.templateupdate.planner;

import java.util.List;

/**
 * One unit of pipeline work for a template publish: compute the cumulative summary for a
 * single distinct {@code fromVersion -> toVersion} transition, shared by every listed
 * engagement. The expensive extraction + phrasing work runs once per job, not once per
 * engagement.
 */
public record UpdateJob(String templateId, int fromVersion, int toVersion, List<String> engagementIds) {
}
