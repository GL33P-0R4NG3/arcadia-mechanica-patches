package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-ORIGIN-01 | See PATCHES.md for scope, tests and retirement criteria.

import me.gleepowo.arcadiamechanicapatches.DragonPicker;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.resources.ResourceLocation;

import me.gleepowo.arcadiamechanicapatches.DragonFlow;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import by.dragonsurvivalteam.dragonsurvival.registry.dragon.DragonSpecies;

@Pseudo
@Mixin(targets="by.dragonsurvivalteam.dragonsurvival.client.gui.screens.dragon_editor.DragonEditorScreen", remap=false)
abstract class DragonEditorMixin {
    @Shadow public Holder<DragonSpecies> species;
    @Unique private ResourceLocation arcadia$choice;

    @Inject(method="confirm", at=@At("HEAD"), cancellable=true)
    private void arcadia$validate(CallbackInfo ci) {
        if (!DragonFlow.editing((Screen)(Object)this)) return;
        ResourceLocation id = species == null ? null : species.unwrapKey().orElseThrow().location();
        if (!DragonFlow.allowed(id)) {
            ci.cancel();
            return;
        }
        arcadia$choice = id;
    }

    @Inject(method="confirm", at=@At("RETURN"))
    private void arcadia$finish(CallbackInfo ci) {
        if (arcadia$choice == null) return;
        ResourceLocation choice = arcadia$choice;
        arcadia$choice = null;
        DragonFlow.finish((Screen)(Object)this, choice);
    }
}
