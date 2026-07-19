package com.caseware.templateupdate.planner;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class GroupingUpdateJobPlanner implements UpdateJobPlanner {

    @Override
    public List<UpdateJob> plan(String templateId, int latestVersion, List<EngagementRef> engagements) {
        Map<Integer, List<String>> engagementsByAppliedVersion = new TreeMap<>();
        for (EngagementRef engagement : engagements) {
            if (engagement.appliedVersion() > latestVersion) {
                throw new IllegalArgumentException(
                        "engagement " + engagement.engagementId() + " has appliedVersion v"
                                + engagement.appliedVersion() + " ahead of latest published v"
                                + latestVersion + " for template " + templateId);
            }
            if (engagement.appliedVersion() == latestVersion) {
                continue; // already up to date: no decision owed, no job
            }
            engagementsByAppliedVersion
                    .computeIfAbsent(engagement.appliedVersion(), version -> new ArrayList<>())
                    .add(engagement.engagementId());
        }

        return engagementsByAppliedVersion.entrySet().stream()
                .map(entry -> new UpdateJob(templateId, entry.getKey(), latestVersion, List.copyOf(entry.getValue())))
                .toList();
    }
}
