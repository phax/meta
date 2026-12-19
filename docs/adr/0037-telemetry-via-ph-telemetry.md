---
status: accepted
date: TODO — ph-telemetry started in 2026-06; this ADR records the conventions of the projects that adopted it
decision-makers: Philip Helger
---

# Tracing and metrics via ph-telemetry, never with a backend in a library

## Context and Problem Statement

Some projects want to emit tracing spans and metrics (phase4, phoss-ap, ph-oton, ph-db,
ph-schematron, kaltblut). Depending on the OpenTelemetry API directly would put a large dependency
into every downstream application and force one backend. Without common rules, each project would
also decide differently about what may be recorded, which matters for privacy (participant
identifiers) and for the cost of metric backends (high-cardinality attributes).

Telemetry is optional: this ADR does not require any project to emit telemetry. It defines the
style **when a project does**.

## Considered Options

* **ph-telemetry** (`Telemetry` / `TelemetryMetrics` facades, SPI-based backends, no-op default).
* **OpenTelemetry API directly** in the libraries.
* **Micrometer** or another metrics facade.

## Decision Outcome

Chosen option: **ph-telemetry**, because it gives libraries a dependency-light, vendor-neutral API
that is a no-op unless the application registers a backend (OpenTelemetry, Java Flight Recorder or
a custom SPI).

When a project emits telemetry:

* It uses ph-telemetry only, never the OpenTelemetry API directly. Libraries never register a
  backend; only applications (webapps, CLIs) do.
* Span, attribute and instrument names are constants in one class of the project (e.g. phase4
  `CPhase4Telemetry`), the instruments are created in one place (e.g. phase4 `Phase4Metrics`).
* Personal or participant identifiers (e.g. Peppol C1/C4 participant IDs) are never recorded.
* High-cardinality values (message IDs, conversation IDs, document type and process IDs, host
  names) go on spans only, never on metric attributes.
* Tests use a capturing test backend; they must cope with instruments that were already created as
  no-ops by another test in the same JVM.

### Consequences

* Good, because libraries can emit telemetry unconditionally without forcing a dependency or a
  backend on applications.
* Good, because privacy and cardinality rules are the same in every project.
* Bad, because ph-telemetry is one more abstraction layer to keep in step with OpenTelemetry
  features.
* Bad, because the static facades make test isolation harder (instruments are created once per
  JVM).

## More Information

* ph-telemetry `ph-telemetry` `com.helger.telemetry.Telemetry` and
  `com.helger.telemetry.TelemetryMetrics`; backends in `ph-telemetry-otel` and `ph-telemetry-jfr`.
* Users: phase4 `phase4-lib` `com.helger.phase4.telemetry.CPhase4Telemetry` /
  `com.helger.phase4.telemetry.Phase4Metrics`; phoss-ap (`phoss-ap-core`, `phoss-ap-otel`);
  ph-oton, ph-db, ph-schematron, kaltblut.
* Related: [ADR-0019](0019-spi-serviceloader-extensibility.md).
