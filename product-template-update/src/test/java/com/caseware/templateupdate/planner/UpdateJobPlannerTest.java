package com.caseware.templateupdate.planner;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UpdateJobPlannerTest {

    private final UpdateJobPlanner planner = new GroupingUpdateJobPlanner();

    @Test
    void engagementsSharingAnAppliedVersionCollapseIntoOneJob() {
        List<UpdateJob> jobs = planner.plan("tpl-1", 3, List.of(
                new EngagementRef("eng-a", 2),
                new EngagementRef("eng-b", 2),
                new EngagementRef("eng-c", 2)
        ));

        assertThat(jobs).containsExactly(
                new UpdateJob("tpl-1", 2, 3, List.of("eng-a", "eng-b", "eng-c"))
        );
    }

    @Test
    void mixedAppliedVersionsYieldOneJobPerDistinctVersionOrderedAscending() {
        List<UpdateJob> jobs = planner.plan("tpl-1", 4, List.of(
                new EngagementRef("eng-behind", 1),
                new EngagementRef("eng-recent", 3),
                new EngagementRef("eng-also-behind", 1)
        ));

        assertThat(jobs).containsExactly(
                new UpdateJob("tpl-1", 1, 4, List.of("eng-behind", "eng-also-behind")),
                new UpdateJob("tpl-1", 3, 4, List.of("eng-recent"))
        );
    }

    @Test
    void engagementAlreadyOnLatestVersionYieldsNoJob() {
        List<UpdateJob> jobs = planner.plan("tpl-1", 3, List.of(
                new EngagementRef("eng-current", 3),
                new EngagementRef("eng-behind", 2)
        ));

        assertThat(jobs).containsExactly(
                new UpdateJob("tpl-1", 2, 3, List.of("eng-behind"))
        );
    }

    @Test
    void noAffectedEngagementsYieldsNoJobs() {
        assertThat(planner.plan("tpl-1", 3, List.of())).isEmpty();
    }

    @Test
    void engagementAheadOfLatestPublishedVersionThrows() {
        assertThatThrownBy(() -> planner.plan("tpl-1", 3, List.of(new EngagementRef("eng-x", 5))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("eng-x")
                .hasMessageContaining("ahead of latest published");
    }
}
