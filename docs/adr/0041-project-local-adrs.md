---
status: accepted
date: 2026-12-18
decision-makers: Philip Helger
---

# Project-local ADRs live in `docs/adr/` and never deactivate a global ADR

## Context and Problem Statement

The ADRs in `meta` hold only cross-cutting decisions ([ADR-0000](0000-record-architecture-decisions.md)).
Decisions that are bound to one project (e.g. phase4's logger factory or its payload streaming) also
need a record, and tools as well as people must find them in the same place in every project. A
project-local decision must also not quietly override an ecosystem-wide rule; otherwise the global
ADRs would no longer be reliable for any project.

## Considered Options

* **`docs/adr/` in each project, in the MADR format of `meta`, subordinate to the global ADRs.**
* **All decisions in `meta`**, also the project-specific ones.
* **Free choice of location and format per project.**

## Decision Outcome

Chosen option: **`docs/adr/` in each project, subordinate to the global ADRs**, because it keeps
`meta` cross-cutting, gives every project the same well-known location, and keeps the global ADRs
binding everywhere.

* Location: project-local ADRs are in the folder `docs/adr/` at the root of the project's
  repository, one file `NNNN-short-kebab-title.md` per decision, numbered from `0001` within the
  project, with a `README.md` index (number, title, status). They use the MADR template of `meta`
  ([`template.md`](template.md)), including the `status` front matter.
* References: a local ADR refers to a global one as "meta ADR-NNNN"; plain "ADR-NNNN" in a project
  means the local ADR of that project.
* Precedence: the global ADRs in `meta` always apply. A local ADR may add rules, make a global rule
  stricter or more specific for the project, or record decisions the global ADRs do not cover. It
  can **never** deactivate, weaken or create an exception to a global ADR.
* A project that really needs an exception from a global ADR records it in the global ADR itself
  (as an exception in its Decision Outcome, like the multi-result builders in
  [ADR-0020](0020-builder-pattern-ibuilder.md)), or a new global ADR supersedes the old one.
* Decisions that only concern one project are not added to `meta`; the index in
  [`README.md`](README.md) lists known candidates under "Project-specific decisions".

### Consequences

* Good, because local decisions are found in the same place in every project.
* Good, because the global ADRs remain valid for every project, so a compliance check against them
  needs no per-project exception list.
* Bad, because a project that needs an exception has to change `meta` first, which is slower than
  writing a local ADR.
* Bad, because local numbers overlap with global numbers, so references must say "meta ADR-NNNN"
  explicitly.

## More Information

* Examples: phase4 `docs/adr/` (0001 logger creation via `Phase4LoggerFactory`, 0002-0008),
  en16931-validation-rules `docs/adr/`.
* Related: [ADR-0000](0000-record-architecture-decisions.md),
  [ADR-0010](0010-sibling-repo-layout-meta-single-source.md).
