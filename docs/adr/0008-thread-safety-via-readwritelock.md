---
status: accepted
date: SimpleReadWriteLock arrived with ph-commons 8
decision-makers: Philip Helger
---

# Thread-safety via `ReadWriteLock` and FindBugs annotations

## Context and Problem Statement

Many components are read far more often than they are written (caches, registries,
configuration holders). Guarding them with a single mutual-exclusion lock (`synchronized`)
serialises readers unnecessarily. The ecosystem also needs a consistent, declared way to
communicate each class's thread-safety level to callers.

## Considered Options

* **`java.util.concurrent.locks.ReadWriteLock`** (multiple concurrent readers, single
  writer), via `com.helger.commons.concurrent.SimpleReadWriteLock` for better lambda
  ergonomics.
* **`synchronized` / intrinsic locks** everywhere.
* **Concurrent collections only** (`ConcurrentHashMap`, etc.) without explicit locking.

## Decision Outcome

Chosen option: **`ReadWriteLock`**, using `SimpleReadWriteLock` (a `ReentrantReadWriteLock`
subclass with better lambda support) for critical sections, because it allows many
readers to proceed in parallel while still giving writers exclusive access — matching the
read-heavy access pattern of most components.

Thread-safety is additionally **declared** on domain classes with FindBugs annotations:
`@Immutable`, `@ThreadSafe` or `@NotThreadSafe`, so the contract is explicit and
statically checkable.

How to choose the annotation follows the definitions of *Java Concurrency in Practice*
(Goetz et al., JCIP), which is the reference for all concurrency questions in the ecosystem:

* `@Immutable` (JCIP 3.4) if the object's state cannot be modified after construction, all its
  fields are `final` and it is properly constructed (`this` does not escape the constructor).
  The state includes the superclass and the objects the class owns; a non-final static field
  is mutable state too. An immutable class may use mutable objects internally (JCIP's
  `ThreeStooges` example holds a `HashSet`) as long as no caller can reach them: they are
  created or copied in the constructor, never modified afterwards and never handed out - a
  returned copy must not share mutable elements (a shallow copy of a list of mutable JAXB beans
  is not enough). Members typed by an interface that is used as a collaborator (strategy,
  provider, resolver, delegate, callback, logger) are not owned state and do not prevent
  `@Immutable` (same practice as in ph-commons, e.g. `ReadableResourceProviderChain`).
  Effectively immutable objects (JCIP 3.5.4 - not modified after publication, but without the
  guarantees above) are not `@Immutable`.
* `@ThreadSafe` (JCIP appendix A) if no sequence of accesses - reads and writes of fields,
  method calls - can put the object into an invalid state, regardless of the interleaving by the
  runtime and without additional synchronisation by the caller (locks with `@GuardedBy`, atomics,
  concurrent collections, members that are themselves thread-safe). `@Immutable` implies
  thread-safe; use the stronger `@Immutable` where it applies.
* `@NotThreadSafe` otherwise (setters without locking, builders, mutable superclass, mutable
  objects that are handed in or out without a copy).
* When the reason for the chosen annotation is not obvious - e.g. all fields are `final`, but
  mutable members are shared with callers (`@NotThreadSafe`), or which lock guards which state
  (`@ThreadSafe`) - state it in the optional annotation value (`@NotThreadSafe ("...")`,
  `@ThreadSafe ("...")`, `@Immutable ("...")`, ph-annotations 12.9.4+) or in the class Javadoc.
  A reason string is optional; its absence is not a deviation.
* A subclass that adds no state keeps the contract of its superclass.
* Exception classes are not annotated. Exceptions are created and thrown by one thread and are
  not shared state, which is also the practice in ph-commons.

### Consequences

* Good, because read-heavy components scale better than under a single mutex.
* Good, because the thread-safety annotation makes each class's concurrency contract
  explicit to callers and to static analysis.
* Bad, because read/write locking is more error-prone than `synchronized` (lock
  acquisition/release discipline, no reader-to-writer upgrade); `SimpleReadWriteLock`'s
  lambda helpers mitigate this by scoping lock/unlock around a callback.

## More Information

* [`CodingStyleguide.md`](../../CodingStyleguide.md), "General conventions" and "JDK 8
  specialties".
* Related: [ADR-0005](0005-jspecify-nullability-annotations.md) (annotation policy),
  [ADR-0006](0006-return-copies-of-collections.md), [ADR-0052](0052-long-lived-holders-reference-classes-weakly.md)
  (weak references in registries and caches).
* Refinement (2026-12-19): a lazily cached hash code does not prevent `@Immutable`. The pattern is a
  non-final `int m_nHashCode = IHashCodeGenerator.ILLEGAL_HASHCODE` computed on first use (a
  benign race like `String.hashCode`; ph-commons `ph-base` `com.helger.base.type.ObjectType`,
  "The mutable m_aHashCode does not contradict thread safety"). Any other lazily initialised
  field still makes a class mutable.
* Refinement (2026-12-19): private helpers that expect a lock to be held are annotated
  `@MustBeLocked (ELockType.READ / WRITE)`, and methods that acquire it themselves `@IsLocked`
  (ph-commons `ph-annotations` `com.helger.annotation.concurrent`; 49 and 36 uses in ph-commons
  main code).
* Refinement (2026-12-20): which types need the annotation.
  * Records are annotated like classes. A record whose components are all immutable (strings,
    numbers, enums, `java.time` types, `@Immutable` classes) is `@Immutable`. A record with a
    component of a collection type (`List`, `Map`, `Set`, `ICommons…`), an array or another
    mutable type is `@NotThreadSafe`, also when the compact constructor copies it: the accessor
    hands out the component itself, and callers usually treat a returned collection as mutable
    (phive `phive-result` `com.helger.phive.result.model.PhiveResult` with its `List` component).
  * Builders are not annotated. A builder is `@NotThreadSafe` by definition: it is filled and used
    by one thread, and only the object it builds is shared.
  * An SPI implementation class (`@IsSPIImplementation`) follows the contract of the SPI interface
    it implements ([ADR-0019](0019-spi-serviceloader-extensibility.md)): if the interface requires
    thread-safe implementations, the class is `@ThreadSafe` or `@Immutable`, otherwise it is
    annotated by the rules above. The SPI interface declares that contract with
    `@IsSPIInterface (threadSafety = ESPIThreadSafety.REQUIRED / NOT_REQUIRED)` (default
    `UNSPECIFIED`; ph-commons `ph-annotations` 12.9.5+). `SPITestHelper` (`ph-unittest-support-ext`)
    warns about an implementation of a `REQUIRED` interface that is not declared `@ThreadSafe` or
    `@Immutable`; the nearest annotated superclass counts. For this, `@Immutable`, `@ThreadSafe` and
    `@NotThreadSafe` have runtime retention since 12.9.5.
  * Replacing `synchronized` for lazy initialisation: read the field under the read lock, and only if
    it is not set, take the write lock and check again before creating the value (phive
    `phive-ves-engine` `com.helger.phive.ves.engine.load.LoadedVES.createVES`).
* Refinement (2026-12-21): the members guarded by a `SimpleReadWriteLock` or `SimpleLock` carry
  `@GuardedBy ("<lock field>")`, see [ADR-0054](0054-guarded-members-carry-guardedby.md).
* Refinement (2027-01-01): every class and record carries the annotation, whatever its visibility
  (public, protected, package-private or private) and whether it is top-level or nested (static
  nested classes, inner classes, nested records - a nested record is always static). A type that
  is not public today may become public later, and the annotation documents its contract for the
  maintainers of the enclosing code too.
  * A nested class or record carries its own annotation, chosen by the rules above from its own
    state. The annotation of the enclosing type does not carry over: a JCIP annotation describes
    one class, and an enclosing class can be `@Immutable` while its nested result class hands out
    a mutable object (ph-xml-parser `com.helger.xmlparser.io.XmlEncodingDetector` is `@Immutable`, its nested
    `Result` hands out a `Reader` and is therefore `@NotThreadSafe`).
  * A nested record follows the rule for records above (only immutable components: `@Immutable`,
    otherwise `@NotThreadSafe`).
  * An inner (non-static) class can read and write the fields of its enclosing instance: that state
    counts as its own when choosing the annotation, so an inner class that uses the fields of a
    mutable enclosing instance is at most `@NotThreadSafe` or `@ThreadSafe`, never `@Immutable`.
  * Local classes are annotated like nested classes. Anonymous classes cannot carry a declaration
    annotation and are exempt.
  * The exceptions above apply to nested types too: nested builders and exception classes are not
    annotated, a nested SPI implementation follows the contract of its SPI interface.
