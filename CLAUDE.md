# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a **meta project** for managing and aligning Philip Helger's Java open-source ecosystem (phax). It is not meant to be released — it contains tooling that operates across sibling Git repositories to check build consistency, generate README files, validate POM versions, create WSDL/XSD files, and more.

The project assumes all related Git repos are checked out as siblings under the same parent directory (`CMeta.GIT_BASE_DIR` resolves to the parent of this project's directory).

## Build Commands

```bash
mvn compile          # Compile
mvn test             # Run all tests
mvn test -Dtest=EProjectTest           # Run a single test class
mvn test -Dtest=EProjectTest#testName  # Run a single test method
```

Uses Maven 3.x with parent POM `com.helger:parent-pom`. JUnit 4 for tests. JDK 25 required (`java.version` in the POM).

## Architecture

### Core: `com.helger.meta.project`

- **`EProject`** — Enum listing all active projects with their metadata (owner, type, version, JDK level, GitHub pages/wiki flags). This is the central registry.
- **`EProjectDeprecated`** — Same structure for deprecated/legacy projects.
- **`ProjectList`** — Aggregates `EProject`, `EProjectDeprecated`, and custom XML-defined projects into a unified lookup.
- **`IProject`** / **`SimpleProject`** — Project interface and its implementation.
- **`EExternalDependency`** — Registry of known external (non-helger) Maven dependencies and their versions. Like `EProject`, an entry may declare `ProjectTail`s: older versions that still run on an older JDK than the latest version (e.g. Eclipse JDT 3.47.0 for Java 17, while 3.48.0 needs Java 25). Constants derived from another constant inherit its tails. `getLatestVersionStringForJDK` returns the tip or the newest compatible tail; `MainCheckPOMArtifactVersions` and `MainUpdatePOMArtifactVersions` use it, so projects on an older JDK are checked against, and bumped to, the tail.

### Tools: `com.helger.meta.tools`

All tools are runnable `Main*` classes (with `public static void main`), not tests. They extend `AbstractProjectMain` and iterate over `ProjectList` entries:

- **`buildsystem/`** — POM version checking, README generation (`MainCreateMetaREADME`), lines-of-code stats, license year updates, Eclipse settings management, required files checks.
- **`buildsystem/bom/`** — Dedicated `<name>-bom` module per multi-module project: `BOMBuilder` (pure logic, deterministic `pom.xml` text, `<modules>` insertion), `MainCreateBOMs` (writes BOM modules, prints missing `EProject` entries, never touches git) and `MainVerifyBOMs` (read-only checks, exit code 1 on errors). Membership: `JAVA_LIBRARY`/`RESOURCES_ONLY` children, overridden per child by `@IsExcludedFromBOM`/`@IsIncludedInBOM`; `@HasNoBOM` opts a root out (used for roots with at most one member). Deployed CLIs, webapps and Maven plugins are deliberately not BOM members; the verifier reports them as info only. An `EProject` entry for a BOM module can only be added once its directory exists, because `SimpleProject` requires the base directory.
- **`github/`** — GitHub Actions workflow tooling: action version checking/updating, workflow YAML creation, and `MainCheckGitHubActionRunStatus` (reports workflows whose file is on the default branch and whose latest completed run there, or from a release, failed; shells out to the logged-in `gh` CLI and overwrites the git-ignored `failed-github-actions.txt` in the meta root), and `MainCheckGitHubWatchStatus` (reports repos the logged-in `gh` user does not watch with "All Activity"; a 404 from `repos/{repo}/subscription` means "not watching").
- **`cmdline/`** — Generates batch/shell scripts and build-all POMs. The generated `mvn_*.sh` scripts and `git_status.sh` accept an optional numeric first argument as the 1-based index of the first project to process (e.g. `./mvn_clean_install.sh 10 -DskipTests=true`); all other arguments are passed on to Maven.
- **`wsdlgen/`** — Reads `.interface` files and generates WSDL/XSD into `generated/`.
- **`codingstyleguide/`** — Validates coding conventions across projects.
- **`translation/`** — Extracts translatable strings.

### Architecture Decision Records: `docs/adr/`

Cross-cutting ADRs of the whole ecosystem, one MADR file `NNNN-kebab-title.md` per decision, indexed in `docs/adr/README.md`. `docs/adr/compliance-checks.md` has one section `## NNNN - <title>` per ADR saying how to check a project against it. The global skills `adr-check` (read-only compliance check) and `adr-audit` (check plus discovery of new ADRs) list the ADR files at run time and take their check rules from that file, so every new ADR needs its index row **and** its check section in the same change. The `comm` command in `docs/adr/README.md` lists ADRs without a check section; its output must be empty. Project-local ADRs live in each project's own `docs/adr/` and can never deactivate a global ADR (ADR-0041).

### Key dependencies

All from `com.helger.commons` (`ph-commons-parent-pom` BOM): `ph-io`, `ph-xml`, `ph-json`, `ph-datetime`. Also uses ASM (`asm-tree`) for bytecode analysis and SLF4J for logging.

## Coding Style

- Hungarian notation for member variables: `s` (String), `n` (int/long), `b` (boolean), `a` (object/array), `e` (enum), `c` (char), `d` (double), `f` (float)
- Instance fields prefixed `m_`, static fields prefixed `s_` (except `static final` constants in UPPER_CASE)
- Interfaces start with `I` + uppercase (e.g. `IProject`), enums with `E`, abstract classes with `Abstract`
- Private methods start with `_` and are never declared `final`
- Collection-returning methods return copies (annotated `@ReturnsMutableCopy`)
- Use `@NonNull`/`@Nullable` (JSpecify) on all non-primitive parameters
- Logger declared as `private static final Logger LOGGER`
- No stream API — use `CollectionHelper` or manual loops
- Use `ICommonsList`, `CommonsArrayList`, etc. (ph-commons collections) instead of raw JDK collections
