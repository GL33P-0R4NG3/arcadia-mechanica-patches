package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-ORIGIN-02, AP-AFK-01 | See PATCHES.md for scope, tests and retirement criteria.

import me.gleepowo.arcadiamechanicapatches.OriginProtection;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
abstract class ProtectedPlayerMixin {
    @Inject(method="canBeSeenAsEnemy", at=@At("HEAD"), cancellable=true)
    private void arcadia$skipHostileSearch(CallbackInfoReturnable<Boolean> ci) {
        if ((Object)this instanceof ServerPlayer player && OriginProtection.active(player)) ci.setReturnValue(false);
    }
}
