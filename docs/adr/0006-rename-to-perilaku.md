# 0006: Rename prilaku-cdi-provider to perilaku-cdi-provider

- Status: Accepted
- Date: 2026-12-10

## Context
The library it extends was renamed from *prilaku* to *perilaku* (the correct Indonesian and Malay word for "behavior"; see ADR 0007 in
`pcmnac/perilaku`). Nothing was ever published.

## Decision
Rename the repository, the artifact (`perilaku-cdi-provider`), the package (`com.github.pcmnac.perilaku`) and the `ServiceLoader`
service file, and depend on `com.github.pcmnac:perilaku` 0.2.0. Earlier ADRs keep their text with the new name applied.

## Consequences
- No release exists, so no consumers are affected; old repository links redirect on GitHub.
- The commit history before this change still says prilaku.
