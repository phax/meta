---
status: accepted
date: 2026-12-17
decision-makers: Philip Helger
---

# MySQL / MariaDB tables always declare the `utf8mb4` charset

## Context and Problem Statement

Projects of the ecosystem that support MySQL / MariaDB (phoss AP, phoss SMP,
peppol-reporting, peppol-ap-support, ...) create their tables with Flyway migrations. A table
created without table options inherits the character set and collation of the database
(schema) it is created in, which the operator chooses, not the project.

When tables of one schema end up with different collations, a join or comparison of string
columns across them fails. This was reported in
[phax/phoss-ap#151](https://github.com/phax/phoss-ap/issues/151): after upgrading phoss AP
from 0.14.0 to 0.15.1 on MySQL 8.4, a query comparing `ap_claim.claim_key` with
`outbound_transaction.id` failed with
`Illegal mix of collations (utf8mb4_unicode_ci,IMPLICIT) and (utf8mb4_0900_ai_ci,IMPLICIT) for operation '='`.
The V1 tables were created with `DEFAULT CHARSET=utf8mb4` and so got the default collation of
`utf8mb4` (`utf8mb4_0900_ai_ci`), while `ap_claim` and `as4_duplicate_item` had no table
options and inherited the database default collation `utf8mb4_unicode_ci`. The unit tests run
against a stock `mysql:8.4` whose database default matches, so they did not catch it.

## Considered Options

* **No table options** — inherit the database default; require operators to create the
  database with a specific charset and collation.
* **Explicit charset and collation** — e.g. `DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci`
  on every table.
* **Explicit charset only** — `ENGINE=InnoDB DEFAULT CHARSET=utf8mb4` on every table, no
  `COLLATE`.

## Decision Outcome

Chosen option: **explicit charset only**, because it makes every table of a project use the
same charset and collation regardless of the database default, and it works on MySQL and
MariaDB alike. Without `COLLATE`, each table gets the default collation of `utf8mb4` of the
server it runs on, so all tables of one installation match. Hard-coding a collation such as
`utf8mb4_0900_ai_ci` would break on MariaDB, which uses different collation names and
defaults, and would cause the same mismatch there.

Rules:

* Every MySQL / MariaDB table is created with `ENGINE=InnoDB DEFAULT CHARSET=utf8mb4` and no
  explicit `COLLATE`.
* A released table created without it is fixed with a **new** Flyway migration
  `ALTER TABLE <name> CONVERT TO CHARACTER SET utf8mb4;`, never by editing an already released
  migration. In projects with Flyway scripts per database type, the other database types get
  an intentionally empty migration with the same version number.
* Documentation recommends creating the database with `DEFAULT CHARACTER SET utf8mb4`.

### Consequences

* Good, because joins and comparisons between tables of a project never fail with an
  "Illegal mix of collations" error, whatever the database default is.
* Good, because `utf8mb4` stores the full Unicode range, unlike MySQL's legacy `utf8`
  (`utf8mb3`).
* Good, because the same migration scripts work on MySQL and MariaDB.
* Bad, because the collation differs between MySQL and MariaDB servers (and possibly server
  versions), so sorting and case-insensitive comparison rules are not identical across
  installations.
* Bad, because tables not created by the project itself (e.g. the Flyway history tables) still
  inherit the database default; this is harmless as long as no query compares them with the
  project's tables.

## More Information

* Original report: [phax/phoss-ap#151](https://github.com/phax/phoss-ap/issues/151), fixed in
  phoss AP 0.15.2 by migration `V10`. The same issue in other components is tracked in
  [phax/peppol-reporting#30](https://github.com/phax/peppol-reporting/issues/30) and
  [phax/peppol-ap-support#10](https://github.com/phax/peppol-ap-support/issues/10).
* Upgrade notes: <https://github.com/phax/phoss-ap/wiki/Migrations>
* Related: [ADR-0033](0033-database-tables-always-have-a-primary-key.md) (every table has a
  primary key).
