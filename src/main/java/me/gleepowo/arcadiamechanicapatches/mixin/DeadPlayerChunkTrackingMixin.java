package me.gleepowo.arcadiamechanicapatches.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// AP-PORTAL-15 | Immersive Portals Revamped 2.10.8. Dead connections stay on
// PlayerList after tickDeath removes their entity. Purge drops its watches, so
// updating that same entity again just schedules another load/unload cycle.
@Pseudo
@Mixin(targets = "qouteall.imm_ptl.core.chunk_loading.ImmPtlChunkTracking", remap = false)
abstract class DeadPlayerChunkTrackingMixin {
    @Inject(method = "updateForPlayer(Lnet/minecraft/server/level/ServerPlayer;)V",
            at = @At("HEAD"), cancellable = true)
    private static void arcadia$skipRemovedBody(ServerPlayer player, CallbackInfo callback) {
        // Keep the death animation, dimension transfers and the new respawn entity intact.
        // Leave cleanup to IP so other watchers and global loaders keep their tickets.
        if (player.getRemovalReason() == Entity.RemovalReason.KILLED) {
            callback.cancel();
        }
    }
}
