package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-DRAGON-02 | See PATCHES.md for scope, tests and retirement criteria.

import by.dragonsurvivalteam.dragonsurvival.registry.attachments.MagicData;
import me.gleepowo.arcadiamechanicapatches.DragonForm;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MagicData.class, remap = false)
abstract class PossessorCastMixin {
    // SyncBeginCast sends the normal stop response on rejection.
    @Inject(method = "attemptCast", at = @At("HEAD"), cancellable = true)
    private void arcadia$rejectCast(Player player, int slot, CallbackInfoReturnable<Boolean> result) {
        if (DragonForm.possessing(player)) result.setReturnValue(false);
    }
}
