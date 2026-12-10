# AGENTS.md

CDI-based `InstanceProvider` for `pcmnac/perilaku`: `CdiInstanceProvider` gets behavior instances from the CDI container
(`CDI.current().select(type).get()`), so behaviors can use `@Inject`. Java 17+ library, Maven, MIT. Not published to Maven Central.
Depends on `io.github.pcmnac:perilaku:0.2.0`, which is not published either.

## Layout
- `src/main/java/io/github/pcmnac/perilaku/provider/CdiInstanceProvider.java` the whole provider.
- `src/main/resources/META-INF/services/io.github.pcmnac.perilaku.provider.InstanceProvider` ServiceLoader registration.
- `src/test/java/` JUnit 5 + AssertJ tests on a Weld SE container (`CdiInstanceProviderTest`, helpers in `test/`); `src/test/resources/META-INF/beans.xml`.
- `.mvn/wrapper/` Maven wrapper with checksums. `.github/workflows/` CI (`ci.yml`) and CodeQL (`codeql.yml`). `docs/adr/` decisions.

- `src/main/java/.../cdi/PerilakuExtension.java` CDI extension: auto-registers `@BehaviorOf` classes, produces a `BehaviorRegistry` bean.

## Commands
- Install `perilaku` first (JDK 17 or newer): `git clone https://github.com/pcmnac/perilaku.git && (cd perilaku && ./mvnw -B -ntp install)`
- `./mvnw -B -ntp verify` enforcer rules, compile with `-Xlint:all`, tests, jar, Spotless check, SpotBugs (what CI runs)
- `./mvnw spotless:apply` format sources (google-java-format)

## Conventions
- Every dependency and plugin has an exact version (properties in `pom.xml`). No ranges, `SNAPSHOT`, `LATEST` or `RELEASE`;
  `maven-enforcer-plugin` fails the build on them, and on dependency convergence problems.
- The Maven wrapper is pinned with `distributionSha256Sum` and `wrapperSha256Sum`; update them with the wrapper version.
- The provider uses the `javax.enterprise` namespace (CDI 1.1+ containers). Do not move to `jakarta.*` without a new ADR.
- CI checks out and installs `pcmnac/perilaku` from source first (see `ci.yml`); remove that once perilaku is on Maven Central.
- GitHub Actions are pinned by full commit SHA with a `# vX.Y.Z` comment. Dependabot commits start with the `⬆️` prefix.

## Do not
- Loosen pins, skip the enforcer, Spotless or SpotBugs, or commit secrets.
- Publish, tag or release from the workflows, or add deploy jobs.
- Release this module before `perilaku`.
