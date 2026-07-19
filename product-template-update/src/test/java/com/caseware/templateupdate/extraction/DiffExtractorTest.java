package com.caseware.templateupdate.extraction;

import com.caseware.templateupdate.model.ChangeType;
import com.caseware.templateupdate.model.FieldChange;
import com.caseware.templateupdate.model.RawChangeType;
import com.caseware.templateupdate.model.RawDiffEntry;
import com.caseware.templateupdate.model.RawTemplateDiff;
import com.caseware.templateupdate.model.UpdateSkeleton;
import com.fasterxml.jackson.databind.node.TextNode;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DiffExtractorTest {

    private final DiffExtractor extractor = new JsonDiffExtractor();

    @Test
    void extractsSingleModifiedField() {
        RawTemplateDiff rawDiff = new RawTemplateDiff(
                "tpl-123", 1, 2,
                List.of(new RawDiffEntry("/section/riskLevel", RawChangeType.MODIFIED,
                        new TextNode("low"), new TextNode("high")))
        );

        UpdateSkeleton skeleton = extractor.extract(rawDiff);

        assertThat(skeleton.templateId()).isEqualTo("tpl-123");
        assertThat(skeleton.fromVersion()).isEqualTo(1);
        assertThat(skeleton.toVersion()).isEqualTo(2);
        assertThat(skeleton.changes()).containsExactly(
                new FieldChange("/section/riskLevel", ChangeType.MODIFIED,
                        new TextNode("low"), new TextNode("high"))
        );
    }

    @Test
    void extractsAddedFieldWithNullOldValue() {
        RawTemplateDiff rawDiff = new RawTemplateDiff(
                "tpl-123", 1, 2,
                List.of(new RawDiffEntry("/section/newCheckbox", RawChangeType.ADDED,
                        null, new TextNode("required")))
        );

        UpdateSkeleton skeleton = extractor.extract(rawDiff);

        assertThat(skeleton.changes()).containsExactly(
                new FieldChange("/section/newCheckbox", ChangeType.ADDED, null, new TextNode("required"))
        );
    }

    @Test
    void extractsRemovedFieldWithNullNewValue() {
        RawTemplateDiff rawDiff = new RawTemplateDiff(
                "tpl-123", 1, 2,
                List.of(new RawDiffEntry("/section/oldCheckbox", RawChangeType.REMOVED,
                        new TextNode("required"), null))
        );

        UpdateSkeleton skeleton = extractor.extract(rawDiff);

        assertThat(skeleton.changes()).containsExactly(
                new FieldChange("/section/oldCheckbox", ChangeType.REMOVED, new TextNode("required"), null)
        );
    }

    @Test
    void extractsMultipleFieldsPreservingOrder() {
        RawTemplateDiff rawDiff = new RawTemplateDiff(
                "tpl-123", 1, 2,
                List.of(
                        new RawDiffEntry("/a", RawChangeType.ADDED, null, new TextNode("x")),
                        new RawDiffEntry("/b", RawChangeType.MODIFIED, new TextNode("y1"), new TextNode("y2")),
                        new RawDiffEntry("/c", RawChangeType.REMOVED, new TextNode("z"), null)
                )
        );

        UpdateSkeleton skeleton = extractor.extract(rawDiff);

        assertThat(skeleton.changes()).containsExactly(
                new FieldChange("/a", ChangeType.ADDED, null, new TextNode("x")),
                new FieldChange("/b", ChangeType.MODIFIED, new TextNode("y1"), new TextNode("y2")),
                new FieldChange("/c", ChangeType.REMOVED, new TextNode("z"), null)
        );
    }
}
