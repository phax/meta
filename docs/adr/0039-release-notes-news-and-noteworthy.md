---
status: accepted
date: TODO — long-standing convention
decision-makers: Philip Helger
---

# Release notes in "News and noteworthy", maintained with every change

## Context and Problem Statement

Users of the libraries need to know what changed in a release before they update. Release notes
written only at release time are incomplete, because the details of earlier changes are forgotten
by then. A generated list of commit messages is too coarse and not written for users.

## Considered Options

* **A hand-written "News and noteworthy" list per version, updated in the same change as the code.**
* **GitHub release notes** written at release time.
* **A changelog generated from commit messages.**

## Decision Outcome

Chosen option: **hand-written "News and noteworthy", updated with every change**, because the
person making the change knows best what a user has to know about it, and the list is complete
when the release happens.

* Location: the wiki page `News-and-noteworthy` when the project has a GitHub wiki (checked out as
  the sibling `../<project>.wiki`), otherwise the `# News and noteworthy` section of the project's
  `README.md`.
* Every change to a library adds a bullet to the entry of the upcoming version. The entry of a
  version that is not yet released is titled `vX.Y.Z - work in progress`; on release, "work in
  progress" is replaced by the release date (`vX.Y.Z - YYYY-MM-DD`).
* When a new version is started, its entry is created with "work in progress".
* Bullets are written for users: what changed and what it means for them, with issue links.
  Breaking changes are also listed in the migration guide (see
  [ADR-0038](0038-deprecation-and-breaking-change-policy.md)).
* Every sentence of a bullet starts on a new line, with the continuation lines indented to the
  bullet text.
  GitHub renders a single line break as a space, so the output is unchanged, and diffs show the
  changed sentences.
  Abbreviations (`e.g.`, `incl.`, `resp.`), version numbers and code do not end a sentence.
  Table rows, headings and links stay on one line, and no line may start with Markdown block syntax
  (`#`, `>`, `-`, `*`, `+`, `1.`, `|`).

### Consequences

* Good, because release notes are complete and accurate at release time.
* Good, because users can read upcoming changes before the release.
* Bad, because every change touches one more file (and, for wiki projects, one more repository).
* Bad, because wiki and README locations differ between projects.

## More Information

* `README.md` "News and noteworthy" in about 80 projects (e.g. ph-commons, peppol-commons,
  ph-schematron); wiki page `News-and-noteworthy` in phase4, phoss-ap, phoss-smp and others.
* Related: [ADR-0038](0038-deprecation-and-breaking-change-policy.md).
