---
status: accepted
date: Since ph-commons 10.0.0
decision-makers: Philip Helger
---

# Builder pattern with `IBuilder<T>`

## Context and Problem Statement

Objects with many optional construction parameters (caches, URLs, HTTP settings, CLI
options) are awkward to build with telescoping constructors or long argument lists, and
error-prone to build with post-construction setters on a mutable object. A consistent,
fluent, discoverable construction idiom is needed across the ecosystem.

## Considered Options

* **A standardised builder contract `IBuilder<T>`** (a single `build()` method) that all
  fluent builders implement, with per-type builders (`CacheBuilder`, `URLBuilder`, …).
* **Telescoping constructors / static factory methods** with positional arguments.
* **Mutable objects configured via setters** after construction.

## Decision Outcome

Chosen option: **Fluent builders implementing `IBuilder<T>`**, because the shared marker
interface gives every builder the same `build()` terminal method, fluent configuration
methods named like the property (`jdbcUrl(…)`, no `with` or `set` prefix, see
[ADR-0057](0057-builders-for-constructors-with-many-parameters.md)) read clearly and keep
optional parameters self-documenting, and building into an immutable result avoids
half-configured objects escaping.

Exception: a class that accumulates input and offers several derived results through
specific getters, instead of one `build()` result, may keep the `*Builder` name without
implementing `IBuilder<T>` (e.g. the `IDateFormatBuilder` implementations, which yield a
Java pattern, a JavaScript pattern and parsed date/time values from the same token list).
A mutable object that *is* the result itself is not a builder and is not named `*Builder`.

### Consequences

* Good, because construction of parameter-heavy objects is readable, discoverable
  (IDE autocomplete on the property names), and yields immutable results.
* Good, because the common `IBuilder<T>` contract lets generic code treat builders
  uniformly.
* Bad, because each builder is extra code to write and keep in sync with its target
  type's fields.

## More Information

* ph-commons module `ph-base`: `com.helger.base.builder.IBuilder`.
* Examples: `ph-cache` `com.helger.cache.impl.CacheBuilder`; `ph-url`
  `com.helger.url.URLBuilder`.
* Exception (multi-result builders): ph-oton module `ph-oton-uicore`
  `com.helger.photon.uicore.datetime.IDateFormatBuilder` (`getJavaFormatString ()`,
  `getJSCalendarFormatString ()`, `getDateFormatted (...)`) with its implementations
  `com.helger.photon.uicore.datetime.DateFormatBuilder`, ph-oton-bootstrap4-uictrls
  `com.helger.photon.bootstrap4.uictrls.datetimepicker.Bootstrap4DateTimePickerFormatBuilder`
  and ph-oton-bootstrap5-uictrls
  `com.helger.photon.bootstrap5.uictrls.datetimepicker.Bootstrap5DateTimePickerFormatBuilder`.
* Counter-example (not a builder, renamed): ph-oton-bootstrap5 1.1.0 renamed the mutable CSS
  class providers `BootstrapDisplayBuilder`, `BootstrapSpacingBuilder` and
  `BootstrapBorderBuilder` to `com.helger.photon.bootstrap5.utils.BootstrapDisplaySpec`,
  `BootstrapSpacingSpec` and `BootstrapBorderSpec` (old names kept as deprecated subclasses).
* Related: [ADR-0031](0031-self-typed-fluent-mutators.md) — the in-place fluent-mutator
  alternative for long-lived mutable objects (vs. this immutable-result builder).
