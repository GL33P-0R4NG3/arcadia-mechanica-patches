package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-ORIGIN-02 | See PATCHES.md for scope, tests and retirement criteria.

import me.gleepowo.arcadiamechanicapatches.OriginProtection;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.cyberday1.neoorigins.network.payload.ChooseOriginPayload;
import java.util.List;

@Pseudo
@Mixin(targets="com.cyberday1.neoorigins.network.OriginPicker", remap=false)
abstract class OriginProtectionMixin {
    @Inject(method="openSelectionScreen(Lnet/minecraft/server/level/ServerPlayer;ZZLjava/util/List;)V", at=@At("HEAD"))
    private static void arcadia$opened(ServerPlayer player, boolean orb, boolean force, List<?> layers, CallbackInfo ci) {
        OriginProtection.begin(player);
    }

    // NeoOrigins marks all layers filled only after validating the submitted origin.
    // Match the full signature because 3.0.3 reuses the 3.0.2 handler name for a predicate.
    @Inject(method={
        "lambda$handleChooseOrigin$4(Lnet/neoforged/neoforge/network/handling/IPayloadContext;Lcom/cyberday1/neoorigins/network/payload/ChooseOriginPayload;)V",
        "lambda$handleChooseOrigin$6(Lnet/neoforged/neoforge/network/handling/IPayloadContext;Lcom/cyberday1/neoorigins/network/payload/ChooseOriginPayload;)V"
    }, at=@At(value="INVOKE",
        target="Lcom/cyberday1/neoorigins/attachment/PlayerOriginData;setHadAllOrigins(Z)V", shift=At.Shift.AFTER))
    private static void arcadia$selected(IPayloadContext ctx, ChooseOriginPayload choice, CallbackInfo ci) {
        if (ctx.player() instanceof ServerPlayer player) OriginProtection.finish(player, true);
    }

    @Inject(method={"lambda$handlePickerAbandoned$1","lambda$handleCancelOrb$0"}, at=@At("RETURN"))
    private static void arcadia$cancelled(IPayloadContext ctx, CallbackInfo ci) {
        if (ctx.player() instanceof ServerPlayer player) OriginProtection.finish(player, false);
    }
}
