---
status: accepted
date: 2026-12-22
decision-makers: Philip Helger
---

# Branching decisions are never based on error message texts

## Context and Problem Statement

Code that handles an error often has to decide what to do next: retry, suspend a remote party, report a negative answer, give up.
When the thrown exception or error carries no machine-readable information, the caller falls back to checking the message text (`getMessage ().endsWith (...)`).
Messages are written for humans and change without notice, so such checks break silently.
Example: phase4 4.9.0 changed the end of the "no Service Metadata" message from `- server error` to `- no ServiceMetadata found`, after which phoss-ap counted every lookup of an unregistered receiver as an SMP failure and its circuit breaker suspended healthy SMPs (phax/phoss-ap#158).

## Considered Options

* **Never branch on message texts; the thrower provides a type, an error code or a status code.**
* **Allow message checks, protected by tests** that pin the expected texts.
* **Keep the message texts stable** and treat them as API.

## Decision Outcome

Chosen option: **never branch on message texts**, because only a typed contract survives changes of the wording, and the compiler shows every caller when the contract changes.

* Code never chooses a code path based on the text of an exception or error: no `getMessage ()`, `getLocalizedMessage ()`, `toString ()` or error text combined with `equals`, `startsWith`, `endsWith`, `contains`, `indexOf`, `matches` or a regular expression to decide what happens next.
* A library that throws provides what callers need to decide: a dedicated exception subtype, an error code enum on the exception (e.g. phase4 `Phase4SMPException.getErrorCode ()` with `ESmpLookupErrorCode`), an error ID of an `IError` ([ADR-0046](0046-typed-error-model.md)) or a status code.
  When a caller needs to tell two failures apart and the library offers no such information, the library is extended - the caller does not parse the text.
* Messages are for humans (logs, UI, reports) and may change in any release, including patch releases.
  Changing a message is no breaking change in the sense of [ADR-0038](0038-deprecation-and-breaking-change-policy.md).
* Codes defined by a standard or a third-party API are codes, not texts, and may be used: HTTP status codes, `SQLException.getSQLState ()` / `getErrorCode ()`, ebMS error codes, SOAP fault codes.
* Exception: a third-party API outside the phax ecosystem that offers nothing but a text.
  Then the text check lives in exactly one dedicated, unit-tested classifier method, whose Javadoc names the upstream API and why no better information is available.
* Tests may assert on message texts.

### Consequences

* Good, because rewording a message can no longer change the behaviour of a caller.
* Good, because the error cases become part of the API, documented and visible to the compiler.
* Bad, because libraries need an error code or exception subtype for every case callers want to tell apart, which is more API to maintain than a message.
* Bad, because the fix for a missing code is in the library, so a caller may have to wait for a release.

## More Information

* Trigger: phax/phoss-ap#158; phase4 `ESmpLookupErrorCode` (since 4.9.4) replaces the message checks in phoss-ap `SmpLookupFailureClassifier`.
* Related: [ADR-0016](0016-semantic-state-enums-as-return-types.md), [ADR-0038](0038-deprecation-and-breaking-change-policy.md), [ADR-0046](0046-typed-error-model.md).
