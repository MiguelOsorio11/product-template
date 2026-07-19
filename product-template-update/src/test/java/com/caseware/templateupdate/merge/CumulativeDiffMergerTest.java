package com.caseware.templateupdate.merge;

import com.caseware.templateupdate.model.ChangeType;
import com.caseware.templateupdate.model.FieldChange;
import com.caseware.templateupdate.model.UpdateSkeleton;
import com.fasterxml.jackson.databind.node.TextNode;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CumulativeDiffMergerTest {

    private final CumulativeDiffMerger merger = new ChainedCumulativeDiffMerger();

    @Test
    void singleSkeletonChainPassesThroughUnchanged() {
        UpdateSkeleton v1ToV2 = new UpdateSkeleton("tpl-1", 1, 2, List.of(
                new FieldChange("/a", ChangeType.MODIFIED, new TextNode("old"), new TextNode("new"))
        ));

        UpdateSkeleton merged = merger.merge(List.of(v1ToV2));

        assertThat(merged).isEqualTo(v1ToV2);
    }

    @Test
    void fieldModifiedTwiceNetsToOriginalOldAndFinalNewValue() {
        UpdateSkeleton v1ToV2 = new UpdateSkeleton("tpl-1", 1, 2, List.of(
                new FieldChange("/a", ChangeType.MODIFIED, new TextNode("v1"), new TextNode("v2"))
        ));
        UpdateSkeleton v2ToV3 = new UpdateSkeleton("tpl-1", 2, 3, List.of(
                new FieldChange("/a", ChangeType.MODIFIED, new TextNode("v2"), new TextNode("v3"))
        ));

        UpdateSkeleton merged = merger.merge(List.of(v1ToV2, v2ToV3));

        assertThat(merged.templateId()).isEqualTo("tpl-1");
        assertThat(merged.fromVersion()).isEqualTo(1);
        assertThat(merged.toVersion()).isEqualTo(3);
        assertThat(merged.changes()).containsExactly(
                new FieldChange("/a", ChangeType.MODIFIED, new TextNode("v1"), new TextNode("v3"))
        );
    }

    @Test
    void fieldAddedThenRemovedNetsToNoOp() {
        UpdateSkeleton v1ToV2 = new UpdateSkeleton("tpl-1", 1, 2, List.of(
                new FieldChange("/a", ChangeType.ADDED, null, new TextNode("v2"))
        ));
        UpdateSkeleton v2ToV3 = new UpdateSkeleton("tpl-1", 2, 3, List.of(
                new FieldChange("/a", ChangeType.REMOVED, new TextNode("v2"), null)
        ));

        UpdateSkeleton merged = merger.merge(List.of(v1ToV2, v2ToV3));

        assertThat(merged.changes()).isEmpty();
    }

    @Test
    void fieldAddedThenModifiedNetsToSingleAddedWithFinalValue() {
        UpdateSkeleton v1ToV2 = new UpdateSkeleton("tpl-1", 1, 2, List.of(
                new FieldChange("/a", ChangeType.ADDED, null, new TextNode("v2"))
        ));
        UpdateSkeleton v2ToV3 = new UpdateSkeleton("tpl-1", 2, 3, List.of(
                new FieldChange("/a", ChangeType.MODIFIED, new TextNode("v2"), new TextNode("v3"))
        ));

        UpdateSkeleton merged = merger.merge(List.of(v1ToV2, v2ToV3));

        assertThat(merged.changes()).containsExactly(
                new FieldChange("/a", ChangeType.ADDED, null, new TextNode("v3"))
        );
    }

    @Test
    void fieldTouchedOnlyOnceInChainPassesThroughUnchanged() {
        UpdateSkeleton v1ToV2 = new UpdateSkeleton("tpl-1", 1, 2, List.of(
                new FieldChange("/onlyInFirstHop", ChangeType.MODIFIED, new TextNode("old"), new TextNode("new"))
        ));
        UpdateSkeleton v2ToV3 = new UpdateSkeleton("tpl-1", 2, 3, List.of());

        UpdateSkeleton merged = merger.merge(List.of(v1ToV2, v2ToV3));

        assertThat(merged.changes()).containsExactly(
                new FieldChange("/onlyInFirstHop", ChangeType.MODIFIED, new TextNode("old"), new TextNode("new"))
        );
    }

    @Test
    void nonContiguousVersionGapThrows() {
        UpdateSkeleton v1ToV2 = new UpdateSkeleton("tpl-1", 1, 2, List.of());
        UpdateSkeleton v3ToV4 = new UpdateSkeleton("tpl-1", 3, 4, List.of());

        assertThatThrownBy(() -> merger.merge(List.of(v1ToV2, v3ToV4)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("non-contiguous");
    }

    @Test
    void mismatchedTemplateIdThrows() {
        UpdateSkeleton v1ToV2 = new UpdateSkeleton("tpl-1", 1, 2, List.of());
        UpdateSkeleton v2ToV3 = new UpdateSkeleton("tpl-2", 2, 3, List.of());

        assertThatThrownBy(() -> merger.merge(List.of(v1ToV2, v2ToV3)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("templateId");
    }
}
