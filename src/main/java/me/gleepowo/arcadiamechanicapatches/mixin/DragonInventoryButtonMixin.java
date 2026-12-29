package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-CLIENT-02 | See PATCHES.md for scope, tests and retirement criteria.

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Pseudo
@Mixin(targets = "by.dragonsurvivalteam.dragonsurvival.client.gui.screens.InventoryScreenHandler", remap = false)
abstract class DragonInventoryButtonMixin {
    // Only the vanilla inventory repositioning hook. Leave the altar and creative inventory alone.
    @ModifyConstant(method = "moveButtonsIfCraftingTabIsOpened", constant = @Constant(intValue = 128))
    private static int arcadia$dragonButtonX(int original) {
        return original + 20;
    }
}
