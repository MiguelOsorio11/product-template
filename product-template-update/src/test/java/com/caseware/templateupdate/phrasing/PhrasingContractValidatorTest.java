package com.caseware.templateupdate.phrasing;

import com.caseware.templateupdate.model.ChangeType;
import com.caseware.templateupdate.model.FieldChange;
import com.caseware.templateupdate.model.UpdateSkeleton;
import com.fasterxml.jackson.databind.node.TextNode;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PhrasingContractValidatorTest {

    private final PhrasingContractValidator validator = new PhrasingContractValidator();

    @Test
    void summaryCoveringEveryFieldWithNoStrayQuotesIsValid() {
        UpdateSkeleton skeleton = new UpdateSkeleton("tpl-1", 1, 2, List.of(
                new FieldChange("riskLevel", ChangeType.MODIFIED, new TextNode("low"), new TextNode("high"))
        ));
        String summary = "The riskLevel changed from 'low' to 'high'.";

        ValidationResult result = validator.validate(skeleton, summary);

        assertThat(result.isValid()).isTrue();
        assertThat(result.missingFieldPaths()).isEmpty();
        assertThat(result.hallucinatedValues()).isEmpty();
    }

    @Test
    void summaryOmittingAFieldIsFlaggedAsMissing() {
        UpdateSkeleton skeleton = new UpdateSkeleton("tpl-1", 1, 2, List.of(
                new FieldChange("riskLevel", ChangeType.MODIFIED, new TextNode("low"), new TextNode("high")),
                new FieldChange("dueDate", ChangeType.MODIFIED, new TextNode("2026-01-01"), new TextNode("2026-02-01"))
        ));
        String summary = "The riskLevel changed from 'low' to 'high'.";

        ValidationResult result = validator.validate(skeleton, summary);

        assertThat(result.isValid()).isFalse();
        assertThat(result.missingFieldPaths()).containsExactly("dueDate");
    }

    @Test
    void summaryQuotingAValueNotInTheSkeletonIsFlaggedAsHallucinated() {
        UpdateSkeleton skeleton = new UpdateSkeleton("tpl-1", 1, 2, List.of(
                new FieldChange("riskLevel", ChangeType.MODIFIED, new TextNode("low"), new TextNode("high"))
        ));
        String summary = "The riskLevel changed from 'low' to 'critical'.";

        ValidationResult result = validator.validate(skeleton, summary);

        assertThat(result.isValid()).isFalse();
        assertThat(result.hallucinatedValues()).containsExactly("critical");
    }
}
