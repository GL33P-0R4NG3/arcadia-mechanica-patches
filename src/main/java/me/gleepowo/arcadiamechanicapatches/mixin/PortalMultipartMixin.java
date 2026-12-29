package me.gleepowo.arcadiamechanicapatches.mixin;

import net.minecraft.world.entity.Entity;
import me.gleepowo.arcadiamechanicapatches.PortalTrace;
import me.gleepowo.arcadiamechanicapatches.PetPortalFollow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.entity.PartEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// AP-PORTAL-01 | NeoForge parts must follow the parent across Immersive Portals. See PATCHES.md.
// AP-PORTAL-05, AP-PORTAL-06, AP-PORTAL-07, AP-PORTAL-08, AP-PORTAL-09 | Shared follow, exit, debug, retry and chaser hooks. See PATCHES.md.
@Pseudo
@Mixin(targets = "qouteall.imm_ptl.core.teleportation.ServerTeleportationManager", remap = false)
abstract class PortalMultipartMixin {
    @Inject(method = "shouldEntityTeleport", at = @At("RETURN"), require = 0)
    private static void arcadia$checkResult(@Coerce Object portal, Entity mob,
                                            CallbackInfoReturnable<Boolean> result) {
        PortalTrace.check(mob, portal, result.getReturnValueZ());
    }

    @Inject(method = "startTeleportingRegularEntity", at = @At("TAIL"), require = 0)
    private void arcadia$queued(@Coerce Object portal, Entity mob, CallbackInfo ci) {
        PortalTrace.event(mob, portal, "QUEUED");
    }

    @Inject(method = "teleportRegularEntity", at = @At("HEAD"), require = 0)
    private void arcadia$execute(Entity mob, @Coerce Object portal, @Coerce Object velocity, CallbackInfo ci) {
        PortalTrace.event(mob, portal, "EXECUTE");
    }

    @Inject(method = "startCrossingsOfTickedPortals", at = @At("RETURN"), require = 0)
    private void arcadia$afterPortalScan(ServerLevel level, CallbackInfo ci) {
        PetPortalFollow.checkMissed(level.getServer(), level, this);
    }

    // If a level tick was dispatched to a worker, wait for the server tick barrier.
    @Inject(method = "tick", at = @At("HEAD"), require = 0)
    private void arcadia$beforeQueueReset(MinecraftServer server, CallbackInfo ci) {
        PetPortalFollow.checkMissed(server, null, this);
    }

    // IPR calls this once after validating the crossing, before transferring the player.
    @Inject(method = "notifyChasersForPlayer", at = @At("HEAD"), require = 0)
    private static void arcadia$guidePets(net.minecraft.server.level.ServerPlayer owner,
                                           @Coerce Object portal, CallbackInfo ci) {
        me.gleepowo.arcadiamechanicapatches.PetPortalFollow.begin(owner, portal);
    }

    // IPR selected only mobs targeting this player and just cleared their target.
    // Replace its competing steering task only when we can handle the crossing.
    @Inject(method = "notifyChaser", at = @At("HEAD"), cancellable = true, require = 0)
    private static void arcadia$guideChaser(net.minecraft.server.level.ServerPlayer player,
            @Coerce Object portal, net.minecraft.world.entity.Mob mob, CallbackInfo ci) {
        if (PetPortalFollow.beginChase(player, portal, mob)) ci.cancel();
    }

    // IPR replaces the entity argument with the destination instance on success.
    // TAIL is the final successful return, not the early validation failures.
    @Inject(method = "teleportRegularEntity", at = @At("TAIL"), require = 0)
    private void arcadia$clearExit(Entity arrived, @Coerce Object portal,
                                    @Coerce Object velocity, CallbackInfo ci) {
        PortalTrace.event(arrived, portal, "ARRIVED");
        me.gleepowo.arcadiamechanicapatches.PetPortalExit.begin(arrived, portal);
    }

    // NeoForge parts use their parent's EntityType. Recreating a part in the destination
    // would construct another whole mob. Only the parent owns a crossing.
    @Inject(method = "shouldEntityTeleport", at = @At("HEAD"), cancellable = true)
    private static void arcadia$skipPortalPart(@Coerce Object portal, Entity entity,
                                                  CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof PartEntity<?> || PetPortalFollow.backingOut(entity, portal)) {
            cir.setReturnValue(false);
        }
    }

    // Also cover callers that submit a crossing directly without the candidate filter.
    @Inject(method = "startTeleportingRegularEntity", at = @At("HEAD"), cancellable = true)
    private void arcadia$skipPartTransfer(@Coerce Object portal, Entity entity, CallbackInfo ci) {
        PetPortalFollow.attempted(entity, portal);
        PortalTrace.event(entity, portal, "ATTEMPT");
        if (entity instanceof PartEntity<?>) {
            ci.cancel();
        }
    }
}
