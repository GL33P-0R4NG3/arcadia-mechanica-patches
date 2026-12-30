package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-DRAGON-02 | See PATCHES.md for scope, tests and retirement criteria.

import net.minecraft.world.entity.LivingEntity;
import me.gleepowo.arcadiamechanicapatches.DragonForm;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class PossessorTargetMixin {
    // Vanilla projectile selection also checks isPickable. Keep the actual dragon targetable.
    @Inject(method = {"isPickable", "isPushable"}, at = @At("HEAD"), cancellable = true)
    private void arcadia$skipController(CallbackInfoReturnable<Boolean> result) {
        if ((Object) this instanceof Player player && DragonForm.possessing(player)) {
            result.setReturnValue(false);
        }
    }
}
