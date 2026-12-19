---
status: accepted
date: long-standing convention, recorded 2026-12-19
decision-makers: Philip Helger
---

# Read and parse APIs return `null` and report via exception callbacks

## Context and Problem Statement

Reading XML, JSON or JAXB documents fails often and for expected reasons (malformed input,
schema violations). Checked exceptions on every read method force boilerplate on callers that
only want "the document or nothing", while swallowing the exception silently hides the reason.

## Considered Options

* Return `null` on failure and pass the exception to configurable `IExceptionCallback`s
* Throw checked exceptions
* Throw unchecked exceptions

## Decision Outcome

Chosen option: **`null` plus exception callbacks**, because callers get a simple contract
(`@Nullable` result) while the reason is still reported - by default to the log, and to any
callback the caller registers.

* Read methods are `@Nullable` and documented "or `null` if reading fails" (e.g. all
  `DOMReader.readXMLDOM` overloads, `JsonReader`, `GenericJAXBMarshaller.read`).
* Exceptions are passed to `IExceptionCallback <EXTYPE>` implementations (an `ICallback`,
  [ADR-0022](0022-callback-lists.md)) held in a `CallbackList` of the settings or the
  marshaller. Process-wide defaults (e.g. `DOMReaderDefaultSettings.exceptionCallbacks ()`) are
  copied into each settings instance.
* Ready-made callbacks: logging ones as defaults (e.g. `XMLLoggingExceptionCallback` in
  `DOMReaderDefaultSettings`, `LoggingExceptionCallback` in ph-diagnostics), and
  `CollectingExceptionCallback` / `CollectingExceptionListCallback` to collect exceptions.
* Write methods return `ESuccess` ([ADR-0016](0016-semantic-state-enums-as-return-types.md));
  file operations return a `FileIOError` instead of throwing.

### Consequences

* Good, because the common case needs no try/catch, and the reason is never lost.
* Good, because callers can collect exceptions (e.g. for a UI) without changing the API.
* Bad, because a caller that ignores the `null` gets a `NullPointerException` later, away from
  the cause.
* Bad, because the reason is not part of the return value; a caller who needs it must register
  a collecting callback first.

## More Information

* ph-commons `ph-base` `com.helger.base.callback.exception.IExceptionCallback`;
  `ph-xml` `com.helger.xml.serialize.read.DOMReader`; `ph-json`
  `com.helger.json.serialize.JsonReader`; `ph-io` `com.helger.io.file.FileOperations`.
* Related: [ADR-0016](0016-semantic-state-enums-as-return-types.md),
  [ADR-0022](0022-callback-lists.md), [ADR-0046](0046-typed-error-model.md).
