# AGENTS.md

CDI-based `InstanceProvider` for `pcmnac/perilaku`: `CdiInstanceProvider` gets behavior instances from the CDI container
(`CDI.current().select(type).get()`), so behaviors can use `@Inject`. Java 17+ library, Maven, MIT. Published on Maven Central (`io.github.pcmnac:perilaku-cdi-provider`), released by tag (see CONTRIBUTING.md).
Depends on `io.github.pcmnac:perilaku:1.0.0` (on Maven Central).

## Layout
- `src/main/java/io/github/pcmnac/perilaku/provider/CdiInstanceProvider.java` the whole provider.
- `src/main/resources/META-INF/services/io.github.pcmnac.perilaku.provider.InstanceProvider` ServiceLoader registration.
- `src/test/java/` JUnit 5 + AssertJ tests on a Weld SE container (`CdiInstanceProviderTest`, helpers in `test/`); `src/test/resources/META-INF/beans.xml`.
- `.mvn/wrapper/` Maven wrapper with checksums. `.github/workflows/` CI (`ci.yml`) and CodeQL (`codeql.yml`). `docs/adr/` decisions.

- `src/main/java/.../cdi/PerilakuExtension.java` CDI extension: auto-registers `@BehaviorOf` classes, produces a `BehaviorRegistry` bean.

## Commands
- JDK 17 or newer; `perilaku` 1.0.0 comes from Maven Central.
- `./mvnw -B -ntp verify` enforcer rules, compile with `-Xlint:all`, tests, JaCoCo coverage gate, jar, Spotless check, SpotBugs (what CI runs)
- `./mvnw spotless:apply` format sources (google-java-format)

## Conventions
- Every dependency and plugin has an exact version (properties in `pom.xml`). No ranges, `SNAPSHOT`, `LATEST` or `RELEASE`;
  `maven-enforcer-plugin` fails the build on them, and on dependency convergence problems.
- The Maven wrapper is pinned with `distributionSha256Sum` and `wrapperSha256Sum`; update them with the wrapper version.
- The provider targets CDI 4.1 (`jakarta.enterprise`); `javax.*` is not supported (see ADR 0005).
- GitHub Actions are pinned by full commit SHA with a `# vX.Y.Z` comment. Dependabot commits start with the `⬆️` prefix.

## Do not
- Loosen pins, skip the enforcer, Spotless or SpotBugs, or commit secrets.
- Publish a release without the manual Publish step in the Central Portal, or add other deploy jobs.
- Release this module before `perilaku`.

## Commit messages and PR titles

Squash merges use the PR title. Style of the dsplay repositories: `<gitmoji> <type>(<scope>): <short imperative message>`, lowercase after
the colon, no trailing period; the scope is optional. Keep the `Co-Authored-By` line when an agent wrote the commit. Dependabot keeps `⬆️`.

| Gitmoji | Type            | Use for                                                            |
| ------- | --------------- | ------------------------------------------------------------------ |
| ✨      | `feat`          | new capability (`feat!` and a `BREAKING CHANGE:` line for a major) |
| 🐛      | `fix`           | bug fix                                                            |
| 📝      | `docs`          | documentation, ADRs, examples text                                 |
| ✅      | `test`          | tests only                                                         |
| ♻️      | `refactor`      | no behavior change                                                 |
| 👷      | `ci`            | workflows                                                          |
| ⬆️      | `chore(deps)`   | dependency updates                                                 |
| 🔧      | `chore`         | config, tooling, housekeeping                                      |
| 🔖      | `chore`         | release preparation                                                |
| 🔥      | `chore`         | removing code or files                                             |
| 🔒      | `fix(security)` | security fixes                                                     |
