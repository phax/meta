---
status: accepted
date: 2016
decision-makers: Philip Helger
---

# Enforce API hygiene with forbidden-apis

## Context and Problem Statement

Certain JDK APIs are unsafe, non-portable, or locale/charset-dependent in ways that cause
subtle bugs (e.g. default-charset `String.getBytes()`, `Unsafe`, reflection into JDK
internals, deprecated APIs) or unnecessarily synchronized (e.g. `ByteArrayInputStream` or
`StringWriter`). Relying on reviewers to catch these across all repositories
does not scale. Enforcement needs to be automated and uniform.

## Considered Options

* **The `forbiddenapis` Maven plugin** with bundled JDK signature sets, configured in the
  shared parent POM.
* **Convention and code review** only.
* **A custom bytecode checker** (the ecosystem already has ASM-based tooling in
  `com.helger.meta.tools.codingstyleguide`).

## Decision Outcome

Chosen option: **`de.thetaphi:forbiddenapis`**, configured centrally so every project
inherits the same bans, because it is a purpose-built, well-maintained plugin with
curated JDK signature bundles, and central configuration guarantees a uniform policy.

The enabled bundled signatures are: `jdk-unsafe`, `jdk-deprecated`, `jdk-reflection`,
`jdk-internal`, `jdk-non-portable`. `jdk-system-out` is intentionally **not** enabled
(left commented out), so `System.out`/`System.err` usage is permitted.

Update (state of `com.helger:parent-pom` 3.2.0):

* The shared parent POM has also enabled `jdk-system-out` since parent-pom 1.8.3 (2016), so
  `System.out`/`System.err` fail the check in every project that runs it; use a logger
  instead. Only the `meta` project's own [`pom.xml`](../../pom.xml) still leaves it commented out.
* The parent POM configures the plugin only in `<pluginManagement>`. Every project with a
  `com.helger` Maven group ID (including sub-groups such as `com.helger.phive`) activates it in
  `<build><plugins>` of its **root POM** (as ph-commons, ph-web and phase4 do), together with the
  signatures of `com.helger:ph-forbidden-apis` (`forbidden-apis-java9.txt`), so that every module
  is checked, including modules added later. Activating it only in single modules is not enough,
  and a project that does not declare the plugin there is not checked at all.
* Class `<excludes>` are allowed only for unavoidable cases, e.g. classes using
  `java.security.Provider` (it extends `java.util.Properties`), tests using the JDK HTTP server
  (`com.sun.net.httpserver`) or third-party types that extend a forbidden class. Every group of
  excludes carries an XML comment with the reason.

### Consequences

* Good, because unsafe/non-portable/deprecated API usage fails the build automatically
  and consistently everywhere.
* Good, because the policy lives in one shared place and evolves in lockstep across
  repos.
* Bad, because legitimate uses of a flagged API require explicit per-site suppression.
* Neutral, because `jdk-system-out` being off means console output is not caught by this
  tool (a deliberate allowance). Superseded in practice: the parent POM enables it (see
  Decision Outcome).
* Bad, because the check only runs where a project activates the plugin, so a missing
  activation silently disables it.

## More Information

* [`pom.xml`](../../pom.xml) — `forbiddenapis` plugin management with the enabled
  `bundledSignatures` (the `meta` project mirrors the parent-POM policy locally).
* phase4 root `pom.xml`: activation in `<build><plugins>` with commented class excludes.
* State on 2026-12-19: of about 100 sibling `com.helger` projects, 14 activate the plugin in
  the root POM (e.g. ph-commons, phase4), 3 only in single modules (jcodemodel, ph-pdf-layout,
  phive) and the others not at all (e.g. ph-css, ph-ubl, ph-schematron, ph-oton, phoss-smp).
* A `./mvn_clean_install_forbiddenapis.sh` variant runs the check across all repos
  (see [`DevelopmentProcess.md`](../../DevelopmentProcess.md)).
* Refinement (2026-12-19): typical reasoned excludes in the ph-commons root `pom.xml` - classes using
  `java.util.Properties` or `java.security.Provider` (key store and digest classes), the CLI
  `HelpFormatter` that prints to `System.out`, `PDTFactory` (a deprecated `TimeZone` method) and
  classes that implement string replacement themselves. The banned APIs and their replacements
  are recorded in [ADR-0043](0043-replacements-for-banned-jdk-apis.md).
* Refinement (2026-12-19): charsets are always passed explicitly (as `@NonNull Charset` parameters or
  `DEFAULT_*_CHARSET` constants); `Charset.defaultCharset ()` appears only in ph-commons
  `com.helger.base.system.SystemHelper`, which reports the platform default.
