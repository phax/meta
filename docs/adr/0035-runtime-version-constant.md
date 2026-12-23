---
status: accepted
date: TODO — long-standing convention; the shared loader `BuildVersionInfo` arrived with ph-commons 12.9.2 (2026-12)
decision-makers: Philip Helger
---

# Every library exposes its own version at runtime (`C<Project>Version`)

## Context and Problem Statement

Applications combine many phax libraries, often in different versions than the ones a library was
built against. Support requests, log files and status pages need to show exactly which version of
each library is running, without relying on the JAR file name or `META-INF/MANIFEST.MF` (both get
lost in shaded, repackaged or IDE classpaths). Each project used to solve this differently (getters,
constants with different names, or nothing at all).

## Considered Options

* **A Maven-filtered `<artifact>-version.properties` plus a constant class `C<Project>Version`** in
  the lowest module of the project.
* **`Package.getImplementationVersion ()`** from the JAR manifest.
* **No runtime version** - rely on the build tool and the deployed file names.

## Decision Outcome

Chosen option: **filtered properties file plus `C<Project>Version`**, because it works on every
classpath (also unpacked and in the IDE after a build), needs no manifest configuration and gives
one uniform way to ask any library for its version.

* `src/main/resources/<artifactId>-version.properties` (licence header, then
  `version=${project.version}` and `timestamp=${maven.build.timestamp}`) in the lowest module all
  other modules depend on (without such a module: in the main module, see below). That module's POM filters `**/*.properties` only, with a second,
  unfiltered `<resource>` for everything else.
* An `@Immutable` `final` class `C<Project>Version` with a private constructor and the
  `public static final String` constants `BUILD_VERSION` and `BUILD_TIMESTAMP`, filled in a
  `static {}` block via `BuildVersionInfo.readFromClassPath (Class, String)` (ph-commons >= 12.9.2;
  projects without ph-base read the file with plain `java.util.Properties`). Constants, never
  getters; older getters or differently named constants are deprecated for removal.
* The class name is the project name in camel case without the `ph-` prefix, acronyms written as
  words (`ph-css` -> `CCssVersion`, `ph-commons` -> `CCommonsVersion`,
  `peppol-om` -> `CPeppolOmVersion`); the properties file keeps the full artifact name, so names never clash on
  the classpath.
* Multi-module projects without a common base module get one class in the main module, i.e. the
  module that represents the project best, usually the one named like the project (e.g. `CWebVersion`
  in `ph-web`). All modules of a project are released together with the same version, so this one
  constant answers the question for every module. Additional classes in other JAR modules are
  allowed (e.g. `CPhiveVersion` and `CPhiveBinaryVersion`) but not required. BOM, parent and
  test-only modules get none.
* A unit test asserts that both constants are neither `"undefined"` nor contain `${`.
* Out of scope: Maven plugins, parent POMs, `meta`, `ph-forbidden-apis` and unmaintained projects.

### Consequences

* Good, because every library answers "which version is running?" the same way, at runtime.
* Good, because a missing build step is detected: the constants fall back to `"undefined"`, an
  error is logged, and the unit test fails.
* Bad, because every project carries one more class, one more resource and a resource-filtering
  configuration that must be kept correct (an unfiltered file silently yields `${project.version}`).

## More Information

* ph-commons `ph-base` `com.helger.base.version.BuildVersionInfo` and
  `com.helger.base.CCommonsVersion` (reference implementation), phase4 `phase4-lib`
  `com.helger.phase4.CAS4Version`, kaltblut `kaltblut-core`
  `com.helger.kaltblut.core.CKaltblutVersion`, phive `phive-api` `com.helger.phive.api.CPhiveVersion`
  and `phive-binary` `com.helger.phive.binary.CPhiveBinaryVersion`, ph-web `ph-web`
  `com.helger.web.CWebVersion` (one class for a project without a common base module).
* Refinement (2026-12-23): a multi-module project without a common base module needs only one
  version class, in its main module; before, one class per JAR module was required. Reason: ph-web
  has several independent root modules (`ph-network`, `ph-dns`, `ph-mail`, `ph-jsch`, `ph-sitemap`),
  and ten extra classes for modules that always share one version add no information.
* Related: [ADR-0001](0001-ph-commons-as-jdk-extension-foundation.md),
  [ADR-0010](0010-sibling-repo-layout-meta-single-source.md).
