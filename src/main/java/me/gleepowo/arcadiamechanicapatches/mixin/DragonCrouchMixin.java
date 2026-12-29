package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-DRAGON-01 | See PATCHES.md for scope, tests and retirement criteria.

import by.dragonsurvivalteam.dragonsurvival.common.capability.DragonStateHandler;
import by.dragonsurvivalteam.dragonsurvival.common.handlers.DragonSizeHandler;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DragonSizeHandler.class, remap = false)
abstract class DragonCrouchMixin {
    // Shared by the camera, the fit check and the actual collision box. Preserve lower body poses.
    @Inject(method = "applyPose", at = @At("HEAD"), cancellable = true)
    private static void arcadia$fold(double height, Pose pose, double ratio,
                                     CallbackInfoReturnable<Double> result) {
        if (pose == Pose.CROUCHING && ratio > 0.625) result.setReturnValue(height * 0.625);
    }

    // An open door leaves 13/16 block. Tuck the shoulders by up to 10% without
    // shrinking small dragons or imposing an absolute size cap on Ancients.
    @Inject(method = "calculateDimensions", at = @At("RETURN"), cancellable = true)
    private static void arcadia$tuck(DragonStateHandler dragon, Player player, Pose pose,
                                      CallbackInfoReturnable<EntityDimensions> result) {
        if (pose != Pose.CROUCHING) return;
        EntityDimensions box = result.getReturnValue();
        if (box.width() > 0.78F) {
            result.setReturnValue(box.scale(Math.max(0.90F, 0.78F / box.width()), 1.0F));
        }
    }
}
