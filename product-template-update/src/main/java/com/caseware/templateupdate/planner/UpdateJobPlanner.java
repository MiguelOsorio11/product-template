package com.caseware.templateupdate.planner;

import java.util.List;

/**
 * Turns "a new version of this template was published, and these engagements use the
 * template" into the minimal set of {@link UpdateJob}s: one per distinct
 * {@code appliedVersion -> latestVersion} transition actually in use. Engagements already
 * on the latest version yield no job; an engagement claiming a version ahead of the latest
 * published one is inconsistent index data and fails loudly.
 */
public interface UpdateJobPlanner {
    List<UpdateJob> plan(String templateId, int latestVersion, List<EngagementRef> engagements);
}
