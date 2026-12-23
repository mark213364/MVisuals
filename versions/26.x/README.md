# Minecraft 26.x port

This is a separate, unobfuscated-era Fabric project. The first CI target is
Minecraft **26.4.1** using the official Fabric toolchain.

Minecraft 26.1+ is no longer obfuscated. Fabric's current toolchain uses the
net.fabricmc.fabric-loom plugin, Java 25, no mappings dependency, and regular
Gradle dependency configurations. The 1.21.x sources cannot simply be compiled
unchanged against this API.

The 26.x build currently contains the client bootstrap and shared configuration
model. Rendering, HUD, keybinds, and settings UI are being ported into this
source family. **This is a development build, not a feature-complete release.**

Update Minecraft/Loader/Fabric API/Loom versions from
https://fabricmc.net/develop/ before adding another 26.x target.
