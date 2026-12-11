# 0009: Release to Maven Central from a tag, with a manual publish step

- Status: Accepted
- Date: 2026-12-11

## Context
Users should add this library from Maven or Gradle without building from source. Central requires sources, javadoc and signatures,
and a published version can never be changed or deleted.

## Decision
Same scheme as `perilaku` (its ADR 0011): a `release` profile and a tag-triggered `release` workflow that uploads a signed bundle
to the Central Portal with `autoPublish` off; a human presses Publish. Secrets live in the `release` environment.

## Consequences
- One human check before anything becomes permanent.
- Releases depend on the published `perilaku` version in `perilaku.version`.
- CI no longer builds perilaku from source (supersedes 0003).
