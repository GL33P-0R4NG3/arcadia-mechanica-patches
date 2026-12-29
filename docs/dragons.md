# Dragon setup and playtesting

## Dragon origin picker

The client merges the three standard Dragon Survival choices into a single
Dragon row. The synthetic row exists only in the picker. The server and
Arcadia Origins Rebalance must keep the original cave_dragon, forest_dragon
and sea_dragon entries on the origin layer, excluded from random selection.
Final confirmation runs the native Dragon Survival sync before the regular
NeoOrigins choice. Ordinary altar and editor use outside the picker stays
independent. Existing players are not reset.

The current build targets NeoOrigins 3.0.3 and Dragon Survival 2.0.78 for NeoForge 1.21.1.
Install the patch on each client that should display the merged picker.
On the world host set start_with_dragon_choice and allow_dragon_choice_from_inventory
to false in config/dragonsurvival-server.toml. Leave NeoOrigins dragon_species_screens
at DEFER. For troubleshooting use -Darcadia.disableDragonPicker=true on the client
to restore the three original rows. Recheck hooks on either mod update.

Test in a disposable world. Confirm that there is one Dragon row and Random
cannot pick it. Cancel at the altar, then cancel from the appearance editor.
Both should restore the origin picker. Select each species on a fresh player,
customize its skin and confirm. Check the real origin ID and server species,
then reconnect and check growth and appearance. Verify normal non-dragon
selection and altar use after leaving the picker.


## Origin protection

Install on the world host (integrated or dedicated server) for gameplay protection.
The server starts a session when NeoOrigins opens its selection screen. Moving
through the Dragon Survival altar and editor keeps the session alive without
using any of the post-selection time. Standalone cosmetic edits do not start a
session. Cancellation does not grant grace. Logging out clears the session.

After a confirmed selection, mob targeting and player damage are blocked for
6,000 gameplay ticks. NeoOrigins retains its own 100-tick first-pick damage
protection. Fall damage, lava, existing projectiles from mobs and hazards are
still dangerous after that. Attacking a player or mob, landing an arrow on one,
or dealing attributed damage ends the extended grace. Ordinary mining, clicks
in air, item frames and armor stands do not. Custom mod AI that bypasses vanilla
target selection and NeoForge events may still approach.

NeoOrigins uses synthetic network handler names. Check the handler
targets in OriginProtectionMixin before upgrading. In an isolated world, test
target acquisition and damage at the picker, altar and editor, after 1, 6 and
300 seconds, and after attacking. Verify cancellation and logout as well.

## Dragon riders

The server protects passengers on Book of Dragons mounts (including wild bucking challenges)
and Dragon Survival player mounts against incoming damage, including PvP. Dismounting ends
the protection immediately. The mount and the player controlling a possessed dragon receive
no extra protection. Attacking still ends the separate origin selection grace period.

## Bareback riding

With an empty hand, right-click your own tamed Book of Dragons mount while standing.
The unsaddled dragon chooses its own movement until dismount. The patch returns FREE
while riding bareback to avoid following the passenger. Add a saddle to steer. Wild rodeos and
Playable Dragons possession are excluded. Both client and server need this patch.
