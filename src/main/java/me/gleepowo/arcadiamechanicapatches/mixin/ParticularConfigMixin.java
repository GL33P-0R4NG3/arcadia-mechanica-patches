package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-CLIENT-04 | See PATCHES.md for scope, tests and retirement criteria.

import net.neoforged.neoforge.common.ModConfigSpec;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets="com.leclowndu93150.particular.ParticularConfig", remap=false)
abstract class ParticularConfigMixin {
    @Shadow @Final public static ModConfigSpec COMMON_SPEC;

    // Menu music can reach Particular before NeoForge attaches its common config.
    @Inject(method="screenShake()Z", at=@At("HEAD"), cancellable=true)
    private static void arcadia$waitForConfig(CallbackInfoReturnable<Boolean> ci) {
        if (COMMON_SPEC == null || !COMMON_SPEC.isLoaded()) ci.setReturnValue(false);
    }
}
