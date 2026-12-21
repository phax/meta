---
status: accepted
date: TODO — long-standing convention
decision-makers: Philip Helger
---

# Deprecation and breaking-change policy

## Context and Problem Statement

The libraries are used by many applications that update at their own pace. Removing or changing
public API without warning breaks them; keeping every old API forever makes the code base grow
without bounds. Users need to know in advance what will change, and they need one place that tells
them what to do when they upgrade to a new major version.

## Considered Options

* **Deprecate first, remove only in the next major version, document every breaking change in a
  migration guide.**
* **Remove freely** in any release and rely on the compiler to show what broke.
* **Never remove** public API.

## Decision Outcome

Chosen option: **deprecate first, remove in the next major version, document in a migration
guide**, because it gives users a warning period and a single source of upgrade instructions while
still allowing the API to be cleaned up.

* Public API that is going away is annotated
  `@Deprecated (forRemoval = true, since = "<version>")`, with a Javadoc `@deprecated` naming the
  replacement. It is removed only in the next major version.
* Anything planned to change in the next major version (default value flip, rename, signature or
  behaviour change) is annotated `@ChangeNextMajorRelease ("<what changes>")` directly on the
  element.
* Minor and patch releases contain no breaking changes. A breaking change in a major version is
  listed in the release notes (see [ADR-0039](0039-release-notes-news-and-noteworthy.md)) **and**
  in the project's migration guide with what the user has to do: the wiki page `Migrations` when
  the project has a wiki, otherwise a migration section in the `README.md`.
* "Breaking" covers everything a user can notice: removed or renamed API, changed signatures,
  changed default values, changed output formats (e.g. JSON/XML values), changed SPI behaviour and
  raised minimum Java or dependency versions.
* Released existing identifiers keep their spelling even if newer naming rules differ; renames
  happen only with a deprecation period or in a major version.

### Consequences

* Good, because users get compiler warnings before an API disappears and one page to read when
  upgrading.
* Good, because `@ChangeNextMajorRelease` makes planned changes grep-able when the next major
  version starts.
* Bad, because deprecated API has to be maintained until the next major version, sometimes for
  years.
* Bad, because the migration guide is extra documentation that must be written in the same change.

## More Information

* ph-commons `ph-annotations` `com.helger.annotation.misc.ChangeNextMajorRelease`, used in 17
  projects (e.g. ph-commons, ph-oton, ph-httpclient, phoss-smp).
* Migration guides: wiki page `Migrations` of phase4, phoss-ap, phoss-smp and ph-schematron.
* New methods on a public interface are added as `default` methods in minor versions, because
  users may implement the interface directly instead of extending the library's abstract base
  class. Counter-example: ph-diver 4.5.0 added the abstract `IRepoStorageBase.readHashValue`,
  which broke the direct implementation `PendingArtefactsOverlayStorage` in phorm-uploader.
* Related: [ADR-0039](0039-release-notes-news-and-noteworthy.md).
* Refinement (2026-12-20): `@Deprecated (forRemoval = false)` together with `@UsedViaReflection` on the
  public no-argument constructor of an SPI implementation means "only to be called by the
  `ServiceLoader`". It is not a deprecation in the sense of this ADR: it needs neither `since` nor a
  Javadoc `@deprecated`, and the constructor is not removed. Examples: phive `phive-xml`
  `com.helger.phive.xml.schematron.LocationBeautifierSPI`, `phive-api`
  `com.helger.phive.api.config.PhivePseudoVersionRegistrarSPIImpl`.
