# 0003: CI builds perilaku from source and scans with CodeQL

- Status: Superseded by 0009 (the build-from-source steps were removed once perilaku was on Maven Central)
- Date: 2026-12-09

## Context
This module depends on `io.github.pcmnac:perilaku:0.1.0`, which is not on Maven Central (nothing is published under that group).
Dependabot cannot resolve the coordinates and skips that dependency.

## Decision
- `ci.yml` checks out `pcmnac/perilaku` at `main` into `perilaku-src` and installs it into the runner's local repository (tests, Spotless and
  SpotBugs skipped for that build), then runs `./mvnw -B -ntp verify` here. Once `perilaku` has a release tag, point `ref` at it; once it
  is on Maven Central, delete the extra steps (TODO in the workflow).
- The workflow runs on push to `main` and on pull requests with `contents: read` (Temurin 21, `cache: maven`).
- `codeql.yml` runs CodeQL (Java) on push to `main`, pull requests and weekly; a `dependency-review` job runs on pull requests.
- Every `uses:` is pinned by full commit SHA with a `# vX.Y.Z` comment; Dependabot (Maven and GitHub Actions) bumps both.
- The workflows publish and deploy nothing.

## Consequences
- CI here tracks `perilaku` `main`, so a breaking change there shows up in this repo's CI.
- The extra checkout is temporary and must be removed after `perilaku` is published.
