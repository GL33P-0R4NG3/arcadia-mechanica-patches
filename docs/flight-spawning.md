# Natural spawning during flight

Introduced in Arcadia Patches 0.8.11 · Minecraft 1.21.1 · NeoForge

The server limits natural spawn attempts in chunks near fast airborne players. Existing mobs, spawners, chunk generation and simulation distance are unchanged.

| Players within 128 horizontal blocks of the chunk center | Passes retained |
| --- | --- |
| Any active player on foot, or in the flight grace period | All |
| Players in sustained flight (including hovering) without nearby AFK players | About 25% |
| Any AFK player | All |
| Nobody except spectators | Vanilla behavior |

The first 10-tick sample with at least 6 blocks of horizontal or upward displacement starts a 60-tick delay including that sample (3 seconds at 20 TPS). Hovering counts toward the delay and keeps the reduction active. Landing clears it immediately. This detects modded flight and flying mounts without requiring dragon-specific APIs. It can also detect fast airborne falls. Water, lava and climbing are excluded. Before activation, distances above 64 blocks per sample reset the delay as likely teleports.

Each eligible chunk pass is sampled independently. Actual mob counts depend on biome, light, mob caps and other spawn rules. The patch sets no population target.

## ServerCore

The reduction stacks with ServerCore. For Arcadia, use 3 ticks for monsters, ambient mobs, aquatic categories previously set to 10 and the four Aether categories. Keep creatures and hunters at 400 and axolotls at 1. With the previous 10-tick monster interval, fast flight would average one eligible pass per 40 ticks instead of 12.

## Deployment and verification

1. Stop the instance. Back up the current JAR and ServerCore configuration.
2. Replace the old Arcadia Patches JAR and synchronize clients. Restart the instance.
3. Compare similar terrain and light conditions below mob caps while standing, flying for several seconds, hovering and landing. Repeat with a stationary second player nearby. Compare spawn attempts and spark tick times across several runs.
4. To roll back, stop the instance and restore the previous JAR and configuration.
