---
status: accepted
date: long-standing convention, recorded 2026-12-19
decision-makers: Philip Helger
---

# Settings objects with documented defaults

## Context and Problem Statement

Readers, writers and parsers have many options (charset, indentation, namespaces, features,
exception handling). Long parameter lists and overload explosions are unreadable, and global
static switches affect every caller in the process.

## Considered Options

* A settings object per component: read-only interface, mutable cloneable class, constants for
  every default, optional process-wide default settings
* Overloaded methods with many parameters
* Global static configuration only

## Decision Outcome

Chosen option: **settings objects**, because they bundle options into one value that can be
created once, shared, cloned and passed down, while the defaults stay visible as constants.

* A read-only interface `I…Settings` and a mutable class `…Settings` that implements it and
  `ICloneable` ([ADR-0028](0028-readonly-mutable-interface-split.md)).
* Each default is a public `DEFAULT_*` constant; ready-made instances such as
  `XMLWriterSettings.DEFAULT_XML_SETTINGS` must not be modified.
* Where process-wide defaults are needed, a `…DefaultSettings` class holds them (guarded by a
  `SimpleReadWriteLock`, [ADR-0008](0008-thread-safety-via-readwritelock.md)); the
  no-argument constructor of the settings class copies from it (e.g.
  `SAXReaderDefaultSettings`, `DOMReaderDefaultSettings`).
* API methods take the read-only interface; `null` means "use the defaults".
* Setters are fluent; where the class is meant to be subclassed they follow
  [ADR-0031](0031-self-typed-fluent-mutators.md).

### Consequences

* Good, because options are named, discoverable and documented in one place.
* Good, because per-call settings avoid global side effects, while process-wide defaults remain
  possible.
* Bad, because each component carries an interface, a class and often a default-settings class.
* Bad, because process-wide default settings are mutable global state, which makes tests
  order-dependent if they change them.

## More Information

* ph-commons `ph-xml` `com.helger.xml.serialize.write.XMLWriterSettings`,
  `com.helger.xml.serialize.read.SAXReaderSettings` + `SAXReaderDefaultSettings`; `ph-json`
  `com.helger.json.serialize.JsonWriterSettings`.
* `XMLWriterSettings` is used in about 23 sibling repos.
* Related: [ADR-0027](0027-http-access-via-ph-httpclient.md) (`HttpClientSettings` follows the
  same idea), [ADR-0031](0031-self-typed-fluent-mutators.md).
