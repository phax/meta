---
status: accepted
date: 2026-12-17
decision-makers: Philip Helger
---

# Every database table has a primary key

## Context and Problem Statement

Several projects of the ecosystem (phoss AP, phoss SMP, peppol-reporting,
peppol-ap-support, ...) own relational database schemas, created and evolved with Flyway
migrations for multiple database types (PostgreSQL, MySQL/MariaDB, Oracle, DB2, ...).
Some tables were created without a primary key, typically log, history and report tables
that are only ever appended to and never looked up by a single row.

MySQL InnoDB Cluster (Group Replication) rejects writes to such tables: the `CREATE TABLE`
succeeds, but the first `INSERT` fails with
`ERROR 3098: The table does not comply with the requirements by an external plugin.`
This was reported for `peppol_reporting_item`, `peppol_report` and `peppol_sending_report`
in [phax/phoss-ap#153](https://github.com/phax/phoss-ap/issues/153). The server options
`sql_require_primary_key` and `sql_generate_invisible_primary_key` are no reliable way out:
operators may have to disable them because other applications on the same cluster (phoss
SMP in that report) fail with them enabled. A decision is needed on whether a primary key is
optional for tables that do not need one functionally.

## Considered Options

* **Primary key only where the application needs one** — append-only tables stay without a
  key; operators of clustered databases add one themselves (e.g. an invisible surrogate
  column) after the table was created.
* **Rely on database server settings** — expect `sql_generate_invisible_primary_key` (MySQL)
  or similar features to add a key automatically.
* **Every table has a primary key** — on every database type, without exception; a
  surrogate key column is added when no natural key exists.

## Decision Outcome

Chosen option: **every table has a primary key**, because it is the only option that works
on every supported database and cluster setup without manual operator steps, and it does not
depend on server settings that are database-specific and may be disabled for other reasons.

Rules:

* Every table gets a primary key on every database type, also log, history and report tables
  that are only ever appended to.
* When no natural key exists, add a generated surrogate key column (e.g. `id`).
* A released table without a primary key is fixed with a **new** Flyway migration that adds
  one, never by editing an already released migration. In projects with Flyway scripts per
  database type, every database type gets the migration with the same version number.
* Schema migrations should run at application startup, not lazily on first use, so that a
  schema problem surfaces at deployment time and not on the first (possibly scheduled) use.

### Consequences

* Good, because the schemas run unchanged on MySQL InnoDB Cluster / Group Replication and
  other setups that require primary keys, with no manual runbook step per installation.
* Good, because rows can be addressed uniquely, which helps replication, row-based binary
  logging, tooling and manual maintenance.
* Bad, because append-only tables carry an extra surrogate column and index they do not need
  functionally.
* Bad, because operators who already worked around a missing key (e.g. with an invisible
  `cluster_pk_id` column) must remove their workaround before the fixing migration runs, or it
  fails with `ERROR 1068: Multiple primary key defined`.

## More Information

* Original report: [phax/phoss-ap#153](https://github.com/phax/phoss-ap/issues/153), fixed in
  phoss AP 0.15.2 via peppol-reporting 5.1.0 (migration `V2`,
  [phax/peppol-reporting#31](https://github.com/phax/peppol-reporting/issues/31)) and
  peppol-ap-support 3.0.0 (migration `V3`).
* Upgrade notes for that fix: <https://github.com/phax/phoss-ap/wiki/Migrations>
