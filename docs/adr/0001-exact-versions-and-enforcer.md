# 0001: Exact versions, Maven enforcer and a checksummed wrapper

- Status: Accepted
- Date: 2026-12-09

## Context
The original build had no wrapper and depended on `perilaku` `0.0.1-SNAPSHOT`. A dynamic or changed dependency would be picked up silently.

## Decision
- Every dependency and plugin has an exact version, set as properties in `pom.xml`; the JUnit BOM is imported in `dependencyManagement`.
- `maven-enforcer-plugin` requires Maven 3.9+ and Java 21+, bans dynamic versions and `SNAPSHOT`/`LATEST`/`RELEASE` plugins, requires
  plugin versions, and runs `dependencyConvergence`.
- The Maven wrapper pins Maven 3.9.15 with `distributionSha256Sum` and `wrapperSha256Sum`. The jar is reproducible (`project.build.outputTimestamp`).
- The `perilaku` dependency moved from `0.0.1-SNAPSHOT` to `0.1.0`, because the enforcer bans SNAPSHOTs.
- Java moved from 1.6 to 21.

## Consequences
- Updates are explicit diffs (Dependabot opens them weekly with a 3-day cooldown).
- Consumers need Java 21. Release order is fixed: `perilaku` first, then this module.
