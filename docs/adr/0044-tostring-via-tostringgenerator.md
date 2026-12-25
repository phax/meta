---
status: accepted
date: long-standing convention, recorded 2026-12-19
decision-makers: Philip Helger
---

# `toString` is built with `ToStringGenerator`

## Context and Problem Statement

`toString` output appears in logs, debugger views and test failures. Hand-written implementations
differ in format, forget fields, break on `null` or arrays, and can leak secrets such as passwords
into logs.

## Considered Options

* `ToStringGenerator` from ph-base for every `toString`
* Hand-written string concatenation per class
* IDE-generated or third-party (`ToStringBuilder` of commons-lang) implementations

## Decision Outcome

Chosen option: **`ToStringGenerator`**, because it gives one format everywhere, handles `null`
and arrays, and has explicit support for secrets.

* `toString` is `return new ToStringGenerator (this).append ("Field", m_aField)...getToString ();`.
* The label is the field name without scope and type prefix (`m_`, `s_`, Hungarian prefix):
  `m_aPending` -> `"Pending"`, never `"m_aPending"` or `"M_aPending"`.
* Subclasses extend the output of their superclass with
  `ToStringGenerator.getDerived (super.toString ()).append (...)`.
* Secrets are added with `appendPassword` / `appendPasswordIf`, which print a mask instead of the
  value.
* `toString` describes the internal state for developers; it is not a user-facing or parseable
  format. Classes whose `toString` is part of their contract (e.g. writers returning their
  content, collection wrappers delegating to the JDK collection, date/time types with an ISO
  format) keep their specific implementation.

### Consequences

* Good, because all objects print the same way, which makes logs and test failures easy to read.
* Good, because secrets are masked by construction (see also
  [ADR-0036](0036-escape-remote-values-in-logs.md) for log hygiene).
* Bad, because every class needs a few lines of boilerplate that must be kept in sync with its
  fields.

## More Information

* ph-commons `ph-base` `com.helger.base.tostring.ToStringGenerator`.
* State 2026-12-19: 357 of 367 ph-commons main classes with `toString` use it; the others are
  contract implementations such as `NonBlockingStringWriter`, `WrappedList` or `OffsetDate`. Used
  in about 54 sibling repos.
* Related: [ADR-0021](0021-value-equality-contract.md).
