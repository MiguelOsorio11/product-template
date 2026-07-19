# Product Template Update Awareness

## What this is

A feature for Caseware's audit/assurance platform. Accounting firms run their client work
inside **Engagement Files** — the full record of a year's work for one client, built from a
**Product Template** (a versioned, content-team-maintained definition of the procedures,
forms, and structured data for a given audit/assurance product).

Templates keep evolving after an engagement is created — content teams publish updates
roughly weekly per product. Every one of those updates has to be evaluated by the firm:
apply it to each affected engagement, or explicitly decline it. Actually applying the
content is a separate, already-existing capability; this feature is about **making the firm
aware that a decision is owed, and giving them enough context to make it** — nothing more.

## Who uses it and why it matters

- **Practitioners / engagement staff** — need to know, at a glance across hundreds of
  engagements per firm, which ones have a pending template update. Today that requires
  opening each engagement file to check (~1 minute each — not viable at this scale).
- **Firm administrators / reviewers** — need a plain-language summary of *what changed*
  in a pending update, because engagement files are non-technical users' domain: they
  cannot and should not have to read a JSON diff to decide whether a change to an audit
  procedure is safe to apply.
- **Content teams** (indirect beneficiary) — publish updates without needing to know or
  care how individual firms consume them; this feature sits entirely downstream of
  publishing.

This is squarely in Caseware's stated AI framing: augmenting practitioner judgment with
faster context and traceable explanations, not replacing the apply/decline decision itself.

## Core user-facing behaviors

1. **At-a-glance status** — a dashboard view over a firm's engagements showing which have
   a pending template update, kept up to date automatically as new updates are published.
2. **Human-readable change summary** — for any pending update, a plain-language
   explanation of what changed since the version the engagement currently has, suitable
   for a non-technical reviewer to act on.
3. **Accumulation handling** — if several template versions are published before a firm
   gets to a decision, the firm sees *one* consolidated summary of everything that changed
   from their current version to the latest, not a pile of per-version diffs to reconcile
   themselves.
4. **Apply / decline** — the existing decision action, now informed by the summary above.
   (The mechanics of applying template content to an engagement are out of scope here.)

## Non-goals / explicit exclusions

- Applying update content to an engagement file (existing, separate system).
- Any change to how templates are authored or published by content teams.
- Any change to engagement file storage/loading mechanics — those stay exactly as slow
  and as they are; this feature is designed to never sit on that path.

## Success looks like

- Time-to-decision on pending updates drops, because staleness of "what's pending" is no
  longer bounded by manually opening files.
- % of pending updates actively resolved (applied/declined) rather than left stale.
- Reviewers trust the summaries enough to act on them without re-deriving the diff
  themselves — the summary must be factually complete and introduce nothing not actually
  in the underlying diff (a hard trust requirement in a compliance-sensitive domain, not a
  nice-to-have; the extraction/phrasing split exists to enforce it).

## Related documents

- Design documents (v1 and v2, at the repo root) — Part 1 architecture, implementation
  plan, testing, observability, failure modes/tradeoffs; v2 is current and computes
  summaries once per distinct version transition instead of once per engagement.
- `CLAUDE.md` — tech stack and engineering conventions for Part 2.
- `Senior Developer, SE - Take-Home Test (1).pdf` — original exercise brief.
