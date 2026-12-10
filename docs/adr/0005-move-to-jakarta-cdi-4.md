# 0005: Move to the jakarta.enterprise namespace (CDI 4.1)

- Status: Accepted
- Date: 2026-12-10

## Context
ADR 0002 kept the `javax.enterprise` namespace (CDI 2.0). Current Jakarta EE runtimes only offer `jakarta.*`, so the provider could
not be used in them. The module is not published, so there are no consumers to break.

## Decision
Depend on `jakarta.enterprise.cdi-api` 4.1.0 and test on Weld SE 6.0.4.Final. `CdiInstanceProvider` and the test sources use
`jakarta.enterprise` and `jakarta.inject`; the test `beans.xml` uses the Jakarta EE schema (beans 4.0). The version moves to 0.2.0
and requires `perilaku` 0.2.0.

## Consequences
- Containers that only offer `javax.*` (CDI 2.0 and earlier) are no longer supported; a `javax` build would need an older tag.
- The provider code only changed in its import.
