# Minecraft version support

MVisuals keeps 1.21.1 as its baseline and now has a separate CI build target for 1.21.4. A CI target is not considered supported until compilation and client smoke testing both pass.

## Compatibility policy

A Minecraft version is considered supported only after all of the following pass:
- Loom resolves the exact Minecraft, mappings, loader and Fabric API versions.
- The common client code compiles against that version.
- Version-specific mixins and render hooks apply without injection errors.
- A client smoke test confirms ClickGUI, HUD, player rendering, particles and config persistence.
- A version-specific JAR is published with the Minecraft version in its filename.

## Target range

The requested target range is 1.21.1 through 26.4. This range spans multiple Minecraft API and Java toolchain generations. It cannot safely be represented by changing only the Minecraft version property.

| Target | Status |
| --- | --- |
| 1.21.1 | Current baseline; CI build target |
| 1.21.2–1.21.x | Not yet verified |
| 1.22–26.4 | Not yet verified; requires per-version compatibility work |

## Planned build layout

The compatibility work will keep shared configuration and feature logic separate from version-specific rendering, input and mixin adapters. Each version target declares its own mappings, loader, Fabric API, Mod Menu and Cloth Config versions. CI builds each target independently. The current source is still shared and any API incompatibility must be resolved before claiming runtime support. No version will be marked supported merely because Gradle accepts its version number.

## Current limitations

The current source uses 1.21.1 Yarn names and rendering/event APIs directly. In particular, HUD rendering, world rendering, entity glow, packet mixins and Mod Menu integration need verification or adapters for later versions. Until those adapters and smoke tests exist, use the 1.21.1 JAR only.
