package me.gleepowo.arcadiamechanicapatches.mixin;

import me.gleepowo.arcadiamechanicapatches.MountedPortalView;
import net.magister.liberanimalium.chassis.FaunaBase;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import qouteall.imm_ptl.core.portal.Portal;

// AP-PORTAL-11 | Keep Fauna's measured camera endpoint. See PATCHES.md.
@Pseudo
@Mixin(targets = "qouteall.imm_ptl.core.render.CrossPortalViewRendering", remap = false)
abstract class MountedPortalViewMixin {
    @Shadow private static Vec3 probePos;
    @Shadow private static Vec3 mainCameraModOffset;

    @Redirect(method = "renderCrossPortalView", require = 0, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/Camera;setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V"))
    private static void arcadia$probe(Camera camera, BlockGetter level, Entity viewer,
                                       boolean third, boolean front, float partial) {
        Camera previous = MountedPortalView.probe;
        try {
            MountedPortalView.probe = third && viewer != null && viewer == Minecraft.getInstance().player
                && ModList.get().isLoaded("faunaengine") && viewer.getVehicle() instanceof FaunaBase ? camera : null;
            camera.setup(level, viewer, third, front, partial);
        } finally {
            MountedPortalView.probe = previous;
        }
    }

    @Inject(method = "getThirdPersonCameraPos", at = @At("HEAD"), cancellable = true, require = 0)
    private static void arcadia$cameraDistance(Vec3 vanilla, Portal portal, Vec3 crossing,
                                                CallbackInfoReturnable<Vec3> result) {
        var client = Minecraft.getInstance();
        if (probePos == null || client.player == null || client.getCameraEntity() != client.player
            || !ModList.get().isLoaded("faunaengine") || !(client.player.getVehicle() instanceof FaunaBase)) return;
        // IP normally rebuilds a four-block arm from the player's eyes. The probe
        // already includes Fauna's roll, saddle height, zoom and cinematic lag.
        Vec3 endpoint = probePos.add(mainCameraModOffset);
        if (portal.getDistanceToPlane(endpoint) >= 0) return;
        Vec3 projected = MountedPortalView.destination(portal, crossing, endpoint);
        if (projected != null) result.setReturnValue(projected);
    }
}
