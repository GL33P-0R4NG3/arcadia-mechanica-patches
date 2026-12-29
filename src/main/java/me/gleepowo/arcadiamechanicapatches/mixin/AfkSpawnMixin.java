package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-SPAWN-01 | See PATCHES.md for scope, tests and retirement criteria.

import me.gleepowo.arcadiamechanicapatches.AfkProtection;
import me.gleepowo.arcadiamechanicapatches.FlightSpawning;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NaturalSpawner.class)
abstract class AfkSpawnMixin {
    // Limit only the natural spawn pass. Keep random ticks and chunk tickets intact.
    @Inject(method="spawnForChunk", at=@At("HEAD"), cancellable=true)
    private static void arcadia$flightSpawns(ServerLevel level, LevelChunk chunk, NaturalSpawner.SpawnState state,
            boolean friendly, boolean hostile, boolean persistent, CallbackInfo ci) {
        if (!FlightSpawning.active()) return;
        var pos = chunk.getPos();
        boolean flightNearby = false;
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator()) continue;
            double dx = player.getX() - pos.getMiddleBlockX();
            double dz = player.getZ() - pos.getMiddleBlockZ();
            if (dx * dx + dz * dz >= 128 * 128) continue;
            if (AfkProtection.isAway(player) || !FlightSpawning.fast(player)) return;
            flightNearby = true;
        }
        // Sample independently so periodic category schedules cannot get stuck in phase.
        if (flightNearby && java.util.concurrent.ThreadLocalRandom.current().nextInt(4) != 0)
            ci.cancel();
    }
}
