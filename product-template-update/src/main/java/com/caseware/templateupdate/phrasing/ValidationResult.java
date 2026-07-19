package com.caseware.templateupdate.phrasing;

import java.util.List;

/**
 * Outcome of checking a candidate phrased summary against its
 * {@link com.caseware.templateupdate.model.UpdateSkeleton}.
 *
 * @param missingFieldPaths field paths present in the skeleton but not referenced anywhere in the summary
 * @param hallucinatedValues quoted values in the summary that do not correspond to any value in the skeleton
 */
public record ValidationResult(List<String> missingFieldPaths, List<String> hallucinatedValues) {
    public boolean isValid() {
        return missingFieldPaths.isEmpty() && hallucinatedValues.isEmpty();
    }
}
