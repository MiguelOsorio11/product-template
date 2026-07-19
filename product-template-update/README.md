# Product Template Update Awareness — Part 2 Slice

Targeted implementation slice for the Caseware take-home exercise's Part 2. Implements the
deterministic, AWS-independent core of the update-awareness pipeline — not a full
application (see [`../PRODUCT.md`](../PRODUCT.md) for the feature this slice supports, and
[`CLAUDE.md`](CLAUDE.md) for conventions).

## What's here

Raw JSON diff → **extraction** → **cumulative merge** → **phrasing contract validation**.
The actual LLM call (Bedrock) and all AWS infrastructure are explicitly out of scope; the
`Phraser` interface marks that seam without implementing it.

```
src/main/java/com/caseware/templateupdate/
  model/       FieldChange, UpdateSkeleton, RawDiffEntry, RawTemplateDiff, ChangeType, RawChangeType
  extraction/  DiffExtractor + JsonDiffExtractor — raw diff -> UpdateSkeleton
  merge/       CumulativeDiffMerger + ChainedCumulativeDiffMerger — collapse a version chain into one skeleton
  planner/     UpdateJobPlanner + GroupingUpdateJobPlanner — group affected engagements into one job per
               distinct (appliedVersion -> latestVersion) pair (the v2 fan-out unit)
  phrasing/    Phraser (unimplemented Bedrock seam) + PhrasingContractValidator + ValidationResult

src/test/java/com/caseware/templateupdate/
  extraction/, merge/, planner/, phrasing/   one test class per unit above, built test-first
```

Each sub-package owns one responsibility from the pipeline and depends only on `model` —
never on each other — so each unit is understandable and testable in isolation.

## Running the tests

```
mvn test
```

19 tests, all pure JUnit 5 + AssertJ, no AWS credentials or external services required.

## Design notes worth knowing before reading the code

- **`CumulativeDiffMerger`** uses one general per-field before/after state machine rather
  than special-casing "added then removed", "modified twice", etc. — those behaviors fall
  out of the same rule (see `ChainedCumulativeDiffMerger.toNetFieldChange`), and a
  non-contiguous or cross-template chain fails loudly instead of silently merging wrong data.
- **`UpdateJobPlanner`** is the pure-logic core of the v2 architecture improvement:
  summaries are computed once per distinct
  `(templateId, fromVersion -> toVersion)` transition and shared by every engagement on it,
  instead of once per engagement. Up-to-date engagements yield no job; an engagement
  reporting a version ahead of the latest published one fails loudly (inconsistent index data).
- **`PhrasingContractValidator`** only catches hallucinated values that appear in quotes in
  the phrased summary — a deliberate, documented limitation (see its class javadoc), not a
  claim of full NLP-grade fact-checking. A periodic human-review/golden-set loop is the
  complementary control for what this mechanical check can't catch.
