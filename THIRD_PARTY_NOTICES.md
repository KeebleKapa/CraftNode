# Third-Party Notices

Copyright (C) 2026 Keeble Kommunity.

CraftNode's original code is licensed under `GPL-3.0-only`. Third-party components retain their own copyrights and license terms. These notices do not replace or modify those terms.

## Components included in the executable JAR

### OpenJFX 21.0.13.1

CraftNode's executable JAR includes OpenJFX runtime classes and platform-native files for these modules:

- `javafx-base`
- `javafx-graphics`
- `javafx-controls`

OpenJFX is licensed under the GNU General Public License version 2 with the Classpath Exception.

- SPDX expression: `GPL-2.0-only WITH Classpath-exception-2.0`
- Project: <https://openjfx.io/>
- Source: <https://github.com/openjdk/jfx>
- Upstream license: [`licenses/openjfx/LICENSE`](licenses/openjfx/LICENSE)
- Additional licensing information: [`licenses/openjfx/ADDITIONAL_LICENSE_INFO`](licenses/openjfx/ADDITIONAL_LICENSE_INFO)
- Assembly exception: [`licenses/openjfx/ASSEMBLY_EXCEPTION`](licenses/openjfx/ASSEMBLY_EXCEPTION)

Future CraftNode JAR builds place these OpenJFX license files under `META-INF/licenses/openjfx/`.

## Component included in the source repository

### Gradle Wrapper 9.3.0

The Gradle wrapper scripts and wrapper JAR are included to provide a reproducible build entry point. Gradle is licensed under the Apache License 2.0. Gradle is a build tool and is not included in the CraftNode application JAR.

- Project: <https://gradle.org/>
- Source: <https://github.com/gradle/gradle>
- Upstream license: [`licenses/gradle/LICENSE`](licenses/gradle/LICENSE)

## Dependencies downloaded for building and testing

The following tools are resolved by Gradle and are not bundled as runtime components in the released CraftNode JAR:

- OpenJFX Gradle Plugin 0.1.0 — BSD 3-Clause License
- JUnit 6.0.0 — Eclipse Public License 2.0

See [`build.gradle.kts`](build.gradle.kts) for the dependency declarations used by this release.
