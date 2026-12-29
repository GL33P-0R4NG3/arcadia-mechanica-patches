package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-AFK-02 | See PATCHES.md for scope, tests and retirement criteria.

import me.gleepowo.arcadiamechanicapatches.AfkProtection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerGameMode.class)
abstract class JoinBlockUseMixin {
    // Check after use, when vanilla and modded containers have opened their menus.
    // External menus break protection even when the block returns PASS.
    @Inject(method="useItemOn", at=@At("RETURN"))
    private void arcadia$blockAction(ServerPlayer player, Level level, ItemStack stack,
            InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> ci) {
        if (AfkProtection.isAway(player))
            AfkProtection.blockUsed(player, ci.getReturnValue());
    }
}
