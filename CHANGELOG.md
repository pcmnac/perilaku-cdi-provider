# Changelog

Format: [Keep a Changelog](https://keepachangelog.com/); versions follow [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [1.0.0] - 2026-12-12

First stable release; depends on `perilaku` 1.0.0 and follows Semantic Versioning.

## [0.2.0]

### Added
- `CdiInstanceProvider`, registered through `ServiceLoader`, gets behavior instances from the CDI container.
- `PerilakuExtension`: registers `@BehaviorOf` classes and produces a `BehaviorRegistry` bean.

### Changed
- Moved to CDI 4.1 (`jakarta.enterprise`); the `javax.enterprise` namespace is no longer supported.
- Renamed from *prilaku* to *perilaku*; group id and package `io.github.pcmnac`; Java 17 baseline.
