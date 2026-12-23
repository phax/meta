---
status: accepted
date: 2026-12-23
decision-makers: Philip Helger
---

# Methods that always throw `UnsupportedOperationException` carry `@UnsupportedOperation`

## Context and Problem Statement

Many classes implement a JDK or third-party interface only partially: read-only collection views, iterators without `remove`, data sources without an output stream, servlet mocks without async support.
The unsupported methods throw `UnsupportedOperationException` in their body.
A reader of the signature, the outline in the IDE or the generated Javadoc cannot see that, and only finds out when the call fails at runtime.
The opposite also happens: `UnsupportedOperationException` is thrown for an invalid argument or an invalid state (e.g. in ph-commons `CSVParser` and `IDAO.reload`, ph-web `ScpConnection`), where the operation itself is supported.
ph-annotations provides `@UnsupportedOperation` for this, but it is used inconsistently: on 2026-12-23 18 of 29 methods in ph-commons main code whose body only throws `UnsupportedOperationException` had it, and 37 of 74 in ph-web.
Both projects were completed the same day.

## Considered Options

* **Annotate every method that unconditionally throws `UnsupportedOperationException` with `@UnsupportedOperation`.**
* **Document it in the Javadoc only** (`@throws UnsupportedOperationException`).
* **Leave it to the method body.**

## Decision Outcome

Chosen option: **annotate with `@UnsupportedOperation`**, because the annotation puts the fact on the declaration, where it is visible in the source, in the IDE outline and (being `@Documented`) in the Javadoc, and it can be found with a plain search.

* Every method or constructor whose body unconditionally throws `UnsupportedOperationException` is annotated with ph-annotations `com.helger.annotation.style.UnsupportedOperation`.
  This includes overrides of JDK and third-party interfaces (e.g. `Iterator.remove`, `DataSource.getOutputStream`, servlet API methods in mocks), default methods and abstract-class methods.
* The optional `value` names the reason when it is not obvious, e.g. `@UnsupportedOperation ("Read-only view")`.
* `UnsupportedOperationException` is thrown only for an operation that the type does not support at all, independent of arguments and state - so it is always thrown unconditionally, and the method always carries the annotation.
  A failure that depends on a condition uses the matching exception instead: an invalid argument `IllegalArgumentException` (usually via `ValueEnforcer`), an invalid state or configuration of the object `IllegalStateException`, invalid or unexpected input data (e.g. a protocol or file format) `IOException` or the parser's own exception.
* Applies to main code; test code is exempt.

### Consequences

* Good, because callers see at the declaration that a method is not supported, before calling it.
* Good, because `UnsupportedOperationException` keeps one meaning, so a caller can rely on it to mean "never supported" and not retry with other arguments.
* Good, because unsupported operations can be listed with a search for the annotation, e.g. when a partial implementation is completed.
* Bad, because the annotation has `SOURCE` retention, so it is not visible to reflection or in compiled-only dependencies, and nothing enforces it - it must be kept in sync with the body by hand and checked in review.
* Bad, because it adds an annotation to many otherwise trivial methods.

## More Information

* ph-commons `ph-annotations` `com.helger.annotation.style.UnsupportedOperation` (`@Retention (RetentionPolicy.SOURCE)`, targets methods and constructors, `@Documented`).
* Examples: ph-commons `ph-collection` `com.helger.collection.base.EmptyListIterator` and `com.helger.collection.iterator.SingleElementListIterator`.
* Related: [ADR-0001](0001-ph-commons-as-jdk-extension-foundation.md), [ADR-0028](0028-readonly-mutable-interface-split.md) (read-only views throw for the mutating methods).
