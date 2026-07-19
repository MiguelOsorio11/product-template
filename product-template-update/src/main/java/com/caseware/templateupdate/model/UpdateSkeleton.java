package com.caseware.templateupdate.model;

import java.util.List;

/**
 * The deterministic, factual output of diff extraction (and of cumulative merging) for a
 * single template's version transition. Contains facts only — no prose. This is the
 * contract handed to the (out-of-scope) phrasing layer, and independently checkable via
 * {@link com.caseware.templateupdate.phrasing.PhrasingContractValidator}.
 */
public record UpdateSkeleton(String templateId, int fromVersion, int toVersion, List<FieldChange> changes) {
}
