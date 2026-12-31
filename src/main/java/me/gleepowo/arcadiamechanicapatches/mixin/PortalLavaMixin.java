package me.gleepowo.arcadiamechanicapatches.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.LavaFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import qouteall.imm_ptl.core.portal.PortalPlaceholderBlock;

// AP-PORTAL-14 | Vanilla excludes its own portal blocks from flow. Apply the same
// rule to lava approaching an Immersive Portals placeholder, including side flow.
@Mixin(FlowingFluid.class)
abstract class PortalLavaMixin {
    @Inject(method = "canHoldFluid", at = @At("HEAD"), cancellable = true, remap = false)
    private void arcadia$keepPortalDry(BlockGetter level, BlockPos pos, BlockState state,
            Fluid fluid, CallbackInfoReturnable<Boolean> result) {
        if (fluid instanceof LavaFluid && state.getBlock() instanceof PortalPlaceholderBlock) {
            result.setReturnValue(false);
        }
    }
}
