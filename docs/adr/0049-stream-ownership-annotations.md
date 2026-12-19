---
status: accepted
date: long-standing convention, recorded 2026-12-19
decision-makers: Philip Helger
---

# Stream ownership is declared with `@WillClose` / `@WillNotClose`

## Context and Problem Statement

A method that receives an `InputStream`, `OutputStream`, `Reader` or `Writer` either closes it or
leaves it open. The signature does not say which, so callers leak resources or close streams too
early.

## Considered Options

* Annotate every stream parameter with `@WillClose`, `@WillNotClose` or `@WillCloseWhenClosed`
* Document it in the Javadoc only
* Never close passed-in streams

## Decision Outcome

Chosen option: **annotations from ph-annotations**, because they make the ownership visible in the
signature and are checkable by tools, while still allowing the convenient "read and close"
methods.

* `@WillClose`: the method closes the stream in every case (typically in `finally` via
  `StreamHelper.close`).
* `@WillNotClose`: the caller keeps ownership and closes it.
* `@WillCloseWhenClosed`: the stream is closed when the returned object (e.g. a wrapping reader)
  is closed.
* Every stream, reader and writer parameter of public and protected methods carries one of them.

### Consequences

* Good, because the resource contract is visible at every call site.
* Good, because convenience methods that read and close remain possible without ambiguity.
* Bad, because the annotations are documentation; a method that contradicts its annotation is
  only found by review or tests.

## More Information

* ph-commons `ph-annotations` `com.helger.annotation.WillClose`, `WillNotClose`,
  `WillCloseWhenClosed`; example `ph-xml` `com.helger.xml.serialize.read.DOMReader`.
* State 2026-12-19: about 100 uses each of `@WillClose` and `@WillNotClose` in ph-commons main
  code; used in about 30 sibling repos.
* Related: [ADR-0005](0005-jspecify-nullability-annotations.md).
