package com.caseware.templateupdate.model;

import java.util.List;

/** The raw JSON diff for one template's version transition, as supplied by the upstream diffing capability. */
public record RawTemplateDiff(String templateId, int fromVersion, int toVersion, List<RawDiffEntry> entries) {
}
