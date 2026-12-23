# Minecraft 26.x port

This is a separate Fabric project for the unobfuscated Minecraft 26.x line.
The CI matrix currently compiles this source family against 26.1.2, 26.2,
26.3, and 26.4.1.

## Ported so far

- Client-only Nick Glow with per-player overrides and local scoreboard cleanup.
- HUD extraction adapter that supports the 26.x Fabric HUD callback signatures.
- Coordinates, FPS, keystrokes, armor durability, food, clock, compass,
  nearby-player list, target HUD, damage vignette, custom crosshair,
  totem counter, and active-effect text overlays.
- Reversible client Fullbright and crosshair-target ESP.

The renderer is an in-progress port. It does not yet have feature parity with
the 1.21.x branch: the category settings screen, HUD editor, Mod Menu entry,
hit particles, player trails, damage numbers, totem-pop notifications,
improved nametags, and China hat rendering still need dedicated 26.x adapters.
The current CI proves compilation only; it is not a runtime test.

Minecraft 26.1+ uses official unobfuscated names and Java 25. Check the
Fabric develop page for each target's current loader, API, and Loom versions.
