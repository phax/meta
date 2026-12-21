---
status: accepted
date: long-standing convention, recorded 2026-12-19
decision-makers: Philip Helger
---

# XML processing is secure by default

## Context and Problem Statement

XML parsers support DTDs, external entities and external resources by default. With untrusted
input this enables XXE, SSRF, local file disclosure and entity-expansion denial of service
([ADR-0011](0011-prefer-xml-over-json.md) names these as the price of choosing XML). The JDK
defaults are not reliable: an external parser on the classpath (e.g. Apache Xerces) may change
them.

## Considered Options

* Harden all factories and resolvers centrally in ph-xml and require opt-in for anything unsafe
* Leave the JDK defaults and harden at the call sites that read untrusted XML
* Rely on the JDK defaults

## Decision Outcome

Chosen option: **central hardening with explicit opt-in**, because the safe configuration must be
what a caller gets without thinking about it, and only a central place can keep it consistent.

* XML is read via ph-xml (`DOMReader`, `MicroReader`, `SAXReader`, `XMLFactory`), not via
  `DocumentBuilderFactory.newInstance ()` / `SAXParserFactory.newInstance ()` set up by hand.
* `XMLFactory` sets `FEATURE_SECURE_PROCESSING`, disallows `DOCTYPE` declarations and disables
  external general and parameter entities and the loading of external DTDs - explicitly, even
  where the JDK default already does so, because an external parser may not.
* The default resolvers (`DefaultEntityResolver`, `SimpleLSResourceResolver`,
  `DefaultTransformURIResolver`) block remote URL schemes unless `setAllowedRemoteSchemes`
  allows them, and `SimpleLSResourceResolver` answers external DTD requests with an empty DTD
  unless `setLoadExternalDtds (true)` (since ph-commons 12.9.1). The checks are in `final`
  methods, so subclasses cannot bypass them.
* Relaxing any of these is an explicit setting at the call site, for trusted input only.

### Consequences

* Good, because XXE, SSRF and entity expansion are prevented for every caller of ph-xml.
* Good, because the decision is made once and covered by the ph-xml tests.
* Bad, because legitimate documents with DTDs or remote includes fail until the caller opts in,
  which can surprise users of older versions (each tightening is a release note,
  [ADR-0039](0039-release-notes-news-and-noteworthy.md)).

## More Information

* ph-commons `ph-xml` `com.helger.xml.XMLFactory`, `com.helger.xml.sax.DefaultEntityResolver`,
  `com.helger.xml.ls.SimpleLSResourceResolver`,
  `com.helger.xml.transform.DefaultTransformURIResolver`.
* Related: [ADR-0011](0011-prefer-xml-over-json.md), [ADR-0024](0024-micro-dom-xml-model.md),
  [ADR-0036](0036-escape-remote-values-in-logs.md).
* Refinement (2026-12-20): a module that deliberately does not depend on ph-xml (to keep its dependencies
  small) may set up a JDK parser factory itself, if it hardens it explicitly in one central helper:
  `FEATURE_SECURE_PROCESSING` on, external general and parameter entities off, loading of external
  DTDs off, `ACCESS_EXTERNAL_DTD` / `ACCESS_EXTERNAL_SCHEMA` empty, and an entity resolver that
  resolves nothing (set on the `XMLReader` directly, because `SAXParser.parse (…, DefaultHandler)`
  replaces it with the handler). The reason for not using ph-xml is documented. Example: phive
  `phive-binary` `com.helger.phive.binary.validator.SecureSAXParserHelper` (phive-binary depends only
  on ph-commons base modules).
