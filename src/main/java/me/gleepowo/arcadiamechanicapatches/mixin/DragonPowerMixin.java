package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-ORIGIN-03 | See PATCHES.md for scope, tests and retirement criteria.

import com.cyberday1.neoorigins.attachment.OriginAttachments;
import com.cyberday1.neoorigins.data.OriginDataManager;
import me.gleepowo.arcadiamechanicapatches.DragonForm;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.cyberday1.neoorigins.api.power.PowerHolder", remap = false)
abstract class DragonPowerMixin {
    @Shadow public abstract ResourceLocation id();

    // Let NeoOrigins dispatch onTickBlocked and restore naturally. Do not revoke grants or edit saved data.
    @Inject(method = "isConditionSatisfied", at = @At("HEAD"), cancellable = true)
    private void arcadia$pauseOrigin(ServerPlayer player, CallbackInfoReturnable<Boolean> result) {
        if (player == null || !DragonForm.possessing(player)) return;
        var data = player.getData(OriginAttachments.originData());
        for (var originId : data.getOrigins().values()) {
            var origin = OriginDataManager.INSTANCE.getOrigin(originId);
            if (origin != null && origin.powersForTier(data.getEvolutionTier()).contains(id())) {
                result.setReturnValue(false);
                return;
            }
        }
    }
}
