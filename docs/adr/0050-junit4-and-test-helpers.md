---
status: accepted
date: long-standing convention, recorded 2026-12-19
decision-makers: Philip Helger
---

# Tests use JUnit 4 with the ph-commons test helpers

## Context and Problem Statement

Every library needs the same basic tests: equals/hashCode/toString contracts, cloning,
serialisation, concurrency, SPI consistency. Writing them by hand per class is repetitive and
inconsistent, and mixing test frameworks across repositories complicates the shared test support
libraries.

## Considered Options

* JUnit 4 everywhere, with the contract checks of `ph-unittest-support` and property-based
  tests via `ph-unittest-property`
* JUnit 5 (Jupiter)
* Third-party property-based testing (jqwik, junit-quickcheck)

## Decision Outcome

Chosen option: **JUnit 4 with the ph-commons test helpers**, because the shared helpers and all
existing tests are built on it, and a migration would bring no benefit that outweighs touching
thousands of test classes.

* Test classes are plain JUnit 4 (`org.junit.Test`), named `…Test`, `final`.
* Value types are checked with `com.helger.unittest.support.TestHelper`:
  `testDefaultImplementationWithEqualContentObject` /
  `testDefaultImplementationWithDifferentContentObject` (equals, hashCode, toString),
  `testGetClone`, `testDefaultSerialization`, `testInParallel`.
* SPI consistency is checked per module ([ADR-0042](0042-spi-consistency-test-per-module.md)).
* Property-based tests use `com.helger.unittest.property.PropertyChecker` with `Generators`,
  called from plain `@Test` methods; system properties `ph.property.tries`,
  `ph.property.tries.factor` and `ph.property.seed` apply to all properties. It depends only on
  ph-annotations, so even the lowest modules can use it.
* Exception: applications built on Spring Boot may use JUnit 5, as Spring's test support
  requires it.

### Consequences

* Good, because contract tests are one line per class and identical everywhere.
* Good, because the property-based engine has no third-party dependency and can be used in
  ph-base.
* Bad, because JUnit 4 is in maintenance mode, and newer test features (nested tests,
  parameter resolution) are not available.
* Bad, because the in-house property engine is less powerful than established libraries and must
  be maintained.

## More Information

* ph-commons `ph-unittest-support` `com.helger.unittest.support.TestHelper`;
  `ph-unittest-property` `com.helger.unittest.property.PropertyChecker`.
* State 2026-12-19: JUnit 4 in about 97 sibling repos, JUnit 5 in 7 (Spring Boot applications);
  `PropertyChecker` used in ph-commons, ph-masterdata, ph-xml-parser and phoxtrot.
* Related: [ADR-0021](0021-value-equality-contract.md),
  [ADR-0042](0042-spi-consistency-test-per-module.md).
