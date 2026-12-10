# 0004: Test on a Weld SE container with JUnit 5

- Status: Accepted
- Date: 2026-12-09

## Context
The tests used JUnit 4 with a custom Weld runner and Weld 2.2.10.

## Decision
Use JUnit 5 and AssertJ with a Weld SE container (3.1.9.Final) started in `@BeforeAll`; logback 1.6.8 and slf4j 2.0.20 are test-scope only.
The four tests cover ServiceLoader discovery, bean creation through the container, CDI injection together with perilaku's `@Domain`
injection, and a behavior without injection points. `CdiInstanceProviderTest` is also the runnable example referenced in the README.

## Consequences
- Tests exercise a real CDI container, not mocks, and need no application server.
- Behavior classes must be discoverable beans (`beans.xml`) and in the dependent scope, because perilaku injects the domain object into each new instance.
