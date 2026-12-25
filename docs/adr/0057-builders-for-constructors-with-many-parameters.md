---
status: accepted
date: 2026-12-25
decision-makers: Philip Helger
---

# Constructors with many parameters get a builder that is passed to the constructor

## Context and Problem Statement

[ADR-0020](0020-builder-pattern-ibuilder.md) says how a builder looks, but not when a class needs one.
Without that, a builder is only added when a long constructor has already caused pain.
Long positional parameter lists have two problems.
Adjacent parameters of the same type (several `boolean` or `Duration` values in a row) can be swapped without a compiler error.
And every new field needs a new public constructor, which by [ADR-0038](0038-deprecation-and-breaking-change-policy.md) means deprecating the previous one.
`JdbcConfiguration` in ph-db went through three deprecated constructors that way (8.3.0, 8.5.1, 8.5.6) before it got a builder.

The constructor that the builder calls must also be chosen.
If it takes all values as positional parameters, the swap risk stays inside `build ()`, and a `protected` constructor is public API again, so new fields break subclasses or need new overloads.

## Considered Options

* No rule; add a builder when it seems useful
* A builder for every public constructor with 8 or more parameters, and for every public constructor that would need a new parameter; the builder calls a non-public constructor with all values as positional parameters
* The same triggers; the builder passes itself to a non-public constructor

## Decision Outcome

Chosen option: **the same triggers; the builder passes itself to a non-public constructor**, because it removes positional parameter lists completely, and a new field never changes a constructor signature, not even a `protected` one.

When a builder is needed:

* A public constructor of a value or configuration class with 8 or more parameters SHOULD be replaced by a builder.
* When a public constructor of such a class would need a new parameter, a builder is added instead of another constructor overload, regardless of the number of parameters.
* Not in scope: private and package-private constructors, exceptions, internal helper classes, and settings objects ([ADR-0048](0048-settings-objects.md)).

How the builder and the class work together:

* The builder implements `IBuilder<T>` ([ADR-0020](0020-builder-pattern-ibuilder.md)), and `build ()` is only `return new Foo (this);`.
* The constructor takes the builder: `private Foo (@NonNull final FooBuilder aBuilder)`, or `protected` when the class is meant to be subclassed.
* The constructor copies every value from the builder (collections defensively) and never keeps a reference to the builder, because the builder stays mutable.
* Values are validated in the builder setters or in the constructor, never later.
* The class offers `public static FooBuilder builder ()` and, when there is a read-only interface, `public static FooBuilder builder (@NonNull final IFoo aBase)` that copies all values from an existing object.

Naming of the builder methods:

* The setter has the bare property name and returns the builder: `jdbcUrl (@Nullable final String s)`.
* The getter has the same name without arguments: `jdbcUrl ()`.
* No `with` prefix (`withJdbcUrl`), and no `set` prefix.
* Exception: ph-mini-quartz in ph-schedule keeps the `with…` method names of the Quartz API it is derived from (`CronScheduleBuilder`, `TriggerBuilder`, `JobBuilder` and others), and so does `JDK8TriggerBuilder` in ph-schedule that extends that API.

Existing public constructors are not removed: a retrofit adds the builder and deprecates the old constructors, which then delegate via `this (builder ().a (…).b (…))` ([ADR-0038](0038-deprecation-and-breaking-change-policy.md)).

### Consequences

* Good, because values are passed by name, so swapped parameters of the same type are impossible.
* Good, because a new field is one builder field, one setter, one getter and one line in the constructor, without a new or deprecated constructor.
* Good, because a `protected` constructor taking the builder stays stable for subclasses.
* Bad, because the class depends on its builder.
* Bad, because a subclass with its own builder needs a self-typed builder hierarchy ([ADR-0031](0031-self-typed-fluent-mutators.md)).
* Bad, because deprecated positional constructors become more verbose when they delegate via the builder.

## More Information

* Reference: ph-db 8.5.6 `ph-db-api` `com.helger.db.api.config.JdbcConfiguration` with the nested `JdbcConfigurationBuilder`.
* Known deviation: ph-db `ph-db-flyway` `com.helger.db.flyway.FlywayConfiguration` has a builder with the bare-name methods, but also a public constructor with 10 positional parameters that the builder calls.
* Related: [ADR-0020](0020-builder-pattern-ibuilder.md) (the builder contract; its mention of `withX (…)` methods is superseded by the naming rules above), [ADR-0031](0031-self-typed-fluent-mutators.md), [ADR-0038](0038-deprecation-and-breaking-change-policy.md), [ADR-0048](0048-settings-objects.md).
