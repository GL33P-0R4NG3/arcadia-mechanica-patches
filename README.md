# Arcadia Patches

**Minecraft 1.21.1 · NeoForge 21.1.268 · In testing**

Arcadia Patches brings together compatibility fixes and gameplay rules for **Arcadia Mechanica**, a private modpack where magic, dragons and Create machinery share a world. Most of these patches started with something we ran into while playing, like a dragon getting sliced in half by a portal or two inventory buttons fighting over the same spot.

I work on this in my free time. I'm sharing the source so other players and mod authors can see what changed, reproduce problems and reuse fixes. The pack is still in private testing and may get a public release later. Expect some rough edges, especially after upstream updates.

[Browse the patch index](PATCHES.md) · [Build from source](docs/building.md) · [Dragon setup and checks](docs/dragons.md) · [Flight spawning](docs/flight-spawning.md)

## What changes in game?

| Area | Examples |
| --- | --- |
| Portals | Entity projection with Iris, multipart rendering, pet and enemy pursuit, fast flight and projectile exits, mounted camera handling |
| Dragons and origins | Combined dragon picker, crouching clearance, bareback riding, hidden rider hitboxes, mob targeting and ability suppression during transformations |
| Mental Magic | Creature spirits, Rite of Forgetting, inscription circle interactions |
| Modern Foundry | Recessed ladders and Overslime regeneration in dragon claws |
| Client compatibility | Inventory button placement, particle handling and rendering fixes |
| Pack rules | Join and AFK protection, rider protection, fewer natural spawn attempts during sustained flight |

Each entry in the [patch index](PATCHES.md) has a searchable ID. It covers the affected mods, where the code runs, what to retest and when a workaround can be removed. Retired and disabled patches are listed separately.

## Can I use only some of the mods?

Yes. Starting with 0.8.33, Arcadia checks for each integration's mods at startup. For example, Dragon Survival alone enables crouching adjustments. The combined picker also needs NeoOrigins. Portal following works independently of the dragon movement integration.

**The pack rules still apply.** Join protection, AFK handling and flight spawning use Minecraft and NeoForge directly. Installing this mod changes gameplay even with no other mods installed. Selection is automatic, with no general per-patch toggle.

Check the [reference versions](PATCHES.md) before updating. An installed mod with a changed API can still break a patch. Mental Magic is optional, but if installed it must be version 1.0.1. The separate Mental Magic Patches project handles the handbook, spell slots, continuous lasers, JEI and Jade. Avoid combining it with Arcadia versions through 0.8.25.

## Trying a build

1. Back up the world and use a disposable profile for the first run.
2. [Build the JAR](docs/building.md). Put one copy in the client and server `mods` folders, replacing older Arcadia Patches versions. Single-player only needs the client installation.
3. Match gameplay mods on both sides. The spirit roster depends on which creature mods are present. Removing mods can remove registered content from an existing world.
4. Restart and check the relevant scenario in the patch index. The dragon picker also needs [pack configuration](docs/dragons.md).

This repository contains the patch mod. The modpack, its world, third-party mods and private server configuration are separate.

## Reporting problems

Please include the patch ID if known, exact mod versions, whether you used single-player or a dedicated server, and the shortest steps that reproduce the problem. Include what you expected and what actually happened. Redact personal paths, server addresses and tokens from logs before sharing them.

## License

Arcadia Patches source is available under the [MIT License](LICENSE). Third-party mods and the Gradle wrapper retain their own licenses. This is an independent community project.
