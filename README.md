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

The current baseline is Minecraft 1.21.1 / Fabric / Java 21.

```bash
gradle build
```

The distributable JAR is written to `build/libs/`.

## Version compatibility

The compatibility target is Minecraft 1.21.1 through 26.4, covering stable releases 1.21.1–1.21.11 and 26.1–26.4. This range requires separate compatibility tracks: 1.21.x uses the current Java 21/Yarn-based source baseline, while 26.x requires Java 25 and a port to official Mojang names. The workflow currently compiles only 1.21.1 and 1.21.4; the remaining targets are not supported yet. See [docs/VERSION_SUPPORT.md](docs/VERSION_SUPPORT.md) for the verification policy and porting plan.

## Development status

The mod includes client-side visual modules and a Mod Menu configuration screen. Compatibility is claimed only for versions that compile and pass client smoke tests.
