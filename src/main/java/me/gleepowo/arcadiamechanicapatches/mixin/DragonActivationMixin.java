package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-ORIGIN-03 | See PATCHES.md for scope, tests and retirement criteria.

import me.gleepowo.arcadiamechanicapatches.DragonForm;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.cyberday1.neoorigins.network.PowerInputHandlers", remap = false)
abstract class DragonActivationMixin {
    // NeoOrigins 3.0.2. Reject requests before consuming cooldowns on the server work queue.
    @Inject(method = "lambda$handleActivatePower$1", at = @At("HEAD"), cancellable = true)
    private static void arcadia$slot(IPayloadContext ctx, com.cyberday1.neoorigins.network.payload.ActivatePowerPayload payload, CallbackInfo ci) {
        arcadia$guard(ctx, ci);
    }

    @Inject(method = "lambda$handleActivatePowerByKey$6", at = @At("HEAD"), cancellable = true)
    private static void arcadia$key(IPayloadContext ctx, com.cyberday1.neoorigins.network.payload.ActivatePowerByKeyPayload payload, CallbackInfo ci) {
        arcadia$guard(ctx, ci);
    }

    @Inject(method = {"lambda$handleActivateClassPower$2", "lambda$handleToggleNightVision$0"}, at = @At("HEAD"), cancellable = true, require = 2)
    private static void arcadia$guard(IPayloadContext ctx, CallbackInfo ci) {
        if (ctx.player() instanceof ServerPlayer player && DragonForm.possessing(player)) ci.cancel();
    }
}
