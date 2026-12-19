---
status: accepted
date: 2026-12-19
decision-makers: Philip Helger
---

# Every module verifies its SPI consistency with an `SPITest`

## Context and Problem Statement

SPI wiring via `META-INF/services` files is implicit (see
[ADR-0019](0019-spi-serviceloader-extensibility.md)): a services file that names a renamed or
removed interface or implementation class fails silently at discovery time, and nothing in the
build notices it. In ph-commons two such files in `ph-jaxb-adapter` named interfaces and classes
that no longer existed since the module was created; the module had no test that read them.
How can every module prove that its SPI declarations are consistent?

## Considered Options

* One test class `SPITest` per module that calls
  `com.helger.unittestext.SPITestHelper.testIfAllSPIImplementationsAreValid ()`
* An `SPITest` only in modules that currently contain `META-INF/services` files
* No dedicated test; rely on review and on the tests that happen to load the SPIs

## Decision Outcome

Chosen option: **one `SPITest` per module**, because it turns the silent failure of
[ADR-0019](0019-spi-serviceloader-extensibility.md) into a failing build, costs a few lines per
module, and also covers modules that get their first services file later or keep a stale one.

* Every Maven module with Java code has a JUnit test class `SPITest` in the root package of the
  module (e.g. `com.helger.xml.SPITest`), with one test that calls
  `SPITestHelper.testIfAllSPIImplementationsAreValid ()` from `ph-unittest-support-ext`. It
  checks `src/main/resources/META-INF/services` and `src/test/resources/META-INF/services`.
* This applies also to modules that have no services file today.
* The test fails when a services file names an interface or an implementation class that cannot
  be loaded. A missing `@IsSPIInterface` or `@IsSPIImplementation` is only logged as a warning;
  the annotations stay a review item of [ADR-0019](0019-spi-serviceloader-extensibility.md).
* Exceptions: modules where `ph-unittest-support-ext` is not accessible as a test dependency,
  because it depends on them (in ph-commons: `ph-annotations`, `ph-base`, `ph-collection`,
  `ph-typeconvert`, `ph-io`, `ph-datetime`, `ph-cache`, `ph-statistics`, `ph-unittest-support`)
  or because the module deliberately avoids the dependency (`ph-unittest-property`). BOM, parent
  and test-only modules without Java code need no `SPITest`.

### Consequences

* Good, because a broken or stale services file fails the build of the module that ships it,
  not a downstream application at runtime.
* Good, because the test is identical in every module, so its absence is easy to find
  (`find . -name SPITest.java`).
* Bad, because every module gets a test dependency on `ph-unittest-support-ext` and one more
  test class, also when it has no SPI at all.
* Bad, because the lowest ph-commons modules (e.g. `ph-base`, `ph-typeconvert`, which do ship
  services files) cannot be checked this way and stay unverified.
* Bad, because missing SPI annotations are only warnings in the test log and are easily
  overlooked (e.g. `com.helger.xml.cleanup.XMLCleanUpRegistrarSPI` lacked
  `@IsSPIImplementation` although `ph-xml` has an `SPITest`).

## More Information

* Helper: ph-commons `ph-unittest-support-ext` `com.helger.unittestext.SPITestHelper`
  (`testIfAllSPIImplementationsAreValid`, plus `...MainSPIImplementations...` /
  `...TestSPIImplementations...` variants and a lenient mode that only logs errors).
* Examples: ph-commons `ph-xml` `com.helger.xml.SPITest`, `ph-jaxb` `com.helger.jaxb.SPITest`;
  the pattern is used widely across the sibling repos (e.g. phase4, phive-rules, peppol-commons,
  ph-oton, ph-ubl).
* Related: [ADR-0019](0019-spi-serviceloader-extensibility.md).
