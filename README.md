# MVisuals

Client-side visual customization mod for Minecraft Java Edition (Fabric).

## Configure in Fabric Mod Menu

Install Fabric API and Fabric Mod Menu. Open **Mods → MVisuals → Configure** to open the MVisuals settings screen. Cloth Config is bundled with the mod.

The settings screen currently provides:
- Global Nick Glow enable/disable, default color, outline and glow preferences.
- An **Игроки** category where you can add a player by name.
- Per-player enable/disable, HEX color, outline and glow preferences.

Example: add `Friend123` and set their color to `#35D07F`; leave the global default at `#FF3B30` for everyone else.

## Build

Initial target: Minecraft 1.21.1 / Fabric / Java 21.

```bash
gradle build
```

The distributable JAR is written to `build/libs/`.

## Version compatibility

The requested 1.16–26.4 range spans multiple Minecraft rendering and Fabric API generations. It needs separate compatibility targets. A version is supported only after its dedicated target compiles and passes a client test. The initial target is 1.21.1; broader version support is still planned.

## Development status

The Mod Menu configuration screen and persistent per-player settings are implemented. The actual name-tag outline/glow renderer and the rest of the visual modules are still under development.
