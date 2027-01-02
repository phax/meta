---
status: accepted
date: long-standing convention, recorded 2026-12-19
decision-makers: Philip Helger
---

# Long-lived holders reference caller classes and class loaders weakly

## Context and Problem Statement

The libraries are often loaded by a parent class loader (application server, shared library
folder) while the classes passed into them come from a web application's own class loader. A
`Class` object strongly references its `ClassLoader`, and the class loader references every class
it loaded. When a long-lived object of the library keeps a strong reference to such a class, the
whole web application cannot be unloaded after undeployment ("class loader leak"), and every
redeployment loses more memory.

Long-lived means: static fields, global registries and caches, singletons, and `ThreadLocal`
values (the threads of a server's pool outlive a single web application).

## Considered Options

* Hold caller supplied `Class` and `ClassLoader` objects weakly in long-lived holders only
* Hold every `Class <?>` member weakly
* Hold them strongly and rely on explicit clean-up calls on undeployment

## Decision Outcome

Chosen option: **weak references in long-lived holders only**, because that is where the leak
comes from, while ordinary objects keep the simple and safe strong reference.

* Maps in static fields, global registries, caches and singletons that are keyed by a caller
  supplied `Class` use `CommonsWeakHashMap` (or another weak-keyed map).
* A single caller supplied `Class` or `ClassLoader` kept in such a holder, or in a `ThreadLocal`,
  is wrapped in a `WeakReference`. A `null` from `WeakReference.get ()` is handled.
* The value stored under a weak key must not reference the key class strongly (e.g. a lambda or
  object that captures the class), otherwise the weak key never becomes unreachable.
* A cache whose value must reference the key class (e.g. the constants of an enum class) uses a
  `java.lang.ClassValue` instead of a weak map. A `ClassValue` stores the value with the class
  itself, so the class and its class loader stay collectable although the value references them,
  and lookups need no lock. The value must not reference the `ClassValue` object itself. A
  `ClassValue` cannot be cleared for all classes at once; to clear the cache, replace the
  `ClassValue` instance (kept in a `volatile` field).
* Ordinary instance fields hold classes strongly, e.g. the source class of a converter rule or the
  JAXB type of a marshaller: the class is part of the object's meaning, and a weak field could
  become `null` at any time.
* Classes of the library itself and of the JDK (e.g. `String.class`) may be held strongly
  anywhere.

### Consequences

* Good, because web applications can be undeployed and redeployed without leaking their class
  loader through the shared libraries.
* Good, because the rule is limited to a few places (registries, caches, singletons,
  `ThreadLocal`s), so ordinary code stays simple.
* Bad, because every read of a weak reference needs a `null` check, and an entry can disappear
  between two calls; code must recompute instead of assuming it is still there.
* Bad, because every access to a `WeakHashMap`, including `get`, may modify it, so a weak map
  guarded by a read-write lock needs the write lock also for reading.

## More Information

* ph-commons examples:
  * `ph-typeconvert` `com.helger.typeconvert.impl.TypeConverterRegistry` (`CommonsWeakHashMap`
    per source class)
  * `ph-commons` `com.helger.commons.serialize.convert.SerializationConverterRegistry` and
    `ph-json` `com.helger.json.valueserializer.JsonValueSerializerRegistry` (`CommonsWeakHashMap`
    keyed by class; the former takes the write lock for reading)
  * `ph-typeconvert` `com.helger.typeconvert.util.ClassHierarchyCache` (`WeakReference <Class <?>>`)
  * `ph-jaxb` `com.helger.jaxb.JAXBContextCacheKey`, `com.helger.jaxb.GenericJAXBMarshaller` and
    `ph-io` `com.helger.io.resource.ClassPathResource` (`WeakReference <ClassLoader>`)
  * `ph-typeconvert` `com.helger.typeconvert.impl.TypeConverterRuleFixedSourceAnyDestination`
    (since 12.9.4: `ThreadLocal <WeakReference <Class <?>>>` for the destination class remembered
    between `canConvert` and `apply`)
* Refinement (2027-01-02): `ClassValue` as the alternative to a weak map when the cached value
  references the key class. Example: ph-commons `ph-base` `com.helger.base.lang.EnumHelper` (int
  ID cache of `getFromIDOrDefault`, since 12.9.5; before, a strong `HashMap` keyed by the enum
  class, whose `Object []` values with the enum constants would also have pinned a weak key).
* Related: [ADR-0008](0008-thread-safety-via-readwritelock.md) (locking of the registries),
  [ADR-0023](0023-scopes-and-scoped-singletons.md) (singletons).
