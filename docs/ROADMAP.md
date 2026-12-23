# MVisuals development roadmap

## Version compatibility

The requested Minecraft range 1.16–26.4 cannot be represented honestly as one universal Fabric binary. Minecraft rendering internals and Fabric API surfaces change between releases. The project will use a shared feature/configuration design and separate version-specific adapters/build targets.

Initial target: Minecraft 1.21.1, Fabric Loader 0.16.5+, Java 21.

A Minecraft version is considered supported only after its dedicated target compiles and a client smoke test passes. Older targets (starting with 1.16.5) and newer targets (including 26.4 if it is an official release with compatible Fabric tooling) will be added in compatibility stages.

## Nick Glow

- [x] Persistent global Nick Glow defaults.
- [x] Persistent per-player overrides keyed case-insensitively by player name.
- [x] Individual enabled/disabled state.
- [x] Individual RGB color, outline and glow preferences in the config model.
- [ ] In-game player override editor (search, color picker, toggle).
- [ ] Version-specific name-label rendering adapter.
- [ ] Verify outline and glow rendering in a live client.

## Visual modules

- [ ] Hit Visuals.
- [ ] Target / Armor / Potion HUD.
- [ ] FullBright and crosshair customization.
- [ ] Presets and configuration import/export.

## Design constraints

- Client-side only; no server plugin or server configuration.
- No combat automation or gameplay-affecting packet features.
- Per-player settings override the global Nick Glow defaults.
