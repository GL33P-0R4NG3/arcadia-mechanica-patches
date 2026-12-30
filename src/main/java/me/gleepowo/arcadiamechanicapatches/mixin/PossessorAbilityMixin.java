package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-DRAGON-02 | See PATCHES.md for scope, tests and retirement criteria.

import by.dragonsurvivalteam.dragonsurvival.registry.dragon.ability.DragonAbilityInstance;
import me.gleepowo.arcadiamechanicapatches.DragonForm;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DragonAbilityInstance.class, remap = false)
abstract class PossessorAbilityMixin {
    // Reuse DS's automatic disable, stop, sync and recovery path. Keep cooldowns ticking.
    @Inject(method = "cannotReserve", at = @At("HEAD"), cancellable = true)
    private void arcadia$pauseAbility(Player player, CallbackInfoReturnable<Boolean> result) {
        if (DragonForm.possessing(player)) result.setReturnValue(true);
    }
}
