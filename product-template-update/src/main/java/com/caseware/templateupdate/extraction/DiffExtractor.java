package com.caseware.templateupdate.extraction;

import com.caseware.templateupdate.model.RawTemplateDiff;
import com.caseware.templateupdate.model.UpdateSkeleton;

/**
 * Deterministically converts a raw JSON diff between two template versions into a
 * structured {@link UpdateSkeleton} of facts. No LLM involvement — this is the
 * traceable, fact-only half of the extraction/phrasing split.
 */
public interface DiffExtractor {
    UpdateSkeleton extract(RawTemplateDiff rawDiff);
}
