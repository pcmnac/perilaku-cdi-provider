# Architecture decision records

Short records of decisions that shape this repo. Format (MADR-lite): Title, Status, Context, Decision, Consequences.

| ADR | Title |
| --- | --- |
| [0001](./0001-exact-versions-and-enforcer.md) | Exact versions, Maven enforcer and a checksummed wrapper |
| [0002](./0002-keep-the-javax-cdi-namespace.md) | Keep the javax.enterprise namespace (superseded by 0005) |
| [0003](./0003-ci-builds-perilaku-from-source.md) | CI builds perilaku from source and scans with CodeQL |
| [0004](./0004-tests-on-weld-se.md) | Test on a Weld SE container with JUnit 5 |
| [0005](./0005-move-to-jakarta-cdi-4.md) | Move to the jakarta.enterprise namespace (CDI 4.1) |
| [0006](./0006-rename-to-perilaku.md) | Rename to perilaku-cdi-provider |
| [0007](./0007-cdi-extension.md) | A CDI extension for automatic registration |
| [0008](./0008-group-id-and-java-17.md) | io.github.pcmnac group id and a Java 17 baseline |
| [0009](./0009-release-to-maven-central.md) | Release to Maven Central from a tag, with a manual publish step |

## Adding one
Copy the last file, use the next number and a short kebab-case name, set `Status` (`Proposed`, `Accepted`, `Superseded by NNNN`),
date it, and add a row above. Do not rewrite an accepted ADR; write a new one that supersedes it.
