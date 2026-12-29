package me.gleepowo.arcadiamechanicapatches.mixin;

import net.magister.liberanimalium.chassis.FaunaBase;
import me.gleepowo.arcadiamechanicapatches.PortalFooting;
import net.magister.liberanimalium.chassis.component.AttitudeComponent;
import net.magister.liberanimalium.render.PoseInterpolator;
import net.magister.liberanimalium.ride.flight.rotation.FaunaCameraState;
import net.minecraft.client.Minecraft;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// AP-PORTAL-03 | Fauna 1.3 camera spring after Immersive Portals 2.10.8 travel. See PATCHES.md.
@Pseudo
@Mixin(targets = "qouteall.imm_ptl.core.teleportation.ClientTeleportationManager", remap = false)
abstract class FaunaPortalCameraMixin {
    // At this point both interpolated mount positions are in the destination
    // coordinate system, and the portal mod has not refreshed the camera yet.
    @Inject(method = {"teleportPlayer", "forceTeleportPlayer"},
        at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lqouteall/imm_ptl/core/McHelper;adjustVehicle(Lnet/minecraft/world/entity/Entity;)V"),
        require = 0)
    private static void arcadia$resetMountedView(CallbackInfo ci) {
        if (!ModList.get().isLoaded("faunaengine")) return;
        var player = Minecraft.getInstance().player;
        if (player == null || !(player.getVehicle() instanceof FaunaBase mount)) return;
        // Fauna's own reset invalidates the old spring until the next sample.
        // In the interim its camera uses the mount's actual interpolated position.
        FaunaCameraState.resetSmoother(null, null);
        // AP-PORTAL-12 | adjustVehicle has already rebased xo/yo/zo. Let Fauna
        // recompute groundOld from them before the first destination render.
        ((FaunaGroundAccess) mount).arcadia$readGround();
        PortalFooting.reset(AttitudeComponent.of(mount));
        PoseInterpolator.forget(mount.getId());
    }
}
