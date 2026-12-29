package me.gleepowo.arcadiamechanicapatches.mixin;

import me.gleepowo.arcadiamechanicapatches.AetherConversion;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import qouteall.imm_ptl.core.portal.custom_portal_gen.CustomPortalGeneration;

// AP-PORTAL-04 | Immersive Portals 2.10.8 conventional Aether travel filter. See PATCHES.md.
@Pseudo
@Mixin(targets = "qouteall.imm_ptl.core.portal.custom_portal_gen.form.ConvertConventionalPortalForm", remap = false)
abstract class AetherConversionMixin {
    // Conventional travel dispatch checks the departure dimension but can try
    // the Aether converter for trips to other worlds. Return its usual no-match
    // result before it logs an error. Leave all actual conversion checks intact.
    @Inject(method = "perform", at = @At("HEAD"), cancellable = true, require = 0)
    private void arcadia$skipUnrelatedTrip(CustomPortalGeneration rule, ServerLevel source,
            BlockPos pos, ServerLevel expected, Entity trigger, CallbackInfoReturnable<Boolean> result) {
        if (!(trigger instanceof ServerPlayer player) || rule == null || rule.identifier == null
                || source == null || expected == null || player.level() == expected
                || player.getServer() != source.getServer() || source.getServer() != expected.getServer()) return;
        if (AetherConversion.unrelated(rule.identifier.toString(), source.dimension().location().toString(),
                expected.dimension().location().toString(), player.level().dimension().location().toString())) {
            result.setReturnValue(false);
        }
    }
}
