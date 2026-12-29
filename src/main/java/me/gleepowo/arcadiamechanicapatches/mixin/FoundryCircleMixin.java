package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-FOUNDRY-01 | See PATCHES.md for scope, tests and retirement criteria.

import com.luoyanyuchen.mentalmagic.inscription.InscriptionCircleBlock;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets="modernmods.modernfoundry.tools.logic.InteractionHandler", remap=false)
abstract class FoundryCircleMixin {
    // Foundry calls useWithoutItem and consumes the click before Mental Magic's
    // useItemOn can retrieve an offering. Return only from the armor listener.
    // NeoForge still decides whether the original block interaction is allowed.
    @Inject(method="chestplateInteractWithBlock", at=@At("HEAD"), cancellable=true)
    private static void arcadia$leaveCircleClick(PlayerInteractEvent.RightClickBlock event, CallbackInfo ci) {
        if (!event.isCanceled() && event.getItemStack().isEmpty()
                && arcadia$isOfferingCircle(event.getLevel().getBlockState(event.getPos()).getBlock())) {
            ci.cancel();
        }
    }

    @Unique
    private static boolean arcadia$isOfferingCircle(Block block) {
        // Enchanting and infusion circles subclass the same block.
        return block.getClass() == InscriptionCircleBlock.class;
    }
}
