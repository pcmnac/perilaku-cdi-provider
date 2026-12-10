# 0002: Keep the javax.enterprise namespace

- Status: Superseded by 0005
- Date: 2026-12-09

## Context
`CdiInstanceProvider` uses `javax.enterprise.inject.spi.CDI` and works with CDI 1.1+ containers. CDI 4 moved to `jakarta.*`.

## Decision
Depend on `jakarta.enterprise.cdi-api` 2.0.2, which still uses the `javax.*` namespace, instead of moving to `jakarta.*`.
The provider code is unchanged apart from formatting and `@Override`. The tests use Weld SE 3.1.9.Final.

## Consequences
- Containers that only offer `jakarta.*` (CDI 4+) are not supported; the README says so.
- Supporting them would be a breaking change and needs a new ADR (or a separate artifact).
