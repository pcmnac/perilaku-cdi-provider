# 0008: io.github.pcmnac group id and a Java 17 baseline

- Status: Accepted
- Date: 2026-12-10

## Context
Same reasons as ADR 0008 in `pcmnac/perilaku`: Maven Central only verifies `io.github.<user>` for a GitHub account, nothing was
published, and nothing here needs more than Java 17 (Weld 6 and JUnit 6 both run on it).

## Decision
Group id and package `io.github.pcmnac`; `maven.compiler.release` 17; the enforcer requires Java 17+; CI builds on 17 and 21.

## Consequences
Source incompatible with unpublished builds; no consumers affected.
