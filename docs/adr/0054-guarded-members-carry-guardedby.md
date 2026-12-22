---
status: accepted
date: 2026-12-21
decision-makers: Philip Helger
---

# Members guarded by a `SimpleReadWriteLock` or `SimpleLock` carry `@GuardedBy`

## Context and Problem Statement

[ADR-0008](0008-thread-safety-via-readwritelock.md) makes `SimpleReadWriteLock` (and `SimpleLock` for
plain mutual exclusion) the way to protect shared mutable state.
A lock field alone does not say which members it protects: a reader has to collect every
`readLocked` / `writeLocked` call to find out, and a later change easily reads or writes such a
member without the lock.
ph-commons already annotates most guarded members, but not consistently: of the 68 main classes
that create one of the two locks, 53 have `@GuardedBy` (as of 2026-12-21).

## Considered Options

* Annotate every member that is guarded by the lock with `@GuardedBy ("<lock field>")`
  (ph-commons `ph-annotations` `com.helger.annotation.concurrent.GuardedBy`).
* Describe the guarded members in a comment or in the class Javadoc.
* Leave it implicit and rely on reading the lock calls.

## Decision Outcome

Chosen option: **annotate every guarded member with `@GuardedBy`**, because the annotation sits
directly on the member that must not be touched without the lock, names the lock exactly and can
be found with grep, while a comment is free text in some other place.

* When a `SimpleReadWriteLock` or `SimpleLock` is introduced into a class, every member that is
  actually guarded by it gets `@GuardedBy ("<name of the lock field>")` in the same change, e.g.
  `@GuardedBy ("m_aRWLock")`, `@GuardedBy ("m_aLock")`, or the constant name for a static lock
  (`@GuardedBy ("RW_LOCK_INTCACHE")`).
* "Actually guarded" means the member is read or written under that lock to keep it consistent:
  non-final fields that are changed after construction, and `final` references to mutable objects
  (collections, maps, arrays) whose content is changed under the lock.
* Not annotated:
  * `final` fields with immutable values or collaborators that are only set in the constructor -
    they need no lock;
  * the lock field itself;
  * members made thread-safe by other means (`volatile`, atomics, concurrent collections).
* A subclass that uses a lock declared in its superclass names the inherited field (ph-commons
  `ph-cache` `com.helger.cache.impl.AbstractMapBasedCache` uses the `m_aRWLock` of
  `com.helger.cache.impl.AbstractCacheSupport`).
* Methods are not annotated with `@GuardedBy`: helper methods that expect the lock to be held use
  `@MustBeLocked` (see the refinement in ADR-0008).
* The annotation comes from `com.helger.annotation.concurrent`, not from
  `javax.annotation.concurrent` (JSR-305), in line with [ADR-0005](0005-jspecify-nullability-annotations.md).

### Consequences

* Good, because the lock contract of each member is visible where the member is declared, which
  makes reviews of later changes cheaper.
* Good, because it complements the class-level `@ThreadSafe` of ADR-0008: the class says that it
  is thread-safe, the members say how.
* Bad, because nothing enforces it: the annotation has `CLASS` retention and no tool in the build
  checks that an annotated member is only accessed under the lock, so a wrong or missing
  annotation is only found in a review.
* Bad, because it is one more annotation per field, and existing classes with a lock but without
  `@GuardedBy` (15 in ph-commons main code, e.g. `ph-mime`
  `com.helger.mime.determine.MimeTypeDeterminator`) do not comply until they are touched.

## More Information

* Examples in ph-commons `ph-base`: `com.helger.base.callback.CallbackList` and
  `com.helger.base.cleanup.CleanUpRegistry` (`m_aRWLock`, guarding a `final` collection),
  `com.helger.base.id.factory.AbstractPersistingIntIDFactory` (`SimpleLock m_aLock`, guarding
  non-final counters), `com.helger.base.lang.EnumHelper` (static `RW_LOCK_INTCACHE`).
* Related: [ADR-0008](0008-thread-safety-via-readwritelock.md) (locking and thread-safety annotations),
  [ADR-0005](0005-jspecify-nullability-annotations.md) (annotation policy).
