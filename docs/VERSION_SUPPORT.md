# Minecraft version support

## Target range

The requested range covers these stable release targets (snapshots and pre-releases are excluded):

- Minecraft 1.21.1, 1.21.2, 1.21.3, 1.21.4, 1.21.5, 1.21.6, 1.21.7, 1.21.8, 1.21.9, 1.21.10 and 1.21.11.
- Minecraft 26.1, 26.2, 26.3 and 26.4.

A patch release in the 26.x line (for example 26.4.1) is outside the requested endpoint unless explicitly added later.

## Compatibility policy

A version is supported only after all of the following pass:
- Exact Minecraft, mappings, loader, Fabric API and optional integration dependencies resolve.
- The version-specific source set compiles.
- Mixin targets apply without injection errors in a launched client.
- A client smoke test covers Mod Menu configuration, HUD rendering, world/player visuals, particles and config persistence.
- A version-specific JAR is produced and identified by its Minecraft version.

A successful Gradle build alone is a compile target, not proof of runtime support.

## Current verified baseline

| Version | CI compile target | Client smoke test | Support status |
| --- | --- | --- | --- |
| 1.21.1 | Yes | Not recorded here | Baseline; runtime support still needs a documented smoke test |
| 1.21.4 | Yes | Not recorded here | Compile target only |
| 1.21.2–1.21.3, 1.21.5–1.21.11 | No | No | Planned |
| 26.1–26.4 | No | No | Planned |

## Porting tracks

### Track A — 1.21.x

Keep Java 21 and Yarn mappings, but validate each Minecraft/Fabric API combination independently. Changes in rendering callbacks, HUD drawing, entity state and mixin targets must be isolated behind version-specific adapters where required.

Targets: 1.21.1 through 1.21.11.

### Track B — 26.x

Minecraft 26.x is a separate porting track. It uses Java 25 and official Mojang names rather than the old Yarn-named source assumptions. It therefore needs a dedicated source/mapping strategy and version-specific render and mixin adapters; simply adding 26.x entries to the existing 1.21.x Gradle matrix will not work.

Targets: 26.1 through 26.4.

## Architecture requirements

Shared configuration, feature state and visual calculations should remain common where APIs permit. Minecraft-facing rendering, input, entity access and mixins belong in version-specific adapters/source sets. CI must build every declared target independently and publish clearly named artifacts. Do not silently fall back to a different Minecraft version when a requested target fails.

## Current limitations

The existing implementation directly uses 1.21.1 Yarn names and rendering/event APIs. The current workflow has compile targets for 1.21.1 and 1.21.4 only. Other versions are not supported yet. In particular, HUD/world rendering, entity glow, packet mixins and Mod Menu integration need per-target verification. No compatibility claim should be made until the checks above pass.
