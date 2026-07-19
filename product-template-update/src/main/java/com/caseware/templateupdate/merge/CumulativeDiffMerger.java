package com.caseware.templateupdate.merge;

import com.caseware.templateupdate.model.UpdateSkeleton;

import java.util.List;

/**
 * Collapses an ordered chain of per-version {@link UpdateSkeleton}s (v1→v2, v2→v3, ...)
 * for the same template into a single v1→vN skeleton, matching the actual decision point a
 * user faces when several template updates have accumulated: one apply/decline against the
 * current state, not a pile of per-version diffs.
 */
public interface CumulativeDiffMerger {
    UpdateSkeleton merge(List<UpdateSkeleton> chain);
}
