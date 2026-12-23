# MVisuals

Client-side visual customization mod for Minecraft Java Edition (Fabric).

## Current development target

The first build target is **Minecraft 1.21.1 / Fabric / Java 21**. The requested range (1.16–26.4) spans multiple Minecraft rendering and loader API generations; it will be handled as separate compatibility targets rather than falsely claiming one binary works across every version. Additional targets will be added and CI-tested in stages.

## Planned features

- Nick Glow: readable player-name labels with outline and glow.
- Per-player color overrides: assign a separate color to each player (for example, a friend in green and everyone else in red), with an enable/disable switch per entry.
- Global default color and rendering settings.
- Client-side configuration stored in the local config directory; no server-side installation or server configuration required.
- Further visual modules and an in-game settings screen.

## Build

Requirements: JDK 21 and Gradle (the wrapper will be added with the build pipeline).

```bash
gradle build
```

The distributable JAR is written to `build/libs/`.

## Configuration

MVisuals stores its configuration in `.minecraft/config/mvisuals.json`. Player overrides are keyed by player name and use RGB hex colors.

> This project is in active development. Features are not considered supported until they compile and are tested on their stated Minecraft/Fabric target.
