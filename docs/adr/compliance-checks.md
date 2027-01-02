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
- Not deviations: modules below `ph-collection` (`ph-annotations`, `ph-base`,
  `ph-unittest-property`), JDK overrides (`subList`, `keySet`, ...) and elements annotated
  `@CodingStyleguideUnaware`.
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
- Not deviations: `equals (final Object o)`, catch variables `ex` / `ex2`, short lambda
  parameters (`x`), the local `ret` holding the value to be returned (any type), and local
  variables in ported third-party code (fields must be converted).
  A local named `ret` that is not the returned value is a deviation.
- Maven mojos and Picocli commands are no exception
  (`grep -rnE -A3 '@(Parameter|Option|Parameters) |@parameter '`): `@Parameter` fields have
  Hungarian names, `name = "..."` and a public `set...` setter (read-only expression parameters
  such as `${project}` need neither); legacy Javadoc `@goal` / `@parameter` tags are a deviation;
  `@Option` declares `names` and `@Parameters` a `paramLabel`.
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
- Every `LOGGER.debug` is inside `if (LOGGER.isDebugEnabled ())`: compare
  `grep -rn 'LOGGER.debug' | wc -l` with the guarded ones (check the preceding line for
  `isDebugEnabled`); any unguarded call is a deviation.

## 0008 - Thread-safety via ReadWriteLock
- Shared mutable state uses `SimpleReadWriteLock` (`m_aRWLock`) with `readLockedGet` /
  `writeLocked...`, not `synchronized` blocks or raw `ReentrantReadWriteLock`:
  `grep -rn 'synchronized\|new ReentrantReadWriteLock\|new ReentrantLock'`.
- Classes declare `@Immutable`, `@ThreadSafe` or `@NotThreadSafe`
  (`com.helger.annotation.concurrent` or older `javax.annotation.concurrent`). Count the classes
  and records without any of them; report as MOSTLY when only some lack it.
  Every visibility counts (public, protected, package-private, private), and so do nested and
  local classes and records: each needs its own annotation (the enclosing type's does not carry
  over). Only anonymous classes are not counted. An inner (non-static) class that uses the fields
  of a mutable enclosing instance must not be `@Immutable`.
- Fields guarded by the lock carry `@GuardedBy ("m_aRWLock")`; checked in detail by ADR-0054.
- Exception classes are not annotated and are not counted as missing.
- Builders are not annotated and are not counted as missing. Records are counted like classes: a
  record with a collection, array or other mutable component must be `@NotThreadSafe` (also when
  the compact constructor copies it); `@Immutable` on such a record is a deviation.
- SPI implementation classes (`@IsSPIImplementation`) are judged by the contract of their SPI
  interface: an interface with `@IsSPIInterface (threadSafety = ESPIThreadSafety.REQUIRED)` (or a
  Javadoc saying so) needs `@ThreadSafe` / `@Immutable` on the class or its nearest annotated
  superclass. With ph-commons 12.9.5+ the `SPITest` output shows these as warnings
  (`should have the @ThreadSafe or @Immutable annotation`).
- The annotations follow the definitions of *Java Concurrency in Practice* (see the ADR).
  Sample the `@Immutable` classes with fields: every field is `final`, there is no non-final
  static field, and every member of a mutable type (collections, arrays, JAXB beans,
  `KeyStore`, `Provider`, objects annotated `@NotThreadSafe` or `@ThreadSafe`) is created or
  copied in the constructor, never modified and never handed out - also not through a shallow
  copy whose elements are mutable. Otherwise it is a deviation (should be `@ThreadSafe` or
  `@NotThreadSafe`). Interface-typed collaborators (delegates, providers, resolvers, callbacks,
  loggers) are fine. A non-final field assigned outside the constructor (lazy initialisation)
  makes the class mutable - except a lazily cached hash code initialised to
  `IHashCodeGenerator.ILLEGAL_HASHCODE` (see the ADR's More Information).
- Conversely, a class annotated `@ThreadSafe` or `@NotThreadSafe` that meets the `@Immutable`
  definition is a minor deviation (the stronger contract is not declared).

## 0009 - JDK 17 or later LTS baseline with a multi-JDK CI matrix
- `java.version` / `maven.compiler.release` of every module is 17 (or inherited from the
  parent POM) or a later LTS (21, 25); a non-LTS version or anything below 17 is a deviation.
  Applies to libraries and applications alike.
- A module never has a lower baseline than a module of the same project it depends on
  (compare the `java.version` of each module with those of its in-project dependencies).
- `.github/workflows/*.yml`: matrix over Java 17, 21, 25 on `ubuntu-latest`, starting at the
  highest baseline of the project's modules (e.g. 21, 25 when one module needs 21); only the
  job of the lowest matrix version deploys (`-P release-snapshot`), the others run
  `mvn install`. A deploy job on a JDK below a module's baseline is VIOLATES (the build cannot
  compile that module).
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
- `Philip Helger & <partner>` (e.g. `& ecosio` in ph-diver) is allowed for projects developed
  with a partner organisation (see the exception in the ADR); any other or additional holder
  is a deviation. Different header variants between the modules of one project (e.g. with and
  without `(www.helger.com)`) are minor.
- The year range ends in the current year (tooling keeps it current; an old end year is minor).
- Root `LICENSE` file is Apache 2.0; POM `<licenses>` says Apache 2.0.

## 0013 - Enforce API hygiene with forbidden-apis
- The `de.thetaphi:forbiddenapis` plugin runs. `com.helger:parent-pom` only configures it in
  `<pluginManagement>` (version, bundled signatures, `check` and `testCheck` executions), so the
  project (every project with a `com.helger*` group ID) must activate it in `<build><plugins>`
  of its **root POM** - activation only in single modules is a deviation - with the
  `ph-forbidden-apis` signatures artifact as in ph-commons and ph-web.
  A parent of `parent-pom` alone is **not** enough. Check that the root POM's parent is
  `parent-pom`, that a `<plugin>` with `forbiddenapis` exists outside `<pluginManagement>`, and
  that no module skips it
  (`grep -rn 'forbiddenapis\|forbiddenapis.skip' $(find . -name pom.xml -not -path '*/target/*')`;
  in zsh use `find ... -exec grep -n ... {} +`, because `$(...)` is not word-split).
- Class `<excludes>` in the plugin configuration need a comment with the reason (e.g.
  `java.security.Provider extends java.util.Properties`); list them.
- Local suppressions (`@SuppressForbidden`) need a reason; list them.
- `jdk-system-out` is active through the parent POM: `System.out` / `System.err` in main or
  test code fails the build where the plugin runs.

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
- Internal IDs of enums that are new (not in any release) are lowercase: look at the string
  literals passed to the enum constructors, e.g. `grep -n '^  [A-Z_0-9]* ("' <Enum>.java`.
  Uppercase or mixed-case IDs are fine only when they carry an external or standard code
  (ISO 4217, UNTDID, Incoterm, ...) or when the enum was already released with them.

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
- `toString` is covered by ADR-0044.

## 0022 - In-process extensibility via callbacks
- Listener/observer hooks extend `ICallback` and are held in a `CallbackList`, not in a
  hand-written `List<Listener>`: `grep -rnE 'List ?<I?[A-Za-z]*(Listener|Callback|Handler)>'`.
- `ICallback` is required only for types whose sole purpose is to be a callback (typically
  named `*Callback`, `*Listener`, `*Handler` and invoked by the component); a type with other
  roles as well is not a deviation.
- A component with a single callback slot (`setXxx`/`getXxx`) whose callbacks are combined by a
  composite (e.g. `and (...)` returning a forwarding implementation) is not a deviation; the rule
  targets hand-written listener *lists*.

## 0023 - Scopes and scoped singletons
- Application-wide singletons in web/scope-aware projects extend `AbstractGlobalSingleton` /
  `AbstractSessionSingleton` / `AbstractRequestSingleton`, not hand-written
  `private static Foo INSTANCE` with lazy init. N/A for plain libraries without scopes.
  `grep -rn -B1 'static .* s_aInstance\|static .* INSTANCE *='`.
- Not a deviation: `@PresentForCodeCoverage private static final Foo INSTANCE = new Foo ();` in a
  utility class with a private constructor (it only exists so that the constructor is covered by
  tests and is never handed out), and public stateless strategy constants (e.g. a shared
  `INSTANCE` of an immutable implementation). Drop hits whose preceding line is
  `@PresentForCodeCoverage`.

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
- Data and value type interfaces containing setters/mutators are named `IMutable...` (or extend
  the read-only `I...`): list interfaces declaring `set[A-Z]`/`add`/`remove` methods whose name
  does not start with `IMutable` and that do not end with `Mutable` while extending the read-only
  `I...` (both namings are fine). Managers, registries, DAOs and services are exempt - their
  purpose is to modify, and they have no read-only counterpart.
- Also exempt: the interfaces of an object model that is mutable as a whole - no type of it is
  handed out read-only and none has a read-only variant (e.g. the ph-css CSS object model with
  `IHasCSSDeclarations`, `ICSSSourceLocationAware`). Check that the project hands out none of
  these types as read-only (no getter documented as "read-only", no copy made to protect it).
- Mutators on the mutable variant return `EChange`/`ESuccess` (ADR-0016), or the mutable
  interface itself for fluent chaining when the call cannot fail without an exception (see the
  ADR's More Information).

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

## 0035 - Every library exposes its own version at runtime
- Find a filtered `<artifactId>-version.properties` containing `version=${project.version}` and
  `timestamp=${maven.build.timestamp}` in `src/main/resources` of the lowest module (without a
  common base module: the main module)
  (`find . -name '*-version.properties' -not -path '*/target/*'`).
- That module's POM filters `**/*.properties` only, with a second unfiltered `<resource>`.
- A class `C<Project>Version` with `public static final String BUILD_VERSION` and
  `BUILD_TIMESTAMP`, filled via `BuildVersionInfo.readFromClassPath` (or plain `Properties`
  without ph-base); old getters / other constant names are `@Deprecated (forRemoval = true)`.
- A unit test asserts both constants are neither `"undefined"` nor contain `${`.
- Multi-module projects without a common base module: one class and one properties file in the main
  module (the one representing the project, e.g. `ph-web` in ph-web) is enough; classes in further
  modules are allowed, not required.
- N/A for Maven plugins, parent POMs, `meta`, `ph-forbidden-apis`, BOM and test-only modules.

## 0036 - Escape values controlled by a remote party before logging them
- Only relevant for code that receives data over the network (servers, servlets, HTTP/AS4/SMP
  clients that log responses). N/A for libraries without network input.
- `grep -rn 'LogEscapeHelper'` to see whether the project uses it at all.
- Sample the log calls in request handling, response parsing and error paths
  (`grep -rnE 'LOGGER\.(info|warn|error|debug) *\(' ` in those packages): every concatenated value
  that comes from the remote side (headers, IDs, received texts, exception messages carrying them)
  is wrapped in `LogEscapeHelper.getEscaped (...)`. MANUAL when the origin of a value is unclear.
- Values sent on the wire, stored or passed to SPIs must **not** be escaped: an escaped value
  outside a log call is a deviation.

## 0037 - Tracing and metrics via ph-telemetry
- N/A if the project emits no telemetry (`grep -rln 'com.helger.telemetry\|io.opentelemetry'`
  finds nothing).
- No direct OpenTelemetry API use in library modules (`grep -rn 'io.opentelemetry'`); only
  application modules may depend on `ph-telemetry-otel` / register a backend
  (`META-INF/services/com.helger.telemetry.*` only in applications).
- Span / attribute / instrument names are constants in one class; instruments created in one
  place.
- Participant or personal identifiers are never set as span or metric attributes; metric
  attributes carry no high-cardinality values (message IDs, document types, hosts). Read the
  attribute-setting call sites.

## 0038 - Deprecation and breaking-change policy
- `grep -rn '@Deprecated'`: public API meant to go away uses `forRemoval = true` and `since`;
  the Javadoc has `@deprecated` with the replacement.
- Nothing deprecated for removal is removed in a minor or patch version: compare the removed
  public types/members between the last release tag and `HEAD` against the version numbers
  (MANUAL).
- In a major version under development: every breaking change in the release notes is also on
  the migration page (wiki `Migrations` or the README migration section) with what the user has to
  do.
- Planned next-major changes carry `@ChangeNextMajorRelease`.
- `@Deprecated (forRemoval = false)` with `@UsedViaReflection` on the no-argument constructor of an
  SPI implementation ("ServiceLoader only") is not a deviation and needs no `since` / `@deprecated`.

## 0039 - Release notes in "News and noteworthy"
- The wiki `../<project>.wiki/News-and-noteworthy.md` exists, or the `README.md` has a
  `News and noteworthy` section.
- The top entry for a `-SNAPSHOT` version is `vX.Y.Z - work in progress` with X.Y.Z matching the
  POM version; released entries have a date.
- Recent library changes (`git log` since the last release tag) are reflected by bullets (MANUAL
  sample).
- In the entries of the work in progress version, every sentence of a bullet starts on a new line
  (MANUAL sample; abbreviations like `e.g.`, version numbers and code do not end a sentence).

## 0040 - Every Maven multi-module project has a BOM module
- N/A for single-module projects and parent POMs.
- A `*-bom` module with packaging `pom` exists and is listed in the root `<modules>`.
- Every published library module (packaging `jar` / `bundle`, not test-only, examples or webapps)
  appears in the BOM's `<dependencyManagement>`: compare the module list with the BOM entries.

## 0041 - Project-local ADRs live in `docs/adr/` and never deactivate a global ADR
- N/A if the project has no local ADRs. Look for ADR-like folders elsewhere
  (`find . -type d -iname adr -not -path '*/target/*'`): a folder other than `docs/adr/` (e.g.
  `doc/adr`) is a deviation.
- `docs/adr/README.md` exists and lists every `NNNN-*.md` file of the folder with its status.
- Each local ADR has the MADR front matter (`status:`) and refers to global ADRs as
  "meta ADR-NNNN".
- Read the Decision Outcome of each local ADR: one that disables, weakens or makes an exception to
  a global ADR is VIOLATES (the exception belongs in the global ADR).

## 0042 - Every module verifies its SPI consistency with an `SPITest`
- List the modules with Java code (`find . -name pom.xml -not -path '*/target/*'`, then those with
  `src/main/java`) and the `SPITest` classes (`find . -name SPITest.java -not -path '*/target/*'`).
  Every module with Java code needs one, also without `META-INF/services` files.
- Exempt: modules that `ph-unittest-support-ext` depends on (check with
  `mvn dependency:tree -pl ph-unittest-support-ext`; in ph-commons `ph-annotations`, `ph-base`,
  `ph-collection`, `ph-typeconvert`, `ph-io`, `ph-datetime`, `ph-cache`, `ph-statistics`,
  `ph-unittest-support`), `ph-unittest-property`, and BOM, parent and test-only modules.
- The test calls `SPITestHelper.testIfAllSPIImplementationsAreValid ()` (strict, the default)
  and is not `@Ignore`d; `testIfAllSPIImplementationsAreValid (true)` (only logs errors) is a
  deviation.
- A module without `SPITest` that ships a `META-INF/services` file is the severe case.

## 0043 - Replace banned JDK APIs with the ph-commons equivalents
- Mostly enforced by forbidden-apis (ADR-0013); where the plugin is not active, grep main code:
  `new ByteArray(Input|Output)Stream|new StringReader|new Buffered(Input|Output)Stream|new Buffered(Reader|Writer)|new Pushback|new Properties *\(|\.split *\(|\.replaceAll *\(|\.replaceFirst *\(|new (Integer|Long|Boolean|Double|Float|Short|Byte) *\(|new BigDecimal *\( *[0-9.]+[dD]? *\)`.
- Every hit outside a class listed in the forbidden-apis `<excludes>` (with reason) is a deviation.
  Not a hit: `StringReplace.replaceAll (` and other ph-commons methods with the same name.

## 0044 - `toString` is built with `ToStringGenerator`
- Compare the files that declare `public String toString` with those that use
  `ToStringGenerator` (`grep -rl 'public String toString' | xargs grep -L ToStringGenerator`).
- Not deviations: classes whose `toString` is a contract (writers returning content, wrapped JDK
  collections, date/time types with an ISO format, `Enum`).
- Secrets (passwords, keys, tokens) are added with `appendPassword`/`appendPasswordIf`:
  `grep -rnE 'append \("[A-Za-z]*(Password|Secret|Token|Key)"'` is a deviation.
- Labels are field names without scope prefix: `grep -rnE 'append[A-Za-z]* \("[mMsS]_'` is a
  deviation (e.g. `"m_aPending"` or `"M_aPending"` instead of `"Pending"`).

## 0045 - XML processing is secure by default
- `grep -rnE 'DocumentBuilderFactory.newInstance|SAXParserFactory.newInstance|TransformerFactory.newInstance|XMLInputFactory.newInstance|SchemaFactory.newInstance'`
  outside ph-xml: each hit must apply the ph-xml hardening (`XMLFactory`) or be a documented
  exception for trusted input. A module without a ph-xml dependency on purpose may harden the JDK
  factory itself in one central helper with all settings listed in the ADR's More Information
  (secure processing, no external entities or DTDs, empty `ACCESS_EXTERNAL_*`, resolve-nothing
  entity resolver); a missing setting there is a deviation.
- Calls that relax it - `setAllowedRemoteSchemes`, `setLoadExternalDtds (true)`, disabling
  `DISALLOW_DOCTYPE_DECL` / `FEATURE_SECURE_PROCESSING`, enabling external entities - need a
  comment why the input is trusted. MANUAL.
- N/A without XML processing.

## 0046 - Typed error model
- Code that validates input or collects several problems returns or fills an `IErrorList` /
  `ErrorList`, not `List<String>` or a project-specific error class:
  `grep -rnE 'List ?<String> ?[a-zA-Z]*(Error|Warning|Message)s'` and project classes named
  `*ValidationResult*` / `*Error` that duplicate `IError`. MANUAL judgement.
- N/A without validation code.

## 0047 - Read and parse APIs return `null` and report via exception callbacks
- Public read/parse methods of the project (`read*`, `parse*` returning a document/object) are
  `@Nullable` and pass exceptions to `IExceptionCallback`s (or return `ESuccess`/an error
  object), not swallow them: `grep -rnE 'catch \(final [A-Za-z]*Exception [a-z]+\) *\{ *\}'` and
  catch blocks that only `return null;` without logging or callback.
- Throwing APIs are not a deviation where the caller cannot continue anyway (e.g. builders,
  configuration errors). MANUAL.

## 0048 - Settings objects with documented defaults
- Components with more than a few options take an `I…Settings` parameter; classes named
  `*Settings` implement an `I*Settings` interface and `ICloneable`, and expose `DEFAULT_*`
  constants for their default values (`grep -rn 'class [A-Za-z]*Settings'` and check each).
- Mutable process-wide defaults live in a `*DefaultSettings` class guarded by a lock.
- N/A without configurable components.

## 0049 - Stream ownership annotations
- Public/protected methods with `InputStream`, `OutputStream`, `Reader` or `Writer` parameters
  annotate them with `@WillClose`, `@WillNotClose` or `@WillCloseWhenClosed`.
- Signatures usually span several lines (one parameter per line), so a line-based grep misses most
  of them. This lists every stream parameter of a public/protected method or constructor that has no
  `@Will*` annotation, across line breaks and also for several stream parameters in one signature
  (run in the project root; prints file and parameter):
  ```sh
  perl -0777 -ne 'while (/(?:public|protected)[^;{}=]*?\(([^)]*)\)/g) { my $p = $1; for my $x (split /,/, $p) { $x =~ s/\s+/ /g; print "$ARGV:$x\n" if $x =~ /\b(?:InputStream|OutputStream|Reader|Writer) \w+ ?$/ && $x !~ /\@Will/ } }' \
    $(find . -path '*/src/main/*' -name '*.java' -not -path '*/target/*' -print0 | xargs -0 grep -lE '(InputStream|OutputStream|Reader|Writer) [a-z]')
  ```
  Every line is a deviation, except overrides of JDK or third-party methods (check the declaration).
  Parameters of generic types containing a comma (e.g. `Map <String, Reader>`) can be split wrongly;
  read those signatures.

## 0050 - Tests use JUnit 4 with the ph-commons test helpers
- `grep -rln 'org.junit.jupiter' --include='*.java'` and `junit-jupiter` in the POMs: a
  deviation, except in Spring Boot applications.
- Value types (with `equals`/`hashCode`) have a test calling
  `TestHelper.testDefaultImplementationWith*ContentObject` (sample); cloneable and serialisable
  types `testGetClone` / `testDefaultSerialization`.
- Property-based tests use `PropertyChecker`; jqwik / junit-quickcheck / quicktheories in a POM
  is a deviation.

## 0051 - JAXB documents via a `GenericJAXBMarshaller` subclass
- `grep -rnE 'JAXBContext.newInstance|createMarshaller|createUnmarshaller|JAXB.unmarshal|JAXB.marshal'`
  in main code outside ph-jaxb: each hit is a deviation unless it is a tool that cannot depend
  on ph-jaxb.
- Each document type has one `extends GenericJAXBMarshaller` class passing its XSD
  `ClassPathResource`s (with class loader) and root `QName`; reading without schema
  (`setUseSchema (false)`) needs a reason.
- N/A without JAXB.

## 0052 - Long-lived holders reference caller classes and class loaders weakly
- `grep -rnE 'static .*Map <Class|ThreadLocal <|private (final )?(Class <[^>]*>|ClassLoader) m_a'`
  in main code. For each hit, decide whether the holder is long-lived (static field, global
  registry or cache, singleton, `ThreadLocal`) and whether the class comes from the caller:
  - maps keyed by caller classes must be weak-keyed (`CommonsWeakHashMap`);
  - single `Class`/`ClassLoader` values in such holders and all `ThreadLocal` values holding a
    class must be `WeakReference`s;
  - values in a weak map must not capture the key class strongly.
  - a `ClassValue` is compliant, also when its value references the class (e.g. enum constants);
    a weak map whose values reference the key class is a deviation and should be a `ClassValue`.
- Ordinary instance fields with a strong `Class <?>` are fine; classes of the library itself or
  the JDK may be held strongly.
- N/A when the project keeps no classes or class loaders in static fields, registries, caches,
  singletons or `ThreadLocal`s.

## 0053 - Never use Lombok
- `grep -rn 'lombok'` in all `pom.xml` / `build.gradle` files and `grep -rln 'import lombok' --include='*.java'`
  (main and test code): every hit is VIOLATES. Also check for a `lombok.config` file.
- N/A never applies - every project with Java code is checked.

## 0054 - Members guarded by a SimpleReadWriteLock or SimpleLock carry @GuardedBy
- Classes that create a lock: `grep -rlE 'new Simple(ReadWrite)?Lock' --include='*.java'` in main code;
  those without any annotation: `... | xargs grep -L '@GuardedBy'`. Also subclasses using an
  inherited `m_aRWLock` / `m_aLock` (`grep -rlE 'm_aRWLock|m_aLock'` without a declaration).
- For each class, read the fields accessed inside `readLocked` / `writeLocked` / `locked` lambdas
  (or between `readLock ()` / `writeLock ()` and `unlock`): every non-final field changed after
  construction, and every `final` collection, map or array whose content is changed there, carries
  `@GuardedBy ("<lock field name>")` with the exact field name.
- Deviations: a missing annotation, a wrong lock name, `@GuardedBy` on a `final` immutable value
  (minor), `@GuardedBy` on methods instead of `@MustBeLocked` (minor),
  `import javax.annotation.concurrent.GuardedBy`.
- Not deviations: the lock field itself, `volatile` / atomic / concurrent-collection fields, final
  collaborators set in the constructor.
- N/A when the project uses neither `SimpleReadWriteLock` nor `SimpleLock`.

## 0055 - Branching decisions are never based on error message texts
- `grep -rnE '(getMessage|getLocalizedMessage) \(\)\s*\.\s*(equals|equalsIgnoreCase|startsWith|endsWith|contains|indexOf|matches)' --include='*.java'`
  in main code, plus `grep -rnE 'getMessage \(\)' --include='*.java'` hits passed into
  `StringHelper`, `Pattern`/`RegExHelper` or a `switch`. Also look for constants holding message
  fragments (`MSG_`, `_SUFFIX`, `_PREFIX`) used in such comparisons.
- Every hit that decides on a code path is a deviation, unless it is the one dedicated classifier for
  a third-party API outside the phax ecosystem with a Javadoc saying why no code is available.
- Not deviations: test code, comparisons of codes (HTTP status, `getSQLState ()`, ebMS error codes),
  building or logging messages.
- N/A never applies - every project with Java code is checked.

## 0056 - Methods that always throw `UnsupportedOperationException` carry `@UnsupportedOperation`
- Find method and constructor bodies that consist only of the throw, also over several lines:
  `rg -U -n --glob '*.java' --glob '!**/target/**' '\)\s*(throws [^{;]*)?\{\s*throw new UnsupportedOperationException\s*\([^;]*\);\s*\}' <module>/src/main`.
- For each hit, look at the annotations above the declaration (`rg -U -B8` or read the lines); a hit without
  `@UnsupportedOperation` (import `com.helger.annotation.style.UnsupportedOperation`) is a deviation.
- Also review the other `throw new UnsupportedOperationException` hits in main code
  (`grep -rn 'throw new UnsupportedOperationException'`): an unconditional throw after other statements
  (e.g. logging first) needs the annotation too. A throw inside an `if`/`switch` branch or after a
  check is a deviation of its own: a condition means the operation is supported, so it must be
  `IllegalArgumentException` (invalid argument), `IllegalStateException` (invalid state or
  configuration) or `IOException` / a parser exception (invalid input data).
- Not deviations: test code.
- N/A when main code has no `throw new UnsupportedOperationException`.

## 0057 - Constructors with many parameters get a builder that is passed to the constructor
- Find public constructors with 8 or more parameters in main code: read the constructor declarations
  (`rg -n --glob '*.java' --glob '!**/target/**' '^\s+public [A-Z][A-Za-z0-9_]* \(' <module>/src/main`) and count the
  parameters of each hit, which usually span several lines.
  A hit that is not `@Deprecated`, in a value or configuration class, is a deviation (SHOULD).
- Telescoping: several public, non-deprecated constructors of one class that differ only by added parameters are a deviation;
  the newest one should have been a builder.
- For each builder (`class *Builder implements IBuilder`), check that `build ()` is `return new Foo (this);` and that the
  target class has a `private` or `protected` constructor taking the builder.
  A builder that calls a constructor with positional parameters is a deviation; when that constructor is public, too.
- Builder methods use bare property names: `rg -n --glob '*.java' --glob '!**/target/**' 'Builder[A-Za-z0-9_<>, ]* (with|set)[A-Z]\w* \('`.
  Hits are deviations, except in ph-mini-quartz and `JDK8TriggerBuilder` of ph-schedule (Quartz API names).
- Not deviations: deprecated constructors (they stay until removal, ADR-0038), private and package-private constructors,
  exceptions, settings objects (ADR-0048), test code.
- N/A when main code has no public constructor with 8 or more parameters and no builder.
