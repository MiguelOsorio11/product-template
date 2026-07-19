# CLAUDE.md — Engineering Conventions (Part 2: Targeted Implementation)

Tech-stack and conventions for code in this repo. Business/product context lives in
`PRODUCT.md`; architecture decisions live in the design document at the repo root. This
file is about how code here should be written, not why the feature exists.

## Tech stack

- **Language**: Java 21 (LTS, Amazon Corretto).
- **Cloud**: AWS (Caseware is an AWS shop — full service map: EventBridge, Step Functions,
  Lambda, DynamoDB, S3, API Gateway, Bedrock, SQS/CloudWatch).
  Part 2 code targets the **pure business logic** — the highest-value, AWS-independent
  unit-test surface — and does not stand up real AWS infrastructure.
- **Build**: Maven (`pom.xml`), single module under `product-template-update/`.
- **Testing**: JUnit 5 + AssertJ for assertions. No mocking framework needed for this slice
  — the code under test is pure functions/value objects with no I/O.
- **AWS SDK**: v2 (`software.amazon.awssdk`), only if/when a slice needs to talk to a real
  AWS service — not needed for the current pure-logic slice.
- **JSON**: Jackson (`jackson-databind`) for any structured JSON diff modeling.

## Project layout

```
product-template-update/
  pom.xml
  README.md
  src/main/java/com/caseware/templateupdate/
    model/       — value objects shared across units (FieldChange, UpdateSkeleton, raw-diff types)
    extraction/  — DiffExtractor: raw JSON diff -> UpdateSkeleton
    merge/       — CumulativeDiffMerger: collapses a chain of skeletons into one
    planner/     — UpdateJobPlanner: groups affected engagements into one job per distinct
                   version transition (the v2 fan-out unit)
    phrasing/    — Phraser seam (Bedrock, unimplemented) + PhrasingContractValidator
  src/test/java/com/caseware/templateupdate/
    extraction/, merge/, planner/, phrasing/  — mirrors the main layout, one test class per unit
```

Package root: `com.caseware.templateupdate`, one sub-package per responsibility. `model`
has no dependency on the others; `extraction`, `merge`, `planner`, and `phrasing` each
depend only on `model` (not on each other).

## What Part 2 actually implements

The pipeline for a published template update is:
raw JSON diff → **deterministic extraction** (structured factual skeleton) →
**cumulative collapsing** across accumulated versions → **LLM phrasing** (Bedrock, out of
scope for this slice — stubbed/mocked as an interface boundary).

Part 2 targets the deterministic, testable core of that pipeline:

1. **Diff extraction** — raw JSON diff → structured `UpdateSkeleton` (facts only, no prose).
2. **Cumulative merge** — collapse a chain of per-version diffs (`v1→v2`, `v2→v3`, ...) into
   a single `v1→v3` skeleton, matching the actual decision point a user faces (one
   apply/decline against the current state).
3. **Job planning** — group the engagements affected by a publish into one job per distinct
   `(appliedVersion -> latestVersion)` transition, so the expensive extraction + phrasing
   work runs once per transition instead of once per engagement (the v2 improvement).
4. **Phrasing contract validation** — given a skeleton and a candidate phrased summary
   (the LLM's output, supplied as plain input here — no real Bedrock call), verify the
   summary references every fact in the skeleton and introduces nothing not in it. This is
   the automated half of the phrasing-layer contract tests; it
   is the boundary where a real system would call Bedrock, but here Bedrock is treated as
   an external, untrusted-until-verified black box behind a narrow interface.

**Not implemented** (explicitly out of scope, per the exercise brief and design doc):
applying update content to an engagement, AWS infrastructure/IaC, the actual Bedrock call,
DynamoDB/S3 access code, API Gateway handlers. The interfaces are written so those are
obvious, swappable seams (e.g., a real `Phraser` implementation would call Bedrock behind
the same interface a test fake implements here).

## Code conventions

- **Favor immutable value objects** (Java records) for diff/skeleton data — these are
  data-in-data-out contracts, not behavior-bearing objects.
- **No new facts rule is enforced in code, not just prose**: the phrasing-contract validator
  is a real, testable function — not a comment saying "the LLM shouldn't hallucinate."
- **Interfaces over concrete AWS types** at every seam that would touch AWS in production
  (e.g. a `Phraser` interface, not a direct Bedrock client call) — keeps the slice testable
  without AWS credentials/localstack and mirrors the actual production seam.
- Keep methods small and total (no silent partial handling of diff shapes) — invalid/
  unrecognized diff shapes should fail loudly (throw), not be silently dropped, given the
  compliance context.

## Testing approach (per the `/tdd` workflow)

- Write tests first for each pure-logic unit above, driven by the contracts, not the
  implementation.
- Cover: single-version diffs, multi-version accumulation (including a field changed twice
  netting to a single net change, and a field added-then-removed netting to no-op),
  conflicting/edge-case diff shapes, and the phrasing-contract validator's both failure
  modes (missing a fact, inventing a fact).
- Run tests with `mvn test` from `product-template-update/`.
