package com.caseware.templateupdate.extraction;

import com.caseware.templateupdate.model.ChangeType;
import com.caseware.templateupdate.model.FieldChange;
import com.caseware.templateupdate.model.RawDiffEntry;
import com.caseware.templateupdate.model.RawTemplateDiff;
import com.caseware.templateupdate.model.UpdateSkeleton;

import java.util.List;
import java.util.stream.Collectors;

public final class JsonDiffExtractor implements DiffExtractor {
    @Override
    public UpdateSkeleton extract(RawTemplateDiff rawDiff) {
        List<FieldChange> changes = rawDiff.entries().stream()
                .map(this::toFieldChange)
                .collect(Collectors.toList());

        return new UpdateSkeleton(rawDiff.templateId(), rawDiff.fromVersion(), rawDiff.toVersion(), changes);
    }

    private FieldChange toFieldChange(RawDiffEntry entry) {
        ChangeType type = switch (entry.type()) {
            case ADDED -> ChangeType.ADDED;
            case REMOVED -> ChangeType.REMOVED;
            case MODIFIED -> ChangeType.MODIFIED;
        };
        return new FieldChange(entry.fieldPath(), type, entry.oldValue(), entry.newValue());
    }
}
