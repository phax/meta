---
status: accepted
date: 2026-12-16
decision-makers: Philip Helger
---

# Escape values controlled by a remote party before logging them

## Context and Problem Statement

The server products of the ecosystem (phase4, phoss-ap, phoss-smp) log values that come from the
other side of a network connection: message IDs, participant and document identifiers, HTTP and
MIME headers, texts of received errors and SOAP Faults, exception messages that carry them. A value
with a line break or other control characters can forge additional log entries or break log
parsers (log injection, CWE-117). Escaping at the logging backend cannot be relied on, because the
library does not control the application's logging configuration.

## Considered Options

* **Escape in the code at the log call** with `LogEscapeHelper.getEscaped (...)` from ph-commons.
* **Escape in the logging backend** (layout pattern with an encoder).
* **Do not escape** and rely on log consumers to handle control characters.

## Decision Outcome

Chosen option: **escape at the log call with `LogEscapeHelper`**, because it protects every
application regardless of its logging backend and keeps the decision next to the code that knows
which values are remote-controlled.

* Every value controlled by a remote party is passed through `LogEscapeHelper.getEscaped (...)`
  before it becomes part of a log message (`\r`, `\n`, `\t` and `\uXXXX` for other control
  characters).
* Only the log output is escaped. Values that are sent on the wire, stored or passed to SPIs and
  callbacks stay unchanged.
* Log prefixes built from a remote value (e.g. a message ID) are built from the escaped value.
* Debug dumps of complete multi-line documents (XML, MIME) are not escaped; they are not single
  log entries anyway.

### Consequences

* Good, because forged log entries are impossible for the escaped values, independent of the
  logging backend.
* Good, because the rule is grep-able (`LogEscapeHelper`), so reviews and checks can find
  unescaped remote values.
* Bad, because deciding which values are "remote-controlled" needs judgement at every log call, and
  a missed value is not detected automatically.
* Bad, because escaped values in the log differ from the original values (e.g. `\n` instead of a
  line break), which can surprise someone searching the log for the raw value.

## More Information

* ph-commons `ph-base` `com.helger.base.log.LogEscapeHelper` (since ph-commons 12.9.3).
* Used in phase4 (`phase4-lib` and the servlet modules, see phase4 issue #425), phoss-ap
  (`phoss-ap-core` `com.helger.phoss.ap.core.inbound.InboundOrchestrator`) and phoss-smp
  (`phoss-smp-backend` `com.helger.phoss.smp.exchange.ImportLogger`).
* Related: [ADR-0007](0007-slf4j-inline-string-concatenation.md).
