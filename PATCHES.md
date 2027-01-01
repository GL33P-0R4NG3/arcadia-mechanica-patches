# Arcadia Patches compatibility index

Minecraft 1.21.1 · NeoForge 21.1.268. Current inventory for Arcadia Patches 0.8.40. Search the source for an ID to find the related code. The tables and notes record the observed builds, not a guarantee of compatibility with future releases.

[Client fixes](#client-compatibility) · [Origins](#origin-selection-and-powers) · [Riding](#dragon-riding) · [Dragon size](#dragon-dimensions) · [Magic](#mental-magic-pack-features) · [Foundry](#modern-foundry-compatibility) · [Protection](#idle-and-login-protection) · [Spawning](#natural-spawning) · [Followers](#portal-integration) · [Retired work](#retired-disabled-and-transferred-patches)

[Build and verification](docs/building.md) · [Dragon setup](docs/dragons.md) · [Flight spawning](docs/flight-spawning.md)

**Reference profile** · NeoOrigins 3.0.3, Dragon Survival 2.0.78, Playable Dragons 3.18.0, Book of Dragons 1.4.2, Fauna Engine 1.3, Mental Magic 1.0.1, Modern Foundry (TinkersConstruct unofficial port 1.6.1), Sophisticated Backpacks 3.26.28.2310, WATUT 1.2.7, Sodium 0.8.15, Accessories 1.1.0-beta.54, Particular 1.6.3, Aether 1.5.10 and Immersive Portals Revamped 2.10.8.

**Reading the index** · Host includes the integrated server. Both means coordinated client and host behavior. Recheck instructions describe future tests, not past results. Pack rules may remain intentional even after a mod update.

## AP-CORE-01 · Optional integrations

**0.8.33 · Both sides**

[PatchPlugin](src/main/java/me/gleepowo/arcadiamechanicapatches/PatchPlugin.java) checks the [required mod IDs](src/main/java/me/gleepowo/arcadiamechanicapatches/PatchRequirements.java) before Mixin applies each hook. The [entry point](src/main/java/me/gleepowo/arcadiamechanicapatches/ArcadiaMechanicaPatches.java) registers optional handlers after mod discovery. Shared protection and portal code isolate mod-specific classes behind presence checks.

**Recheck** — Run `verifyOptionalMods` after changing any registration. Test login without integration mods, then portal following with only Immersive Portals Revamped and its dependencies. Check dragon-specific movement with Book of Dragons and Fauna Engine restored. Keep these guards while third-party integrations share one JAR.

## Portal transfer and rendering

| ID | First build | Affected mods | Runs on |
|---|---|---|---|
| AP-PORTAL-01 | 0.8.18 | Immersive Portals Revamped, Fauna Engine | Server |
| AP-PORTAL-02 | 0.8.29 | Immersive Portals Revamped, Iris, NeoForge multipart entities | Client |
| AP-PORTAL-03 | 0.8.30 | Fauna Engine, Book of Dragons, Immersive Portals Revamped | Client |
| AP-PORTAL-04 | 0.8.31 | Immersive Portals Revamped, Aether portal rules | Server |
| AP-PORTAL-11 | 0.8.32 | Fauna mounted view through Immersive Portals | Client |
| AP-PORTAL-12 | 0.8.32 | Fauna animation after mounted portal travel | Client |
| AP-PORTAL-13 | 0.8.34 | Immersive Portals Revamped 2.10.8 and Iris 1.8.14-beta.1 | Client |
| AP-PORTAL-14 | 0.8.35 | Immersive Portals Revamped 2.10.8 projectile exit | Host |
| AP-PORTAL-15 | 0.8.35 | Immersive Portals Revamped 2.10.8 fast regular entities | Host |

Here “server” includes single-player's integrated server. Updating the client alone cannot change a dedicated server's logs. Tessellate's packet threading and railway changes are documented separately in that fork's PATCHES.md.

### AP-PORTAL-01 · Multipart transfer ownership

The parent owns the crossing. NeoForge PartEntity children can share the parent's entity type. Transferring a child independently risks recreating a whole mob. See the two PartEntity checks in [PortalMultipartMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/PortalMultipartMixin.java). The same file also contains unrelated follow and retry hooks.

After an Immersive Portals or Fauna update, check whether both candidate selection and direct transfer exclude children. Test passing and grazing the portal repeatedly with a tamed dragon. Check for one parent, retained ownership and working hitboxes on both sides. Retire only the child exclusions if upstream covers both paths.

### AP-PORTAL-02 · Project the full model

Observed with Immersive Portals Revamped 2.10.8, Iris 1.8.14-beta.1, Fauna Engine 1.3 and Book of Dragons 1.4.2. The normal renderer can miss limbs outside the parent box and disables ordinary projection when Iris is present. [MultipartPortalView](src/main/java/me/gleepowo/arcadiamechanicapatches/MultipartPortalView.java) checks part bounds. [MultipartPortalRenderMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/MultipartPortalRenderMixin.java) clips and projects the parent without new physical entities. [PortalPartGeometry](src/main/java/me/gleepowo/arcadiamechanicapatches/PortalPartGeometry.java) handles plane tests.

Plane checks passed. The player confirmed smooth rendering with Toothless. Other models and shader combinations remain unverified. On update, test nose, wings and tail crossing separately with Iris on and off. Watch for double images. If upstream handles both part bounds and shader projection, remove the client mixin, helper and now-unused geometry checks. Keep AP-PORTAL-01 independent.

### AP-PORTAL-13 · Ordinary entity projection with Iris

Immersive Portals Revamped 2.10.8 tracks collisions but disables cross-portal projection when Iris is present. For ordinary entities, [MultipartPortalView](src/main/java/me/gleepowo/arcadiamechanicapatches/MultipartPortalView.java) reads the existing collision and rechecks it before drawing. [MultipartPortalRenderMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/MultipartPortalRenderMixin.java) uses the AP-PORTAL-02 clipping and projection path. This adds no physical entities or server work. Native projection, mirrors, shadow passes and the camera player stay outside the fallback. At overlapping openings only the primary contact is used.

**Recheck** — In-game verification pending. Watch a cow, dropped item and another player partially cross both ways. Test with shaders on and off, then without Iris. Check for duplicate images, stale silhouettes after backing away and changes to dragon wings. Retire the ordinary contact branch if upstream enables native projection with Iris. Keep the multipart bounds fix independent.

### AP-PORTAL-14 · Projectiles exiting behind the opening

Immersive Portals Revamped 2.10.8 predicts a projectile's next position during detection. Its exit ray only reaches one block forward. On a miss it transforms the previous position, which can put the projectile behind the destination portal and send it back. [ProjectilePortalExitMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/ProjectilePortalExitMixin.java) keeps successful results and [retries](src/main/java/me/gleepowo/arcadiamechanicapatches/ProjectilePortalExit.java) the selected opening with the original detection segment. IPR still owns transformation, velocity, clearance and cooldowns. No chunks are kept loaded.

**Recheck** — A local plane replay of 27 Nether and Overworld transfers recovered 13 misses and preserved 14 original hits. In-game verification is pending. Throw pearls and fire arrows through both faces and near the frame. Check for immediate return crossings. Retire when IPR uses its actual detected intersection for placement. Keep AP-PORTAL-15's backward trace if still needed.

### AP-PORTAL-15 · Fast regular entities

[FastPortalFlightMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/FastPortalFlightMixin.java) expands the existing loaded-entity scan margin from 4.5 to 8 blocks. This can examine more entities near busy portals. Above the original squared travel limit of 20, [FastPortalFlight](src/main/java/me/gleepowo/arcadiamechanicapatches/FastPortalFlight.java) requires an actual eye path through the opening, a step of at most 8 blocks and forward velocity of at least half the measured displacement. The same check permits a longer exit trace in AP-PORTAL-14. No extrapolation for ordinary mobs. Player and rider transfers use IPR's separate path and keep all their existing checks.

**Recheck** — Run `verifyProjectileExit` and test unmounted flyers in both directions. Check fast approaches that stop before the plane, near misses, discontinuous position changes and ordinary mounted flight. Profile busy portals. Retire when upstream supports longer validated movement and exit traces. In-game verification is pending.

### AP-PORTAL-03 · Mounted camera jumps

Fauna Engine 1.3 stores absolute camera coordinates during Book of Dragons 1.4.2 loose-follow flight. Immersive Portals Revamped 2.10.8 moves the vehicle into a new coordinate system. [FaunaPortalCameraMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/FaunaPortalCameraMixin.java) resets Fauna's smoothing immediately after McHelper.adjustVehicle for a local Fauna rider. On-foot F5 and ordinary flight are unaffected.

An isolated test of Fauna's smoother confirmed the first new sample used destination coordinates. The player confirmed that the initial camera jump stopped. The view and terrain pose required separate fixes in AP-PORTAL-11 and AP-PORTAL-12. Fly across both ways with loose follow enabled, compare with on-foot F5, and verify smoothing resumes. Remove this client mixin when Fauna rebases or resets its camera on both regular and forced vehicle transfers.

### AP-PORTAL-04 · Unrelated Aether conversion errors

Immersive Portals Revamped 2.10.8 tried the Aether conventional conversion rules on trips to the Nether and Iron's pocket dimension. Its destination check logged “The player is not in the correct world” before rejecting the attempt. [AetherConversionMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/AetherConversionMixin.java) returns the same false result early only for an unrelated third dimension on those two rules. [AetherConversion](src/main/java/me/gleepowo/arcadiamechanicapatches/AetherConversion.java) preserves same-world anomalies, valid routes and other converters. No logger is muted.

verifyAetherConversion passed and the injection signature matched 2.10.8. Dedicated server verification pending. Test conventional travel to the Nether and pocket dimension, then actual Aether conversion both ways. Remove this mixin and helper if upstream filters by destination before running conversion or treats unrelated travel as a normal non-match.

## Client compatibility

### AP-CLIENT-01 · WATUT × Mental Magic

**by 0.2.0 · Client**

Bypasses a rewritten particle removal call that can throw NoSuchMethodError. Handles both transformation orders and particle reset.

**Recheck** — Watch another player start and stop activities, then disconnect. Retire when removal works unpatched under both mods.

[ParticleRemovalMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/ParticleRemovalMixin.java)

### AP-CLIENT-02 · Dragon Survival × Mental Magic

**0.5.0 · Client**

Moves the dragon inventory button 20 pixels right, leaving Magic Slots in place.

**Recheck** — Toggle recipe book on both human and dragon inventories. Remove once buttons no longer overlap.

[DragonInventoryButtonMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/DragonInventoryButtonMixin.java)

### AP-CLIENT-03 · Sodium × Accessories

**0.7.1 · Client**

Opts the Accessories vertex consumer out of Sodium intrinsics to avoid an incompatible rendering path.

**Recheck** — Render equipped accessories with and without shaders. Retire once the consumer implements the expected contract.

[SodiumAccessoriesCompatMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/SodiumAccessoriesCompatMixin.java)

### AP-CLIENT-04 · Particular × NeoForge

**0.8.4 · Client**

Returns false for screen shake before the common config is loaded. Later reads use the configured value.

**Recheck** — Cold start with menu audio, then verify shake settings work. Remove once upstream guards early reads.

[ParticularConfigMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/ParticularConfigMixin.java)

## Origin selection and powers

### AP-ORIGIN-01 · NeoOrigins × Dragon Survival

**0.4.0 · Client**

Groups three real species into a single picker row, opens the altar and editor, then submits the real choice. No synthetic origin is saved.

**Recheck** — Check cancel, random selection, each species and reconnect. Disable with -Darcadia.disableDragonPicker=true. Retire when native selection completes both steps.

[DragonPicker](src/main/java/me/gleepowo/arcadiamechanicapatches/DragonPicker.java) · [DragonFlow](src/main/java/me/gleepowo/arcadiamechanicapatches/DragonFlow.java) · [DragonRowsMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/DragonRowsMixin.java) · [DragonSelectionMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/DragonSelectionMixin.java) · [DragonDisplayMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/DragonDisplayMixin.java) · [DragonEditorMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/DragonEditorMixin.java) · [DragonAltarMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/DragonAltarMixin.java)

### AP-ORIGIN-02 · NeoOrigins × Dragon Survival

**0.5.0 · Host**

Tracks selection, cancellation and completion. After confirmation grants five minutes of mob-target and PvP protection, with a private notice. A living-target attack ends grace. Mining does not. NeoOrigins owns the initial damage grace.

**Recheck** — Check long edits, cancellation, projectiles, mining, PvP and expiry. Recheck handler signatures on NeoOrigins updates. Preserve shared away and rider handling.

[OriginProtection](src/main/java/me/gleepowo/arcadiamechanicapatches/OriginProtection.java) · [OriginProtectionMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/OriginProtectionMixin.java) · [ProtectedPlayerMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/ProtectedPlayerMixin.java)

### AP-ORIGIN-03 · Playable Dragons × NeoOrigins

**0.6.0 · Both**

Tracks possession with a hidden dragon_form effect, blocks activation requests and pauses origin-granted power conditions. The server verifies the actual possessor.

**Recheck** — Try origin and class abilities during possession, dismount and relog. Retire when native form rules cover both input and passive dispatch. Check effect registry compatibility first.

[DragonForm](src/main/java/me/gleepowo/arcadiamechanicapatches/DragonForm.java) · [DragonFormClient](src/main/java/me/gleepowo/arcadiamechanicapatches/DragonFormClient.java) · [DragonActivationMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/DragonActivationMixin.java) · [DragonPowerMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/DragonPowerMixin.java) · [ArcadiaMechanicaPatches](src/main/java/me/gleepowo/arcadiamechanicapatches/ArcadiaMechanicaPatches.java)

## Dragon riding

### AP-RIDE-01 · Book of Dragons × Dragon Survival

**0.6.2 · Host**

Protects real riders against incoming damage during wild and tamed rides, including rides on dragon players. Excludes possession and the mount itself.

**Recheck** — Test bucking, PvP and immediate dismount. This is a pack rule. Remove only the rider branch if policy changes.

[OriginProtection](src/main/java/me/gleepowo/arcadiamechanicapatches/OriginProtection.java)

### AP-RIDE-02 · Book of Dragons × Fauna Engine

**0.6.3 · Both**

Permits eligible owners to mount tame dragons without tack. Current code suppresses timed ejection and returns FREE while bareback. Steering still needs a saddle.

**Recheck** — Test owner, stranger, wild, possessed and saddled cases. Recheck Fauna mount checks, timeout and order separately.

[BarebackDragonMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/BarebackDragonMixin.java)

## Dragon dimensions

### AP-DRAGON-01 · Dragon Survival

**0.8.2 · Host and client**

Limits crouch height to 62.5% where needed. Tucks width by up to 10% above 0.78 blocks without forcing all ancient dragons through doors.

**Recheck** — Check small, adult and ancient hitboxes at doors, stairs and ceilings. Keep unless native crouching meets the pack rule.

[DragonCrouchMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/DragonCrouchMixin.java)

### AP-DRAGON-02 · Playable Dragons controller and Dragon Survival abilities

**0.8.36 · Host and client**

Only the player controlling a possessed dragon gets a 0.02-block seat anchor and loses vanilla picking and pushing. The dragon keeps its multipart hitboxes. Seat coordinates, camera height, ownership and shared health stay with Playable Dragons. Normal passengers keep their hitboxes.

With Dragon Survival installed, reject new casts and let its ability tick automatically disable and recover abilities. This does not strip existing potions, rewrite progression or disable unrelated spell systems. See AP-ORIGIN-03 for NeoOrigins.

**Recheck** — Compare F3+B, arrows and melee at the seat and body with a normal passenger. Check camera, casting, passive recovery, dismount, death and relog. Retire the bounds and targeting hooks when Playable Dragons handles its hidden rider. Recheck ability hooks separately on Dragon Survival updates.

Implementation in PossessorBoundsMixin, PossessorTargetMixin, PossessorCastMixin and PossessorAbilityMixin.

### AP-DRAGON-03 · Playable Dragons mob aim

**0.8.37 · Host**

[DragonForm](src/main/java/me/gleepowo/arcadiamechanicapatches/DragonForm.java) redirects NeoForge mob target selection from the hidden controller to the live dragon. Invalid targets clear instead. On first marker application, recheck existing targets and attack memories within 64 blocks per axis. Ordinary passengers and unrelated targets are unchanged. Custom AI that bypasses these events can still aim independently.

**Recheck** — Let a skeleton acquire the player before and after possession. Compare arrow height, melee pursuit, ordinary riding and dismount. Retire when Playable Dragons routes mob targeting to its body.

## Mental Magic pack features

### AP-MAGIC-01 · Mental Magic

**by 0.6.5 · Host**

Sneak-use an emerald at an empty idle circle, then confirm with the emerald in the offhand and empty main hand within eight seconds. Frees an awakening slot and resets a dependent domain. Excludes Blood and ascension.

**Recheck** — Check invalid targets, timeout, active spells, cost and reconnect. Retire if a native respec replaces this ritual.

[ForgettingRite](src/main/java/me/gleepowo/arcadiamechanicapatches/ForgettingRite.java)

### AP-MAGIC-02 · Mental Magic × modded creatures

**0.8.0 · Both**

Adds entity-specific spirits before registry creation. The 190 roster rows in arcadia-spirits.psv supply names, spirit templates, XP and chances. Build tasks generate models and language entries. Only rows with a loaded source mod are registered. Duplicate definitions fail validation.

**Recheck** — Check registration, loot and XP by species. Review individual rows as upstream adds support. Migrate saved item IDs before removing registered spirits.

[ArcadiaSpirits](src/main/java/me/gleepowo/arcadiamechanicapatches/ArcadiaSpirits.java) · [SpiritFactory](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/SpiritFactory.java) · [SpiritTableMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/SpiritTableMixin.java)

### AP-MAGIC-03 · Mental Magic interactions

**0.8.6 · Client diagnostic**

Opt-in circle click and outgoing packet diagnostics. CircleSendMixin is in the CircleTraceMixin source. Enable with config/arcadia-circle-debug.enabled.

**Recheck** — Remove the marker file to stop tracing. Remove both mixin registrations together if retiring diagnostics.

[CircleTrace](src/main/java/me/gleepowo/arcadiamechanicapatches/CircleTrace.java) · [CircleTraceMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/CircleTraceMixin.java)

## Modern Foundry compatibility

### AP-FOUNDRY-01 · Modern Foundry × Mental Magic

**0.8.7 · Both**

Skips the chestplate interaction listener for an empty-hand circle click so Mental Magic can retrieve the offering. Event cancellation remains authoritative.

**Recheck** — Test retrieval while wearing armor, then test denied interactions in a protected claim. Remove once the listener yields to circle use.

[FoundryCircleMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/FoundryCircleMixin.java)

### AP-FOUNDRY-02 · Modern Foundry × player size

**0.8.12 · Both**

Adds a facing-aware contact check for recessed seared and scorched ladders when the normal climb check fails. Complements AP-DATA-05.

**Recheck** — Test both ladder types at multiple player sizes and from the back. Retire if native ladder geometry works. See verifyLadders.

[FoundryLadderMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/FoundryLadderMixin.java) · [LadderContact](src/main/java/me/gleepowo/arcadiamechanicapatches/LadderContact.java)

### AP-FOUNDRY-03 · Modern Foundry × Dragon Survival

**0.8.14 · Host**

Runs only the Overgrowth modifier inventory hook for eligible claw tools. Skips hands and active use to avoid double ticking. Foundry owns Overslime chance and capacity.

**Recheck** — Compare idle claws against held tools and normal inventory. Retire when claw slots tick this modifier natively. This does not implement Mending.

[ClawOvergrowth](src/main/java/me/gleepowo/arcadiamechanicapatches/ClawOvergrowth.java)

## Idle and login protection

### AP-AFK-01 · Minecraft × Arcadia

**0.8.3 · Host**

After five minutes idle, suppresses targeting and incoming damage except void and generic kill. Shares activity and damage checks with origin grace.

**Recheck** — Test idle, movement, attack and respawn. Preserve AP-AFK-02 and AP-ORIGIN-02 if changing the timer.

[AfkProtection](src/main/java/me/gleepowo/arcadiamechanicapatches/AfkProtection.java) · [OriginProtection](src/main/java/me/gleepowo/arcadiamechanicapatches/OriginProtection.java) · [ProtectedPlayerMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/ProtectedPlayerMixin.java)

### AP-AFK-02 · NeoForge × Sophisticated Backpacks

**0.8.8–0.8.9 · Both**

Starts protected while loading. Movement input, mining, successful block use and external menus end join protection. Personal inventory and carried backpacks are exempt. Includes server travel fallback.

**Recheck** — Test slow login, movement, backpack, chest and chest minecart. Update both payload ends together. Keep until native login protection covers the same cases.

[AfkProtection](src/main/java/me/gleepowo/arcadiamechanicapatches/AfkProtection.java) · [JoinMovement](src/main/java/me/gleepowo/arcadiamechanicapatches/JoinMovement.java) · [JoinMovementClient](src/main/java/me/gleepowo/arcadiamechanicapatches/JoinMovementClient.java) · [JoinBlockUseMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/JoinBlockUseMixin.java) · [PersonalBackpack](src/main/java/me/gleepowo/arcadiamechanicapatches/PersonalBackpack.java) · [ArcadiaMechanicaPatches](src/main/java/me/gleepowo/arcadiamechanicapatches/ArcadiaMechanicaPatches.java)

## Natural spawning

### AP-SPAWN-01 · Minecraft natural spawning

**0.8.10–0.8.11 · Host**

After fast airborne movement and about three seconds aloft, samples about 25% of natural passes if every nearby non-spectator qualifies. Hovering retains it. AFK or grounded players within 128 horizontal blocks preserve ordinary attempts.

**Recheck** — Run verifyFlight. Test a mixed group and an AFK farm. Remove if equivalent host scheduling replaces it. Existing mobs and spawner ticks are separate.

[AfkSpawnMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/AfkSpawnMixin.java) · [FlightSpawning](src/main/java/me/gleepowo/arcadiamechanicapatches/FlightSpawning.java) · [Motion](src/main/java/me/gleepowo/arcadiamechanicapatches/Motion.java)

## Portal integration

### AP-PORTAL-05 · Immersive Portals × pets

**0.8.19 · Host**

Starts a temporary follow task after the owner crosses. Runs on the mob AI tick with eligibility checks. Separate from multipart transfer exclusion.

**Recheck** — Check a following pet, sitting pet and leashed pet. Retire the pet branch when upstream reliably follows the owner.

[PetPortalFollow](src/main/java/me/gleepowo/arcadiamechanicapatches/PetPortalFollow.java) · [PetPortalStep](src/main/java/me/gleepowo/arcadiamechanicapatches/PetPortalStep.java) · [PetPortalStepMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/PetPortalStepMixin.java) · [PortalMultipartMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/PortalMultipartMixin.java)

### AP-PORTAL-06 · Immersive Portals × pets

**0.8.20 · Host**

Checks footing and clearance to move an arriving mob off the exit plane without pushing it into hazards.

**Recheck** — Check narrow ledges, lava and obstructed exits. Run verifyPetExit. Retire when native exits avoid immediate returns.

[PetPortalExit](src/main/java/me/gleepowo/arcadiamechanicapatches/PetPortalExit.java) · [ExitPlan](src/main/java/me/gleepowo/arcadiamechanicapatches/ExitPlan.java) · [PortalMultipartMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/PortalMultipartMixin.java)

### AP-PORTAL-07 · Immersive Portals

**0.8.21–0.8.24 · Host diagnostic**

Tracks crossing attempts and arrival with bounded DEBUG logging since 0.8.24. Disable with -Darcadia.disablePortalTrace=true.

**Recheck** — Check INFO remains quiet. Remove trace calls separately from teleport logic when diagnostics are no longer needed.

[DragonPortalTrace](src/main/java/me/gleepowo/arcadiamechanicapatches/DragonPortalTrace.java) · [PortalTrace](src/main/java/me/gleepowo/arcadiamechanicapatches/PortalTrace.java) · [PortalMultipartMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/PortalMultipartMixin.java)

### AP-PORTAL-08 · Immersive Portals × follower AI

**0.8.22–0.8.23 · Host**

Handles missed crossings, avoids duplicate native transfers and tries a safe run-up of two to five blocks, at most twice.

**Recheck** — Check a small dragon stuck on the sill and an obstructed approach. Run verifyPetExit. Retire when native retries cover missed crossings.

[PetPortalFollow](src/main/java/me/gleepowo/arcadiamechanicapatches/PetPortalFollow.java) · [PortalRunUp](src/main/java/me/gleepowo/arcadiamechanicapatches/PortalRunUp.java) · [PortalMultipartMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/PortalMultipartMixin.java)

### AP-PORTAL-09 · Immersive Portals × pursuing mobs

**0.8.27 · Host**

Extends follow handling to eligible existing pursuers. Falls back to native handling when the chase is not accepted.

**Recheck** — Check a hostile chasing a player across a portal and a neutral bystander. Remove only the chaser path if upstream handles it.

[PetPortalFollow](src/main/java/me/gleepowo/arcadiamechanicapatches/PetPortalFollow.java) · [PortalMultipartMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/PortalMultipartMixin.java) · [PetPortalExit](src/main/java/me/gleepowo/arcadiamechanicapatches/PetPortalExit.java)

### AP-PORTAL-10 · Immersive Portals × pathfinding

**0.8.28 · Host**

Searches near the player's crossing point for accessible ground instead of always walking to the middle of a large portal.

**Recheck** — Check edge entry, airborne player and blocked footing. Retire when native navigation finds the nearest usable entrance.

[PortalEntry](src/main/java/me/gleepowo/arcadiamechanicapatches/PortalEntry.java) · [PetPortalFollow](src/main/java/me/gleepowo/arcadiamechanicapatches/PetPortalFollow.java)

### AP-PORTAL-11 · Preserve the mounted camera across the opening

**0.8.32 · Client · Fauna Engine 1.3, Book of Dragons 1.4.2, Immersive Portals Revamped 2.10.8**

Ordinary F5 traversal worked. Mounted F5 could stay on the rider’s side. CrossPortalViewRendering probes a full camera but then reconstructs a third-person arm using a four-block base distance. The profile uses eight blocks before weight scaling. [MountedPortalViewMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/MountedPortalViewMixin.java) uses the probed endpoint, including Fauna’s offsets. [MountedZoomMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/MountedZoomMixin.java) remembers the requested distance before vanilla shortens it. Only the temporary portal probe can extend past a source-side obstruction at or beyond an eligible portal. [MountedPortalView](src/main/java/me/gleepowo/arcadiamechanicapatches/MountedPortalView.java) checks destination walls in the other level. IP still renders the view. No flight physics or global camera settings change.

**Recheck** — Park a mounted dragon just outside the portal, turn the camera through it in both directions and compare to on-foot F5. Check walls on either side, front view and normal flight. Retire when IP uses the actual modded camera arm and resolves collision on the correct side. Recheck the static probe fields and Camera.setup call on IP updates.

### AP-PORTAL-12 · Rebase the dragon’s cached footing

**0.8.32 · Client · Fauna Engine 1.3, Immersive Portals Revamped 2.10.8**

A crossing produced a long raycast in Fauna’s AttitudeSolver ground probe. Its forward reach includes four times the displacement from groundOld. A portal can make this displacement hundreds of blocks. After IP adjusts the vehicle, [FaunaPortalCameraMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/FaunaPortalCameraMixin.java) calls Fauna’s own readGround through [FaunaGroundAccess](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/FaunaGroundAccess.java). [PortalFooting](src/main/java/me/gleepowo/arcadiamechanicapatches/PortalFooting.java) invalidates terrain and motion history. Only this mount’s interpolated pose is discarded. No entity move, damage, fall distance or server-side state is changed.

**Recheck** — Fly through a portal with a large coordinate difference. Hover immediately and inspect the dragon, ground alignment and log for long rays. Repeat in reverse. Retire when Fauna rebases these caches after a dimension change. Keep AP-PORTAL-03 independent. Shader pipeline startup can still affect frame time.

[Mounted crossing checks](src/mountedCheck/java/me/gleepowo/arcadiamechanicapatches/MountedCrossingCheck.java) cover distance guards, wall clearance and a synthetic crossing with Fauna’s real AttitudeState. These are isolated checks. Live visuals and shader timing are unverified.

### AP-PORTAL-13 · Adaptive Nether frame placement

**0.8.38 · Host · Immersive Portals Revamped 2.10.8 · Optional Open Parties and Claims 0.34.1**

A deep cave mapped to Y −3. Creative placement used that point as the lower corner, so the Nether frame lost its bottom and both links broke. NetherFrameMixin intercepts new player-created adaptive exits from the Overworld after the existing-frame search. Ordinary air placement runs first with upstream forced placement disabled.

For vertical frames, Survival and Creative can try up to 15 nearby planes centered horizontally around the mapped point. The fallback stays six blocks inside the dimension floor and logical roof. NetherFramePlacement checks the exact frame and opening before returning a shape to Immersive Portals. It skips unloaded, out-of-bounds and OPAC-claimed chunks (even your own), fluids except vanilla lava in fallback mode, block entities and blocks outside the NetherFrame terrain list. Claim lookup errors reject the affected chunk.

**Terrain impact** — The fallback can replace listed terrain and ores without drops, including player-placed copies in unclaimed areas. Only the portal plane is written. Ordinary neighbor updates still run. No landing area is excavated. Check the exit before crossing. Old partial frames remain. Set `-Darcadia.disableSurvivalNetherFallback=true` to disable terrain replacement in Survival.

**Recheck** — NetherFrameCheck covers the 59 × 50 cave, both axes, roof limits and rejection. Test a fresh frame in Survival and Creative, then repeat against claimed chunks and a container. Verify the destination frame, surrounding walls and return trip. Retire the height workaround when upstream validates the whole destination. Survival terrain placement is an independent pack rule.

### AP-PORTAL-14 · Lava in Nether openings

**0.8.39 · Host · Immersive Portals Revamped 2.10.8**

A 59 × 50 exit broke shortly after creation and left an intact rim with 83 lava blocks inside. After upstream matching and air placement, AP-PORTAL-13 now prefers a complete obsidian frame at a fallback position with only air or vanilla lava inside. New terrain placement also accepts lava blocks. Other fluids, active portal interiors and protected chunks remain excluded. No adjacent lava or landing space is cleared.

PortalLavaMixin rejects lava flowing into Immersive Portals placeholders using FlowingFluid.canHoldFluid. This affects all such placeholders, including existing portals. It leaves water and ordinary terrain unchanged. Lava can still hurt travelers immediately outside the plane.

**Recheck** — Ignite a frame with source and flowing lava at the destination. Check both faces after several fluid ticks and confirm the rim is reused on retry. Check ordinary lava flow beside it and reject partial, occupied or claimed frames. Retire the flow guard if upstream makes placeholders lava-proof.

### AP-PORTAL-15 · Chunk loading on the death screen

**0.8.40 · Host · Immersive Portals Revamped 2.10.8**

A connected player can remain on the server list after their character is removed by death. ImmPtlChunkTracking.tick still visits the list and updateForPlayer renews chunk tickets. During purge the mod removes watches for removed entities. Repeating both operations can reload hundreds of chunks around a stationary player. This also happens away from portals because the direct view uses the same system.

DeadPlayerChunkTrackingMixin skips updateForPlayer only for the KILLED removal reason. Normal purge still runs. Living AFK players, dimension transfers, other watchers and respawned players keep normal tracking. No kick, automatic respawn or forced chunk unload is involved.

**Recheck** — Record a stationary Survival player, then leave the death screen open for two minutes with another player online elsewhere. Compare chunk counts, C2ME chunk reads and young collections. Confirm another nearby player retains their view, then respawn and check ordinary loading and portal travel. Retire when upstream stops renewing tickets for removed characters.

## Retired, disabled and transferred patches

These entries describe history, not instructions to turn anything back on. Dates below refer to archive versions. The last column identifies the replacement or the check needed before reconsidering the old code.

| ID | Status and range | Change | Current handling |
|---|---|---|---|
| AP-AI-01 | **Disabled since 0.7.1** · present by 0.6.5 | [PlayMovementEnhancementMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/PlayMovementEnhancementMixin.java) varied Hobgobbler tag-game running and walking speed. | Disabled because the play patches caused errors, per the pack maintainer. Source remains unregistered. Keep off pending isolated reproduction. |
| AP-AI-02 | **Disabled since 0.7.1** · present by 0.6.5 | [PlayNavigationFixMixin](src/main/java/me/gleepowo/arcadiamechanicapatches/mixin/PlayNavigationFixMixin.java) detected stalled play goals and attempted recovery or timeout. | Same error history. Recheck Fauna's Play internals separately. Neither play patch controls portal pursuit. |
| AP-AFK-03 | **Removed in 0.8.11** · 0.8.3–0.8.10 | AfkActivationMixin changed ServerCore ActivationRange.activateEntities for idle players. | Leave activation to ServerCore. The surviving AfkSpawnMixin now handles flight. |
| AP-SPAWN-02 | **Superseded in 0.8.11** · 0.8.3–0.8.10 | Earlier AFK suppression could starve farms of natural spawns. | AP-SPAWN-01 exempts chunks with a nearby AFK player. Do not remove the current flight hook to retire the old behavior. |
| AP-ORIGIN-04 | **Removed in 0.8.15** · 0.8.13–0.8.14 | NeoOriginsSpawnMixin guarded late cancellation in WorldPowerEvents.onFinalizeSpawn. | Removed after the reported upstream fix for [NeoOrigins issue 190](https://github.com/CyberDay1/NeoOrigins/issues/190). On regression capture a fresh spawn stack trace before restoring anything. |
| AP-RIDE-03 | **Removed in 0.8.17** · 0.8.16 only | Fauna 1.4 compatibility branch used BarebackRide, BarebackRideMixin and BarebackKeepingMixin to handle throwUnsaddled and order. | Current Fauna 1.3 uses AP-RIDE-02. Do not install both implementations. |
| AP-MOVE-01 | **Moved in 0.8.26** | Handbook preview, layout, bookmarks, tooltips, JEI, Jade, slot handling and continuous lasers moved to Mental Magic Patches. | The standalone index records each feature and its earlier Arcadia version. Nature feedback was added in the standalone project. Never combine overlapping Arcadia builds through 0.8.25 with this add-on. |

## Coverage and provenance

The source inventory includes both event subscribers and mixins. The entry point wires the join movement channel and dragon form registry. The current mixin configuration is authoritative for enabled hooks. Optional integrations can still be dormant when the corresponding mod is absent. Diagnostics are listed separately from gameplay behavior.

The history was reconstructed from local JAR content and registration lists, archived sources and project documentation. “By” means the earliest surviving evidence, not a claimed first release. Changes to class bytes alone do not prove a behavior change. There is no complete pre-0.6.5 archive. The independent async research project is outside this modpack inventory. Ordinary profile settings, keybinds and shader choices are outside this code inventory.

## Maintenance

For new work add a stable ID beside the hook and here. Record affected versions, first build, side, symptom, mechanism, tests actually run, missing coverage and removal criteria. When retiring a mixin, remove its registration from src/main/resources/arcadia_mechanica_patches.mixins.json. Keep the ID and mark the last affected version. For upstream reports include a minimal reproduction, expected behavior, observed result and version matrix. Remove player names and private server details.
