---
status: accepted
date: 1996 — long-standing convention
decision-makers: Philip Helger
---

# Hungarian notation and scope prefixes

## Context and Problem Statement

Across a large, long-lived, single-maintainer-led codebase, being able to read a
variable's type and scope from its name — without an IDE, in a code review, in a diff,
or in a log — has ongoing value. A consistent naming scheme also makes the automated
coding-style checks (`com.helger.meta.tools.codingstyleguide`) tractable.

## Considered Options

* **Hungarian notation with a single-letter type prefix plus scope prefixes**
  (`m_sName`, `s_aForwarder`, `DEFAULT_VALUE`).
* **Plain modern-Java naming** (no type prefixes; rely on the IDE and types).

## Decision Outcome

Chosen option: **Hungarian notation with scope prefixes**, applied uniformly:

* Type prefix: `a` (object/array), `b` (boolean), `c` (char), `d` (double), `e` (enum),
  `f` (float), `n` (byte/short/int/long), `s` (String).
* Scope prefix: `m_` (instance field), `s_` (static field); `static final` constants use
  `UPPER_CASE` without a prefix (`LOGGER` is the standing exception).
* Type naming: interfaces `I…` (mutating variants `IMutable…`), enums `E…`, abstract
  classes `Abstract…`.
* Private methods start with `_` and are not declared `final` (they are implicitly
  final).
* There is no exception for fields that a framework binds by their name. Both known cases have
  a workaround that keeps the Hungarian field name:
  * Maven plugin parameters (`@Parameter` from `maven-plugin-annotations`): the public
    configuration name is given with `name = "sourceDirectory"` (plus `property = "..."` for the
    user property), and the mojo has a public setter `setSourceDirectory (...)`. Maven injects a
    configured value through a setter or a field of the parameter name, so with a `name` that
    differs from the field name the setter is required. Read-only parameters filled from an
    expression (e.g. `@Parameter (defaultValue = "${project}", readonly = true, required = true)
    private MavenProject m_aProject;`) need neither, because nobody configures them by name.
    `@Component` fields are injected by type and simply use the Hungarian name as well.
    Mojos still declared with the legacy Javadoc tags (`@goal`, `@parameter`) are converted to
    the annotations, because the tags cannot separate the parameter name from the field name.
  * Picocli (`@Option`, `@Parameters`): options always declare their names explicitly
    (`@Option (names = { "-v", "--verbose" }) boolean m_bVerbose;`), and positional parameters
    declare a `paramLabel` (`@Parameters (paramLabel = "FILE") List <File> m_aFiles;`), because
    the usage help otherwise shows the field name. `@Mixin`, `@Spec` and `@ParentCommand`
    fields are never visible to the user (`m_aLogOptions`, `m_aSpec`).

The consistency itself is the value: it is applied everywhere and enforced by tooling.

### Consequences

* Good, because type and scope are visible everywhere a name appears, including outside
  the IDE.
* Good, because the uniformity makes automated style checks and the "find illegal
  constants" regex feasible.
* Good, because it avoid common mistakes with the `this` keyword.
* Bad, because Hungarian notation is out of fashion and unfamiliar to most Java
  developers, adding a learning curve and friction for external contributions.
* Bad, because a type change requires a rename to stay consistent.

## More Information

* [`CodingStyleguide.md`](../../CodingStyleguide.md), "Naming conventions".
* Enforced in part by `com.helger.meta.tools.codingstyleguide` (ASM-based checks).
* Refinement (2026-12-19): established exceptions to the type prefix rule - the parameter of
  `equals (final Object o)` is `o` (209 of 209 overrides in ph-commons), caught exceptions are
  `ex` (`ex2` when nested), and lambda parameters may be short (`x -> ...`). Code ported from
  third parties (e.g. ThreeTen-Extra `OffsetDate`, Jama `Matrix` in ph-commons) is converted:
  its fields follow the scope and type prefixes, its origin and author stay in the Javadoc, and it
  is registered as a third-party module. Local variables of ported code may still deviate.
* Refinement (2026-12-23): Maven plugin parameters and Picocli options are no exception (see the
  Decision Outcome for the workarounds). Precedents: ph-schematron `SchematronPreprocessMojo`
  (`@Parameter (name = "sourceFile", ...)` with `setSourceFile`) and `CliLogOptions`
  (`m_bVerbose`), ph-css `CSSCompressMojo` (converted from the Javadoc tags in 8.4.2).
* Refinement (2026-12-28): a local variable that holds the value the method returns may be named
  `ret` without a type prefix, whatever its type
  (`final ICommonsList <File> ret = new CommonsArrayList <> ();` ... `return ret;`).
  The name `ret` is used solely for that purpose, never for any other local variable.
