# CraftNode

CraftNode is a Windows and macOS Java desktop application for managing local Java Edition Minecraft servers. The current codebase is the first runnable development foundation, not a production server manager.

## Foundation milestone

Implemented:

- JavaFX desktop shell targeting Java 21
- Multiple independent sample server instances
- Separate application connectivity, server process, LAN-hosting, and external-hosting states
- Global Basic/Advanced interface preference
- Six theme families with light/dark preferences
- Cross-platform application-data paths
- Persisted application preferences and last selected instance
- Offline launch flow via `--offline`
- Simulated start, stop, and restart controls
- Placeholder navigation for all major product areas

Not implemented yet:

- Real Minecraft process launching or supervision
- Java runtime discovery/download
- Server file or configuration writes
- Mods/plugins provider integrations
- Backups, networking changes, DNS, UPnP, or firewall operations
- `.cnode` import/export
- Native installers and platform runtime images

The UI labels all seeded values and server actions as development samples. No real server, filesystem, firewall, router, DNS, or provider state is changed by this milestone.

## Run

```powershell
.\gradlew.bat run
```

Force the offline launch path:

```powershell
.\gradlew.bat run --args="--offline"
```

Force the online development state:

```powershell
.\gradlew.bat run --args="--online"
```

## Build an executable JAR

Build and test the application:

```powershell
.\gradlew.bat clean build
```

The executable JAR is written to:

```text
build\libs\CraftNode-0.1.0-SNAPSHOT.jar
```

Start it from a terminal with:

```powershell
java -jar .\build\libs\CraftNode-0.1.0-SNAPSHOT.jar
```

The JAR includes CraftNode's JavaFX dependencies and the native JavaFX files for the operating system on which it was built. Build the Windows JAR on Windows and the macOS JAR on macOS. Java 21 or newer must be installed, and double-click launching also requires the operating system's `.jar` file association to point to Java. A future native installer/runtime-image milestone will remove that end-user Java requirement.

## Test

```powershell
.\gradlew.bat test
```

Tests cover multi-instance isolation, application/server state independence, Basic/Advanced visibility semantics, preference persistence, platform data paths, and launch flags.

## Architecture

- `app`: JavaFX lifecycle, launch options, and development sample data
- `application`: session orchestration, instance catalog, connectivity, and preference services
- `domain`: immutable server, preference, and status models
- `infrastructure.persistence`: platform data paths and atomic properties persistence
- `ui`: JavaFX application shell and theme styling

Minecraft runtimes will remain separate from the Java runtime used to run CraftNode itself.

## License

Copyright (C) 2026 Keeble Kommunity.

CraftNode is free software licensed under the [GNU General Public License version 3](LICENSE) (`GPL-3.0-only`). You may use, study, modify, and redistribute CraftNode under the terms of that license. CraftNode is provided without warranty.

The CraftNode name and logo are not licensed under the GPL. See [TRADEMARKS.md](TRADEMARKS.md). Third-party components retain their respective licenses; see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

## Support CraftNode

CraftNode is free and open-source software. If you would like to support its continued development, you can sponsor [KeebleKapa on GitHub](https://github.com/sponsors/KeebleKapa). Sponsorship is entirely optional and does not change your rights under the GPL.
