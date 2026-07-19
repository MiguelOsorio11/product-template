package com.caseware.templateupdate.phrasing;

import com.caseware.templateupdate.model.FieldChange;
import com.caseware.templateupdate.model.UpdateSkeleton;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Automated half of the phrasing-layer contract test: checks a candidate LLM-phrased
 * summary against the deterministic {@link UpdateSkeleton} it was derived from, without
 * trusting the LLM's output as-is.
 *
 * <p><b>Known limitation:</b> hallucination detection here only catches values the summary
 * places in quotes that don't match any skeleton value — a deliberately simple, mechanical
 * heuristic, not a semantic/NLP check. It will not catch a hallucinated fact stated without
 * quotes. This is a real, current gap in an automated sense; a periodic LLM-quality eval
 * loop (human review + golden-set feedback) is the complementary control for what this
 * mechanical check cannot catch.
 */
public final class PhrasingContractValidator {

    private static final Pattern QUOTED_VALUE = Pattern.compile("['\"]([^'\"]+)['\"]");

    public ValidationResult validate(UpdateSkeleton skeleton, String phrasedSummary) {
        String normalizedSummary = phrasedSummary.toLowerCase(Locale.ROOT);

        List<String> missingFieldPaths = new ArrayList<>();
        Set<String> knownValues = new HashSet<>();
        for (FieldChange change : skeleton.changes()) {
            if (!normalizedSummary.contains(change.fieldPath().toLowerCase(Locale.ROOT))) {
                missingFieldPaths.add(change.fieldPath());
            }
            addValueText(knownValues, change.oldValue());
            addValueText(knownValues, change.newValue());
        }

        List<String> hallucinatedValues = new ArrayList<>();
        Matcher matcher = QUOTED_VALUE.matcher(phrasedSummary);
        while (matcher.find()) {
            String quoted = matcher.group(1);
            if (!knownValues.contains(quoted.toLowerCase(Locale.ROOT))) {
                hallucinatedValues.add(quoted);
            }
        }

        return new ValidationResult(missingFieldPaths, hallucinatedValues);
    }

    private void addValueText(Set<String> knownValues, com.fasterxml.jackson.databind.JsonNode value) {
        if (value != null) {
            knownValues.add(value.asText().toLowerCase(Locale.ROOT));
        }
    }
}
