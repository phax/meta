---
status: accepted
date: TODO — long-standing convention
decision-makers: Philip Helger
---

# Every Maven multi-module project has a BOM module

## Context and Problem Statement

Applications use several modules of the same project (e.g. phase4-lib together with a profile and
a client module). Declaring the version on each dependency separately invites version mismatches
between modules of the same project, which lead to `NoSuchMethodError`s and similar runtime
failures.

## Considered Options

* **A BOM submodule** (`<project>-bom`, packaging `pom`) that lists all library artefacts of the
  project in its `<dependencyManagement>`.
* **No BOM** - users declare every version themselves.
* **Use the parent POM as BOM**.

## Decision Outcome

Chosen option: **a BOM submodule**, because importing one BOM aligns all modules of a project with
a single version, and it does not drag in the build configuration of a parent POM.

* Every Maven multi-module project that publishes more than one library artefact has a submodule
  `<project>-bom` that is released together with the other modules.
* The BOM lists every published library artefact of the project; test-only, example and webapp
  modules are not listed.
* The BOM is kept up to date in the same change that adds, renames or removes a library module.
* Single-module projects and parent-POM-only projects need no BOM.

### Consequences

* Good, because users import one BOM and get consistent versions for all modules.
* Good, because the BOM documents which artefacts are public.
* Bad, because a new module that is forgotten in the BOM is not detected by the build.

## More Information

* Examples: ph-commons `ph-commons-bom`, phase4 `phase4-bom`, ph-telemetry `ph-telemetry-bom`,
  peppol-commons, ph-oton, ph-web.
* Related: [ADR-0010](0010-sibling-repo-layout-meta-single-source.md).
