# 0007: A CDI extension for automatic registration

- Status: Accepted
- Date: 2026-12-10

## Context
Using the provider required registering every behavior by hand (or scanning with the optional reflections dependency), and nothing
produced a `BehaviorRegistry` for injection. In a Jakarta EE application the container already knows every class.

## Decision
Add `PerilakuExtension`, a portable CDI extension registered through `META-INF/services/jakarta.enterprise.inject.spi.Extension`.
It observes `ProcessAnnotatedType` for `@BehaviorOf`, makes unscoped behavior classes `@Dependent`, reports normal-scoped ones as a
definition error, and in `AfterBeanDiscovery` adds a `@Singleton` `BehaviorRegistry` bean backed by `CdiInstanceProvider`.

## Consequences
- `@Inject BehaviorRegistry` works with no configuration; tests of the extension use Weld SE.
- Because the extension loads automatically, deployments that use full bean discovery see it: behavior classes must be `@Dependent`.
- Behaviors registered by hand with `Perilaku` (the static facade) are a separate registry from the injected one.
