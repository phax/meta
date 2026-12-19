---
status: accepted
date: long-standing convention, recorded 2026-12-19
decision-makers: Philip Helger
---

# JAXB documents are read and written via a `GenericJAXBMarshaller` subclass

## Context and Problem Statement

Schema-bound documents are handled with JAXB classes generated from XSDs
([ADR-0025](0025-generate-code-from-authoritative-sources.md)). Using `JAXBContext`,
`Marshaller` and `Unmarshaller` directly repeats the same setup everywhere (context caching,
schema validation, namespace prefixes, charset, error handling), and is easy to get wrong in OSGi
or application-server class loading.

## Considered Options

* One `GenericJAXBMarshaller` subclass per document type
* Direct use of the JAXB API at each call site
* A project-specific JAXB utility per repository

## Decision Outcome

Chosen option: **a `GenericJAXBMarshaller` subclass per document type**, because it puts type,
schemas and root element of a document in one place and gives every document the same read,
write and validation behaviour.

* For each document type there is one marshaller class (e.g. `UBL21Marshaller` for UBL 2.1)
  that passes the JAXB class, the XSD `ClassPathResource`s and the root element `QName` to the
  `GenericJAXBMarshaller` constructor.
* XSD resources are `ClassPathResource`s with an explicit `ClassLoader` (the constructor checks
  this, for OSGi); schemas are cached in `XMLSchemaCache`.
* Reading validates against the XSDs by default (`setUseSchema`); validation events can be
  collected into an `ErrorList` ([ADR-0046](0046-typed-error-model.md)); read failures return
  `null` and go to the exception callbacks
  ([ADR-0047](0047-read-apis-return-null-and-report-via-callbacks.md)).
* Direct use of `JAXBContext` is limited to ph-jaxb itself and tools that cannot depend on it.

### Consequences

* Good, because each document type is read and written the same way, with validation on by
  default.
* Good, because context and schema caching and class-loader handling are solved once.
* Bad, because every document type needs a (small) class, and the marshaller's setters return
  the base type until [ADR-0031](0031-self-typed-fluent-mutators.md) is applied in the next
  major version.

## More Information

* ph-commons `ph-jaxb` `com.helger.jaxb.GenericJAXBMarshaller`,
  `com.helger.jaxb.builder.JAXBBuilderDefaultSettings`.
* Examples: ph-ubl `ph-ubl21` `com.helger.ubl21.UBL21Marshaller`; about 79 subclasses in 23
  sibling repos (ph-ubl, ph-cii, peppol-commons, phase4, ...).
* Related: [ADR-0024](0024-micro-dom-xml-model.md),
  [ADR-0025](0025-generate-code-from-authoritative-sources.md).
