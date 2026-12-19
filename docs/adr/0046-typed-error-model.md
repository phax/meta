---
status: accepted
date: long-standing convention, recorded 2026-12-19
decision-makers: Philip Helger
---

# Typed error model (`IError` / `ErrorList` / `EErrorLevel`)

## Context and Problem Statement

Validation and processing often find several problems at once, of different severity, with a
location and texts that must be shown to users in several languages. Exceptions stop at the first
problem, and plain strings lose severity, location and identity.

## Considered Options

* The ph-diagnostics model: `IError` objects collected in an `ErrorList`
* Exceptions, one per problem
* Lists of strings or project-specific result classes

## Decision Outcome

Chosen option: **the ph-diagnostics model**, because it represents many findings with their
severity and location in one shared type that every layer (XSD, Schematron, business rules, UI)
can produce and consume.

* A problem is an `IError` with an error level (`EErrorLevel`: `INFO`, `WARN`, `ERROR`,
  `FATAL_ERROR`), an optional error ID, field name, location (`ILocation`), multilingual error
  text and linked exception.
* Problems are collected in an `ErrorList` / `IErrorList` and evaluated by level (e.g. "contains
  at least one error").
* Validation that reports through other APIs is bridged into it (e.g. JAXB validation events via
  `WrappedCollectingValidationEventHandler`).

### Consequences

* Good, because results of different validation layers can be merged, filtered and displayed
  uniformly.
* Good, because severity is explicit, so warnings do not fail processing by accident.
* Bad, because callers must check the list instead of catching an exception, and forgetting the
  check silently ignores errors.

## More Information

* ph-commons `ph-diagnostics` `com.helger.diagnostics.error.IError`,
  `com.helger.diagnostics.error.list.ErrorList`, `com.helger.diagnostics.error.level.EErrorLevel`.
* Used in about 42 sibling repos (e.g. phive, ph-schematron, phase4).
* Related: [ADR-0026](0026-schematron-semantic-validation.md),
  [ADR-0047](0047-read-apis-return-null-and-report-via-callbacks.md).
