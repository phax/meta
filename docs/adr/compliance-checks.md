# ADR compliance checks

How to check a project against each ADR in this directory cheaply. It is used by the
`adr-check` and `adr-audit` skills. The ADR text is authoritative; this file is only a
helper. Every ADR file `NNNN-*.md` here has exactly one section `## NNNN - <title>` below.
When an ADR is added, add its section in the same change (see [README](README.md)); a
missing section makes the skills check that ADR from its *Decision Outcome* alone and report
the gap.

Unless stated otherwise, search `src/main/java` of all modules and exclude `target/` and
generated sources. Use `grep -rn` / `grep -rnE` (BSD grep on macOS: no `\b`, no `\w` in basic
regexes - use `-E` and `[[:<:]]` / `[[:>:]]` or plain context instead).

## 0000 - Record architecture decisions using MADR
Meta-ADR about the ADR process. N/A for a target project, unless it has its own `docs/adr/`:
then its files follow the MADR structure (`status`/`date` front matter, *Context and Problem
Statement*, *Considered Options*, *Decision Outcome*, *Consequences*) and it holds only
project-specific decisions, not copies of cross-cutting ones.

## 0001 - ph-commons as the JDK-extension foundation
- Modules with Java code depend (directly or transitively) on ph-commons artefacts
  (`com.helger.commons:*`, e.g. `ph-base`, `ph-commons`, `ph-collection`).
- Flag utility libraries that duplicate ph-commons: `org.apache.commons:commons-lang3`,
  `commons-collections*`, `commons-io`, `com.google.guava:guava` in the POMs
  (`grep -n 'commons-lang3\|commons-collections\|commons-io\|guava' $(find . -name pom.xml -not -path '*/target/*')`).
  A transitive dependency of a third-party library is not a violation.
- Exempt: JDK-extension projects themselves and projects without ph-base on purpose
  (e.g. ph-isorelax).

## 0002 - Avoid the Java Stream API
- Grep: `\.stream ?\(`, `\.parallelStream ?\(`, `import java\.util\.stream`, `Collectors\.`,
  `Stream\.of`, `IntStream`, `Arrays\.stream`.
- Allowed exception: scanning several nested collection layers. Report hits with count; judge
  each against the exception.

## 0003 - ph-commons collection types
- Public/protected methods returning `List<`, `Set<`, `Map<`, `ArrayList<`, `HashMap<`,
  `Collection<` instead of `ICommonsList`/`ICommonsSet`/`ICommonsMap`/`ICommons...`.
  Grep e.g. `public [A-Za-z<> ,]*(List|Set|Map|Collection) ?<` and filter out `ICommons`.
- Parameter types `List`/`Map`/`Iterable` are correct, not a violation.
- `new ArrayList`, `new HashMap`, `new HashSet` in production code are minor deviations
  (prefer `CommonsArrayList` etc.).

## 0004 - Hungarian notation and scope prefixes
- Fields: instance `m_` + type prefix, static `s_` + type prefix, `static final` in
  `UPPER_CASE`, logger `LOGGER`. Grep for field declarations not following it, e.g.
  `private (final )?[A-Za-z<>\[\], ]+ [a-z][A-Za-z0-9]* *[;=]` (no `m_`), and
  `private static (?!final)...` without `s_`.
- Type prefix matches type: `s` String, `n` int/long/short/byte, `b` boolean, `c` char,
  `d` double, `f` float, `e` enum, `a` everything else. Sample-check locals and parameters.
- Private methods start with `_` and are not `final`:
  `grep -rnE 'private (static )?[A-Za-z<>\[\], ]+ [a-zA-Z][A-Za-z0-9]* ?\(' | grep -v ' _'`
  (filter constructors), and `private (static )?final [^=]*_[a-zA-Z]+ ?\(`.
- Type names: interfaces `I...`, enums `E...`, abstract classes `Abstract...`:
  `grep -rnE 'interface [^I][A-Za-z]*|enum [^E][A-Za-z]*|abstract class [^A]'`.

## 0005 - JSpecify nullability annotations
- Imports come from `org.jspecify.annotations` (`NonNull`, `Nullable`), not
  `javax.annotation.Nonnull`/`Nullable` (JSR-305) and not `jakarta.annotation`:
  `grep -rn 'import javax.annotation.Nonnull\|import javax.annotation.Nullable'`.
  Note: older code may still use JSR-305 - report the count.
- Non-primitive parameters and return values of public/protected methods carry `@NonNull` or
  `@Nullable` (`@Nonempty` where empty is not allowed). Sample several classes per module;
  hunt for Javadoc "may be null" / "may be <code>null</code>" without `@Nullable`.

## 0006 - Return copies of collections
- Public methods returning collections or arrays carry `@ReturnsMutableCopy`,
  `@ReturnsMutableObject` or `@ReturnsImmutableObject`.
  Grep the `ICommons...`/array-returning public methods and check the preceding lines.
- A reason string on `@ReturnsMutableObject` is optional; its absence is not a deviation.

## 0007 - SLF4J logging with inline string concatenation
- Logger: `private static final Logger LOGGER = LoggerFactory.getLogger (X.class);`
  (occasionally `protected`). Flag `s_aLogger`, `log`, `logger`, `LOG`:
  `grep -rnE 'Logger [a-zA-Z_]+ *= *LoggerFactory' | grep -v ' LOGGER '`.
- Placeholders: `grep -rnE 'LOGGER\.(trace|debug|info|warn|error) *\(.*\{\}'`.
- Class literal matches the enclosing class (copy-paste errors).
- `String.format` in log calls is a deviation too.

## 0008 - Thread-safety via ReadWriteLock
- Shared mutable state uses `SimpleReadWriteLock` (`m_aRWLock`) with `readLockedGet` /
  `writeLocked...`, not `synchronized` blocks or raw `ReentrantReadWriteLock`:
  `grep -rn 'synchronized\|new ReentrantReadWriteLock\|new ReentrantLock'`.
- Classes declare `@Immutable`, `@ThreadSafe` or `@NotThreadSafe`
  (`com.helger.annotation.concurrent` or older `javax.annotation.concurrent`). Count public
  classes without any of them; report as MOSTLY when only some lack it.
- Fields guarded by the lock carry `@GuardedBy ("m_aRWLock")` where used.

## 0009 - JDK 17 baseline with a multi-JDK CI matrix
- Libraries: `java.version` / `maven.compiler.release` is 17 (or inherited from the parent
  POM). Applications may use a newer LTS - check the project type first.
- `.github/workflows/*.yml`: matrix over Java 17, 21, 25 on `ubuntu-latest`; only the 17 job
  deploys (`-P release-snapshot`), the others run `mvn install`.
- Compare with the project's `EProject` entry in meta (JDK level).

## 0010 - Sibling-repo layout with meta as single source of truth
- The project is checked out as a sibling of `meta` and has an `EProject` (or
  `EProjectDeprecated`) entry; each Maven module that is a project of its own has its entry.
- Version and JDK in `EProject` match the POM.
- Report missing or stale entries; fixing them is a change in meta.

## 0011 - Prefer XML over JSON
- Where the project defines its own data, configuration or persistence format, it is XML
  unless a use case calls for JSON (web APIs, interop). MANUAL in most cases: list the
  JSON formats the project defines and whether the reason is obvious.

## 0012 - Apache 2.0 licence, single copyright holder
- Every `.java` file (main and test) starts with the Apache 2.0 header naming Philip Helger:
  `grep -rL 'Licensed under the Apache License, Version 2.0' --include='*.java' .` (exclude
  `target/`); and `grep -rL 'Philip Helger' --include='*.java'`.
- The year range ends in the current year (tooling keeps it current; an old end year is minor).
- Root `LICENSE` file is Apache 2.0; POM `<licenses>` says Apache 2.0.

## 0013 - Enforce API hygiene with forbidden-apis
- The `de.thetaphi:forbiddenapis` plugin runs. `com.helger:parent-pom` only configures it in
  `<pluginManagement>` (version, bundled signatures, `check` and `testCheck` executions), so the
  project must activate it in `<build><plugins>` of its root POM (or of every module with Java
  code), usually with the `ph-forbidden-apis` signatures artifact as in ph-commons and ph-web.
  A parent of `parent-pom` alone is **not** enough. Check that the root POM's parent is
  `parent-pom`, that a `<plugin>` with `forbiddenapis` exists outside `<pluginManagement>`, and
  that no module skips it
  (`grep -rn 'forbiddenapis\|forbiddenapis.skip' $(find . -name pom.xml -not -path '*/target/*')`;
  in zsh use `find ... -exec grep -n ... {} +`, because `$(...)` is not word-split).
- Class `<excludes>` in the plugin configuration need a comment with the reason (e.g.
  `java.security.Provider extends java.util.Properties`); list them.
- Local suppressions (`@SuppressForbidden`) need a reason; list them.

## 0014 - Do not declare serialVersionUID
- `grep -rn 'serialVersionUID' --include='*.java'` - every hit is a deviation (also in tests).

## 0015 - No constant-only interfaces
- Interfaces with only fields and no methods: list `interface` files and inspect those that
  contain `=` but no `(`-declarations. Also flag classes that `implements` such an interface
  only to get the constants.

## 0016 - Semantic state enums as return types
- Mutating methods (`add`, `remove`, `set...` on managers/registries, `delete...`,
  `update...`) return `EChange` / `ESuccess` / `EContinue` / `EValidity` where an outcome is
  meaningful, not `boolean`. Grep `public boolean (add|remove|delete|update|register|unregister)`.
- Plain `void` setters of simple beans and self-typed mutators (ADR-0031) are fine.

## 0017 - Typed-ID pattern
- Domain objects and enums with an identity implement `IHasID<String>` (or another ID type):
  `grep -rn 'IHasID'`. Enums used for persistence or lookup that have no ID and rely on
  `name ()` / `ordinal ()` are deviations: `grep -rn '\.name ()\|\.ordinal ()\|valueOf ('`
  in persistence/serialisation code.
- Enums with ID provide a `getFromIDOrNull` / `getFromIDOrDefault` via `EnumHelper`.

## 0018 - Fine-grained trait interfaces
- Types expose capabilities through ph-commons traits (`IHasID`, `IHasName`,
  `IHasDisplayName`, `IHasSize`, `IHasDescription`, ...) instead of ad-hoc getters with the
  same meaning. MANUAL/sample-based; report clear duplicates of existing traits.

## 0019 - SPI / ServiceLoader extensibility
- Every `META-INF/services/*` entry names an existing class annotated `@IsSPIImplementation`,
  and every `@IsSPIImplementation` class is listed in a services file:
  `find . -path '*/META-INF/services/*' -not -path '*/target/*'` and
  `grep -rln '@IsSPIImplementation'`; cross-check both lists.
- SPI interfaces carry `@IsSPIInterface`.
- Implementations are loaded via `ServiceLoaderHelper` / `ServiceLoader`, not classpath
  scanning.

## 0020 - Builder pattern with IBuilder<T>
- Classes named `*Builder` implement `IBuilder<T>` and have a `build ()` method:
  `grep -rnE 'class [A-Za-z0-9_]*Builder' | grep -v 'IBuilder'`. Include digits in the class
  name pattern (`Bootstrap5DateTimePickerFormatBuilder`), and check multi-line declarations
  and nested `static class Builder` by reading the hit.
- Exception: a builder with several derived results via specific getters instead of one
  `build ()` (e.g. `IDateFormatBuilder` implementations) is compliant without `IBuilder`.
- Deviation: a mutable object that is itself the result (fluent setters, no separate product,
  e.g. a CSS class provider) but is named `*Builder`. Deprecated `*Builder` subclasses that
  only keep an old name alive are reported as deprecated, not as violations.
- N/A when the project has no builders.

## 0021 - Value equality via EqualsHelper / HashCodeGenerator
- `equals` implementations use `EqualsHelper.equals` for fields that can be null, arrays or
  floating point; `hashCode` uses `new HashCodeGenerator (this).append (...).getHashCode ()`.
  Flag `Objects.equals`, `Objects.hash`, `Arrays.equals`, hand-written `31 *` hash code:
  `grep -rn 'Objects.hash\|Objects.equals\|31 \*'`.
- `toString` uses `ToStringGenerator` (convention, minor).

## 0022 - In-process extensibility via callbacks
- Listener/observer hooks extend `ICallback` and are held in a `CallbackList`, not in a
  hand-written `List<Listener>`: `grep -rnE 'List ?<I?[A-Za-z]*(Listener|Callback|Handler)>'`.

## 0023 - Scopes and scoped singletons
- Application-wide singletons in web/scope-aware projects extend `AbstractGlobalSingleton` /
  `AbstractSessionSingleton` / `AbstractRequestSingleton`, not hand-written
  `private static Foo INSTANCE` with lazy init. N/A for plain libraries without scopes.
  `grep -rn 'static .* s_aInstance\|static .* INSTANCE *='`.

## 0024 - Micro-DOM as the in-memory XML model
- Hand-written XML reading/writing uses Micro-DOM (`IMicroDocument`, `MicroReader`,
  `MicroWriter`) and `IMicroTypeConverter`, not W3C DOM building by hand
  (`DocumentBuilderFactory`, `createElement`) or StAX:
  `grep -rn 'DocumentBuilderFactory\|createElementNS\|XMLStreamWriter\|XMLStreamReader'`.
- JAXB for schema-bound standard documents is correct (ADR-0025).

## 0025 - Generate code from authoritative sources
- Schema-bound classes come from `xjc` with `ph-jaxb-plugin` (check the `jaxb` plugin config
  in the POM for `-Xph-default-locale`/`ph-jaxb-plugin`), not hand-written copies of XSD types.
- Code-list enums are generated (generator `Main*` class present), not hand-maintained.
- Generated sources are not edited by hand (check for generated classes under `src/main/java`
  with a "generated" header that differ from the generator output - MANUAL).

## 0026 - Schematron for semantic validation beyond XSD
- Business rules from a specification that has Schematron are validated via `ph-schematron`
  with versioned `.sch` / XSLT resources, not re-implemented in Java. N/A when the project
  validates no specification documents.

## 0027 - HTTP access via ph-httpclient
- Outgoing HTTP uses `ph-httpclient` (`HttpClientManager`, `HttpClientSettings`) rather than
  `HttpURLConnection`, `java.net.http.HttpClient`, OkHttp, Spring `RestTemplate`/`WebClient`
  or a direct Apache HttpClient setup:
  `grep -rn 'HttpURLConnection\|java.net.http.HttpClient\|okhttp\|RestTemplate\|WebClient\|HttpClients.create'`.
- Domain-specific defaults live in a `HttpClientSettings` subclass.

## 0028 - Read-only / mutable interface split
- Interfaces containing setters/mutators are named `IMutable...` (or extend the read-only
  `I...`): list interfaces declaring `set[A-Z]`/`add`/`remove` methods whose name does not
  start with `IMutable`.
- Mutators on the mutable variant return `EChange`/`ESuccess` (ADR-0016).

## 0029 - BigDecimal for money and exact decimals
- No `float`/`double` for amounts, prices, rates, percentages, tax:
  `grep -rnEi '(double|float) [a-z_]*(amount|price|rate|percent|tax|vat|sum|total)'`.
- Amounts paired with a currency in a value object; no hard-coded scale/rounding
  (`setScale (2`, `RoundingMode.HALF_UP` scattered at call sites). N/A without money code.

## 0030 - Audited, tenant-scoped business-object base model
- Persistent business entities of applications build on `IBusinessObject` (ph-tenancy) with
  creation/modification/deletion stamps; soft deletion instead of physical deletion.
  N/A for libraries without persistent business entities and for projects persisting only
  technical data (logs, reports, transactions).

## 0031 - Self-typed fluent mutators
- Mutable classes with fluent setters in a hierarchy use `IGenericImplTrait<IMPLTYPE>` and
  `return thisAsT ();` instead of returning the base type or `this` cast by hand:
  `grep -rn 'return (IMPLTYPE) this\|return this;'` in setter-heavy class hierarchies.
- Do not confuse with builders (ADR-0020).

## 0032 - No CDI / DI container
- No dependency on CDI/Spring/Guice in library modules:
  `grep -rn 'jakarta.enterprise\|javax.enterprise\|javax.inject\|jakarta.inject\|org.springframework\|com.google.inject'`
  in `src/main/java` and POMs.
- Applications built on Spring Boot (e.g. phoss AP) may use Spring; the rule is that the
  ecosystem's library code must not *require* a container. Report Spring usage in reusable
  library modules as a violation, in the application module as N/A with a note.

## 0033 - Every database table has a primary key
- Find all table definitions: Flyway scripts (`find . -path '*/db/*' -name 'V*.sql' -not -path '*/target/*'`)
  and `CREATE TABLE` strings in Java.
- For **each table on each database type**, there is a `PRIMARY KEY` in its `CREATE TABLE`,
  or a later migration of the same database type adds one (`ADD PRIMARY KEY`,
  `ADD CONSTRAINT ... PRIMARY KEY`, `ADD COLUMN ... PRIMARY KEY`). Build a table x db-type
  matrix; a single table without a key on one db type is VIOLATES.
- Released migrations are not edited: compare with git history
  (`git log --oneline --follow -- <file>` with more than the creating commit after a release
  tag is suspicious; MANUAL if unclear).
- Flyway version numbers: each db-type folder has every version number (empty migrations
  with licence header and a comment for db types not affected); no version below an already
  released one was added later.
- Migrations run at application startup, not lazily on first use: find where
  `Flyway.configure` / `FlywayMigrationRunner` / the project's migration helper is called and
  check it is reached from startup code (servlet init, `@PostConstruct` of a startup bean,
  `main`), not from a request or scheduled job path.
- N/A without a database.

## 0034 - MySQL / MariaDB tables declare the utf8mb4 charset
- Every `CREATE TABLE` in the MySQL/MariaDB scripts ends with
  `ENGINE=InnoDB DEFAULT CHARSET=utf8mb4` (spacing/case may vary) and has **no** `COLLATE`:
  for each MySQL script, compare the number of `CREATE TABLE` statements with the number of
  `DEFAULT CHARSET=utf8mb4` occurrences, and `grep -in 'COLLATE'`.
- A table created without it is only compliant if a later migration does
  `ALTER TABLE <name> CONVERT TO CHARACTER SET utf8mb4;` (again without `COLLATE`), with
  intentionally empty migrations of the same version for the other db types.
- Documentation (README, wiki at `../<project>.wiki`) recommends
  `CREATE DATABASE ... DEFAULT CHARACTER SET utf8mb4`.
- N/A without MySQL/MariaDB support.
