package com.caseware.templateupdate.phrasing;

import com.caseware.templateupdate.model.UpdateSkeleton;

/**
 * The seam where a real system calls an LLM (Amazon Bedrock) to turn a factual
 * {@link UpdateSkeleton} into plain-language prose for a non-technical reviewer. Not
 * implemented here — Bedrock is out of scope for this slice; production code plugs a real
 * implementation in behind this interface. Its output is never trusted as-is: every
 * candidate summary must pass {@link PhrasingContractValidator} before being shown to a user.
 */
public interface Phraser {
    String phrase(UpdateSkeleton skeleton);
}
