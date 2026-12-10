# perilaku-cdi-provider

A CDI based instance provider for [perilaku](https://github.com/pcmnac/perilaku).

Perilaku creates behavior instances through an `InstanceProvider`; by default it calls the public no-argument constructor.
This module registers `CdiInstanceProvider`, which asks the CDI container (`CDI.current().select(type).get()`) instead, so
behavior implementations can use CDI injection (`@Inject`, producers, qualifiers) next to the `@Domain` field that perilaku fills in.

> **Status: experiment.** Companion of an experimental library; no plans to publish it to Maven Central.

[![CI](https://github.com/pcmnac/perilaku-cdi-provider/actions/workflows/ci.yml/badge.svg)](https://github.com/pcmnac/perilaku-cdi-provider/actions/workflows/ci.yml)

## Requirements

- Java 17 or newer.
- A CDI 4.x container (`jakarta.enterprise` namespace); the test suite uses Weld SE 6.0.4. The old `javax.*` namespace
  (CDI 2.0 and earlier) is not supported since 0.2.0.
- `perilaku` 0.2.0.
- Maven is not needed: use the wrapper (`./mvnw`).

## Install

No version has been published to Maven Central or any other registry. The coordinates are:

```xml
<dependency>
  <groupId>io.github.pcmnac</groupId>
  <artifactId>perilaku-cdi-provider</artifactId>
  <version>0.2.0</version>
</dependency>
```

Until releases exist, install both projects into your local Maven repository, **`perilaku` first** (this module depends on it):

```sh
git clone https://github.com/pcmnac/perilaku.git && (cd perilaku && ./mvnw -B -ntp install)
git clone https://github.com/pcmnac/perilaku-cdi-provider.git && (cd perilaku-cdi-provider && ./mvnw -B -ntp install)
```

## Usage

Add the dependency; there is no code to write. The jar contains
`META-INF/services/io.github.pcmnac.perilaku.provider.InstanceProvider`, so perilaku finds the provider through
`java.util.ServiceLoader` and uses it instead of `DefaultInstanceProvider`. Behaviors are then CDI beans:

```java
import static io.github.pcmnac.perilaku.Perilaku.$;

@Behavior
public interface Printer {
  void print();
}

@BehaviorOf(Account.class)
public class ConsoleAccountPrinter implements Printer {
  @Domain private Account account;          // filled in by perilaku
  @Inject @Log private Logger log;          // filled in by CDI

  @Override
  public void print() {
    log.info("Account: {}", account.number);
  }
}

// in a running CDI container (for example Weld SE):
Perilaku.registerAnnotated("com.example");
$(account).get(Printer.class).print();
```

`CDI.current()` needs a started container, so create it before the first `$(...).get(...)`. Behavior classes must be
discoverable beans (`beans.xml`). A new instance is requested from the container on every call, so use the dependent scope
(the default), because perilaku injects the domain object into the instance it gets back.

A complete, runnable setup is in `src/test/java/io/github/pcmnac/perilaku/CdiInstanceProviderTest.java`.

## Automatic registration (CDI extension)

With the module on the classpath, a CDI extension (`PerilakuExtension`) finds every `@BehaviorOf` class during bean discovery and
produces a `BehaviorRegistry` bean that builds behaviors through CDI. No manual registration:

```java
@Inject BehaviorRegistry registry;

String message = registry.get(customer, Welcome.class).message();
```

A behavior class without a scope annotation becomes `@Dependent`. A behavior with a normal scope (`@ApplicationScoped`,
`@RequestScoped`, ...) fails deployment with a clear message, because the registry writes the domain object into the instance it
receives and a normal-scoped bean is a shared proxy.

## Build

```sh
./mvnw -B -ntp verify
```

This needs `perilaku` 0.2.0 in the local Maven repository (see Install). `verify` runs the enforcer rules, compiles with
`-Xlint:all`, runs the JUnit 5 tests on a Weld SE container, checks formatting (Spotless with google-java-format) and runs
SpotBugs. Format the sources with `./mvnw spotless:apply`.

## Relation to perilaku and release order

1. Merge and release `perilaku` 0.2.0 (nothing is published yet).
2. Then release this module. Until `perilaku` is on Maven Central, CI here checks out `pcmnac/perilaku` at `main`,
   installs it into the runner's local repository and builds against it; point that `ref` at the release tag once it
   exists, and delete the extra steps once `perilaku` is on Maven Central.

## Supply-chain protections

- Every dependency and plugin has an exact version (no ranges, `SNAPSHOT`, `LATEST` or `RELEASE`); `maven-enforcer-plugin`
  fails the build on dynamic versions, plugins without a version and dependency convergence problems.
- The Maven wrapper pins Maven 3.9.15 and checks the distribution (`distributionSha256Sum`) and the wrapper jar
  (`wrapperSha256Sum`).
- The jar is built reproducibly (`project.build.outputTimestamp`).
- CI pins every GitHub Action by commit SHA, runs with read-only permissions, and has CodeQL and dependency review on pull
  requests. Dependabot (Maven and GitHub Actions, weekly, 3-day cooldown) proposes the updates; it cannot resolve the
  unpublished `perilaku` coordinates, so expect it to skip that one until it is on Maven Central.
- Nothing is published or deployed by the workflows.

## Documentation

[AGENTS.md](AGENTS.md) (for coding agents), [docs/adr](docs/adr/README.md) (decisions), [CONTRIBUTING.md](CONTRIBUTING.md).

## Security

See [SECURITY.md](SECURITY.md).

## License

[MIT](LICENSE). See also the [Code of Conduct](CODE_OF_CONDUCT.md).
