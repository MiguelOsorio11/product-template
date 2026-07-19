package com.caseware.templateupdate.merge;

import com.caseware.templateupdate.model.ChangeType;
import com.caseware.templateupdate.model.FieldChange;
import com.caseware.templateupdate.model.UpdateSkeleton;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ChainedCumulativeDiffMerger implements CumulativeDiffMerger {

    /** Net state of one field across the whole chain: its value before v1 and its value as of the current point. */
    private static final class FieldState {
        final boolean baselinePresent;
        final JsonNode baselineValue;
        boolean currentPresent;
        JsonNode currentValue;

        FieldState(boolean baselinePresent, JsonNode baselineValue, boolean currentPresent, JsonNode currentValue) {
            this.baselinePresent = baselinePresent;
            this.baselineValue = baselineValue;
            this.currentPresent = currentPresent;
            this.currentValue = currentValue;
        }
    }

    @Override
    public UpdateSkeleton merge(List<UpdateSkeleton> chain) {
        if (chain.isEmpty()) {
            throw new IllegalArgumentException("cannot merge an empty diff chain");
        }
        if (chain.size() == 1) {
            return chain.get(0);
        }

        validateContiguous(chain);

        Map<String, FieldState> states = new LinkedHashMap<>();
        for (UpdateSkeleton skeleton : chain) {
            for (FieldChange change : skeleton.changes()) {
                FieldState state = states.get(change.fieldPath());
                if (state == null) {
                    states.put(change.fieldPath(), fromFirstChange(change));
                } else {
                    applySubsequentChange(state, change);
                }
            }
        }

        List<FieldChange> netChanges = states.entrySet().stream()
                .map(entry -> toNetFieldChange(entry.getKey(), entry.getValue()))
                .filter(java.util.Objects::nonNull)
                .toList();

        UpdateSkeleton first = chain.get(0);
        UpdateSkeleton last = chain.get(chain.size() - 1);
        return new UpdateSkeleton(first.templateId(), first.fromVersion(), last.toVersion(), netChanges);
    }

    private void validateContiguous(List<UpdateSkeleton> chain) {
        String templateId = chain.get(0).templateId();
        for (int i = 0; i < chain.size(); i++) {
            UpdateSkeleton skeleton = chain.get(i);
            if (!skeleton.templateId().equals(templateId)) {
                throw new IllegalArgumentException(
                        "diff chain mixes templateIds: " + templateId + " and " + skeleton.templateId());
            }
            if (i > 0) {
                UpdateSkeleton previous = chain.get(i - 1);
                if (skeleton.fromVersion() != previous.toVersion()) {
                    throw new IllegalArgumentException(
                            "non-contiguous diff chain: " + previous.templateId() + " v" + previous.fromVersion()
                                    + "->v" + previous.toVersion() + " followed by v" + skeleton.fromVersion()
                                    + "->v" + skeleton.toVersion());
                }
            }
        }
    }

    private FieldState fromFirstChange(FieldChange change) {
        return switch (change.type()) {
            case ADDED -> new FieldState(false, null, true, change.newValue());
            case REMOVED -> new FieldState(true, change.oldValue(), false, null);
            case MODIFIED -> new FieldState(true, change.oldValue(), true, change.newValue());
        };
    }

    private void applySubsequentChange(FieldState state, FieldChange change) {
        switch (change.type()) {
            case ADDED, MODIFIED -> {
                state.currentPresent = true;
                state.currentValue = change.newValue();
            }
            case REMOVED -> {
                state.currentPresent = false;
                state.currentValue = null;
            }
        }
    }

    private FieldChange toNetFieldChange(String fieldPath, FieldState state) {
        if (!state.baselinePresent && !state.currentPresent) {
            return null; // added then removed within the chain: nets to no-op
        }
        if (!state.baselinePresent) {
            return new FieldChange(fieldPath, ChangeType.ADDED, null, state.currentValue);
        }
        if (!state.currentPresent) {
            return new FieldChange(fieldPath, ChangeType.REMOVED, state.baselineValue, null);
        }
        if (state.baselineValue.equals(state.currentValue)) {
            return null; // round-tripped back to the original value: nets to no-op
        }
        return new FieldChange(fieldPath, ChangeType.MODIFIED, state.baselineValue, state.currentValue);
    }
}
