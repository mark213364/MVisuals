# Minecraft 26.x port

This is a separate Fabric project for the unobfuscated Minecraft 26.x line.
The CI matrix targets 26.1.2, 26.2, 26.3, and 26.4.1.

## Ported so far

- Client-only Nick Glow with local scoreboard cleanup, default outline/glow
  options, and per-player color overrides.
- Optional Mod Menu config screen plus a Right Shift fallback keybind.
- HUD extraction adapter for the different 26.x Fabric HUD callback signatures.
- Coordinates, FPS, keystrokes, armor durability, food, clock, compass,
  nearby-player list, target HUD, damage vignette, custom crosshair
  (cross/dot/circle), totem counter, and active-effect text overlays.
- Reversible client Fullbright and crosshair-target ESP.
- Client-side hit particles, player trails, and damage popups.

## Still being ported / verified

- HUD position editor, full HUD scale/animation behavior, item icons, and
  complete layout parity.
- Totem-pop notifications, China Hat world rendering, weather suppression,
  and improved world-space nametags.
- Runtime verification in each Minecraft version and exact visual parity with
  the 1.21.x implementation.

CI compilation is not a substitute for in-game testing. This remains a
development port until the remaining modules and runtime checks are complete.

Minecraft 26.1+ uses official unobfuscated names and Java 25. Check the
Fabric develop page for each target's current loader, API, and Loom versions.
