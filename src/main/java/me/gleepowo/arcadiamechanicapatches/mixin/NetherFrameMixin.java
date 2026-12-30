package me.gleepowo.arcadiamechanicapatches.mixin;

import me.gleepowo.arcadiamechanicapatches.NetherFramePlacement;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import qouteall.imm_ptl.core.portal.custom_portal_gen.PortalGenInfo;
import qouteall.imm_ptl.core.portal.nether_portal.BlockPortalShape;
import qouteall.imm_ptl.peripheral.portal_generation.DiligentNetherPortalForm;

// AP-PORTAL-13 | Only new adaptive Nether exits. Existing links and custom dimensions stay upstream.
@Pseudo
@Mixin(targets = "qouteall.imm_ptl.core.portal.custom_portal_gen.form.NetherPortalLikeForm", remap = false)
abstract class NetherFrameMixin {
    @Inject(method = "getNewPortalPlacement", at = @At("HEAD"), cancellable = true)
    private void arcadia$checkNetherFrame(ServerLevel destination, BlockPos mapped, ServerLevel source,
            BlockPortalShape shape, Entity trigger, CallbackInfoReturnable<PortalGenInfo> result) {
        if (!((Object) this instanceof DiligentNetherPortalForm) || source.dimension() != Level.OVERWORLD
                || destination.dimension() != Level.NETHER || !(trigger instanceof ServerPlayer player)) return;
        result.setReturnValue(NetherFramePlacement.choose(destination, mapped, source, shape, player));
    }
}
