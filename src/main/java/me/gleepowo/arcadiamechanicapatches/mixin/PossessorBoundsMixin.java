package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-DRAGON-02 | See PATCHES.md for scope, tests and retirement criteria.

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.gleepowo.arcadiamechanicapatches.DragonForm;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
abstract class PossessorBoundsMixin {
    @Unique private boolean arcadia$compactController;

    // PD still needs the rider's seat coordinates, eye height and reach for aim.
    // Only collapse the physical box. A nonzero anchor avoids degenerate AABBs.
    @Inject(method = "makeBoundingBox", at = @At("HEAD"), cancellable = true)
    private void arcadia$controllerBox(CallbackInfoReturnable<AABB> result) {
        if (!((Object) this instanceof Player player)) return;
        arcadia$compactController = DragonForm.possessing(player);
        if (arcadia$compactController) {
            double x = player.getX(), y = player.getY(), z = player.getZ();
            result.setReturnValue(new AABB(x - 0.01, y, z - 0.01, x + 0.01, y + 0.02, z + 0.01));
        }
    }

    // Restore the actual pose before dismount placement, including client dismounts.
    @Inject(method = "removeVehicle", at = @At("RETURN"))
    private void arcadia$restoreController(CallbackInfo ci) {
        if (arcadia$compactController && (Object) this instanceof Player player && !player.isPassenger()) {
            arcadia$compactController = false;
            player.setBoundingBox(player.getDimensions(player.getPose()).makeBoundingBox(player.position()));
        }
    }
}
