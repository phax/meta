---
status: accepted
date: long-standing convention, recorded 2026-12-19
decision-makers: Philip Helger
---

# Replace banned JDK APIs with the ph-commons equivalents

## Context and Problem Statement

Several JDK classes and methods are synchronized without need, depend on defaults or are easy to
misuse: `ByteArrayOutputStream`, `StringWriter`, the `Buffered*` streams and `java.util.Properties`
synchronize every call; `String#split` and `String#replaceAll` compile a regular expression on
every call; the wrapper constructors (`new Integer (int)`) and `new BigDecimal (double)` create
needless or imprecise objects. [ADR-0013](0013-enforce-forbidden-apis.md) decides *that*
forbidden-apis runs; this ADR records *which* ecosystem-specific APIs it bans and what to use
instead.

## Considered Options

* Ban the APIs through the shared signature list `com.helger:ph-forbidden-apis`
  (`forbidden-apis-java9.txt`) and provide replacements in ph-commons
* Allow the JDK APIs and accept their cost
* Document the replacements without enforcing them

## Decision Outcome

Chosen option: **ban them and use the ph-commons replacements**, because the replacements are drop-in,
the cost of the JDK versions adds up in library code that runs in every application, and only an
automated ban keeps the rule from eroding.

* `ByteArrayInputStream` / `ByteArrayOutputStream`, `StringReader` / `StringWriter`,
  `BufferedInputStream` / `BufferedOutputStream` / `BufferedReader` / `BufferedWriter`,
  `PushbackInputStream` / `PushbackReader` -> the unsynchronized copies in
  `com.helger.base.io.nonblocking` (`NonBlockingByteArrayOutputStream`, `NonBlockingStringWriter`,
  ...).
* `java.util.Properties` -> `com.helger.base.rt.NonBlockingProperties`.
* `String#split`, `String#replace`, `String#replaceAll`, `String#replaceFirst` ->
  `StringHelper` (e.g. `getExplodedArray`) and `StringReplace` (e.g. `replaceAll`).
* Wrapper constructors and `new BigDecimal (double)` -> `valueOf (...)`.
* `DataInput#readUTF` / `DataOutput#writeUTF` -> `StreamHelper`.
* Where a JDK or third-party API forces a banned type (e.g. `java.security.Provider` extends
  `Properties`), the class is excluded in the forbidden-apis configuration with a reason
  ([ADR-0013](0013-enforce-forbidden-apis.md)).

### Consequences

* Good, because I/O and string handling avoid lock and regex overhead without any effort at the
  call site.
* Good, because the ban is enforced by the build wherever forbidden-apis runs.
* Bad, because developers must learn the replacement names, and code copied from elsewhere needs
  rewriting.
* Bad, because the rule only holds in projects that activate forbidden-apis
  ([ADR-0013](0013-enforce-forbidden-apis.md)).

## More Information

* Signatures: `com.helger:ph-forbidden-apis` `forbidden-apis-java9.txt` (groups "Use valueOf()
  instead", "Use non-blocking versions instead", "Use StringHelper methods instead").
* Replacements: ph-commons `ph-base` `com.helger.base.io.nonblocking.NonBlockingByteArrayOutputStream`,
  `com.helger.base.rt.NonBlockingProperties`, `com.helger.base.string.StringHelper`,
  `com.helger.base.string.StringReplace`.
* State 2026-12-19: no `new ByteArrayOutputStream` / `new ByteArrayInputStream` in ph-commons
  main code; the `NonBlocking*` classes are used in about 35 sibling repos.
* Related: [ADR-0013](0013-enforce-forbidden-apis.md), [ADR-0001](0001-ph-commons-as-jdk-extension-foundation.md).
