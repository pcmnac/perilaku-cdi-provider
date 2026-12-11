# Contributing

## Setup
JDK 17 or newer (CI runs 17 and 21). Use the Maven wrapper (`./mvnw`). This module needs `perilaku` 0.2.0 in your local Maven repository:

```sh
git clone https://github.com/pcmnac/perilaku.git && (cd perilaku && ./mvnw -B -ntp install)
./mvnw -B -ntp verify    # enforcer, tests, Spotless check, SpotBugs: what CI runs
./mvnw spotless:apply    # fix formatting
```

## Flow
1. Branch from an up-to-date `main`.
2. Make the change, with a test when it changes behavior. Run `./mvnw -B -ntp verify`.
3. Open a pull request to `main`. CI runs `verify`, CodeQL and dependency review. Do not push to `main` directly.

## Commits
Short imperative subject. Dependabot uses the `⬆️` prefix for dependency bumps.

## Dependencies
- Exact versions only, in the `pom.xml` properties; the enforcer rejects ranges, `SNAPSHOT`, `LATEST` and `RELEASE`.
- GitHub Actions are pinned by commit SHA with a version comment.
- Release order: `perilaku` first, then this module.

## Security
Report vulnerabilities privately as described in [SECURITY.md](./SECURITY.md), not in public issues.

See also [AGENTS.md](./AGENTS.md) and the decisions in [docs/adr](./docs/adr/README.md).

## Releasing (maintainer)
1. Set the final version in `pom.xml` (no `-SNAPSHOT`), update `CHANGELOG.md`, merge to `main`.
2. Push a tag that equals the version: `git tag vX.Y.Z && git push origin vX.Y.Z`.
3. The `release` workflow builds, signs and uploads the bundle to the Central Portal. It does not publish by itself.
4. Review the deployment at https://central.sonatype.com/publishing/deployments and press **Publish**. A published version cannot be removed.

Required secrets (environment `release`): `CENTRAL_USERNAME`, `CENTRAL_PASSWORD` (Central Portal user token), `GPG_PRIVATE_KEY`, `GPG_PASSPHRASE`.
