package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-ORIGIN-01 | See PATCHES.md for scope, tests and retirement criteria.

import me.gleepowo.arcadiamechanicapatches.DragonPicker;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.resources.ResourceLocation;

import me.gleepowo.arcadiamechanicapatches.DragonFlow;
import com.cyberday1.neoorigins.screen.OriginSelectionPresenter;

@Pseudo
@Mixin(targets={"com.cyberday1.neoorigins.screen.OriginSelectionScreen",
    "com.cyberday1.neoorigins.screen.OriginGridSelectionScreen",
    "com.cyberday1.neoorigins.screen.OriginCarouselSelectionScreen"}, remap=false)
abstract class DragonSelectionMixin {
    @Shadow(remap=false) @Final private OriginSelectionPresenter presenter;
    @Shadow(remap=false) private void confirmSelection() { throw new AssertionError(); }

    @Inject(method="confirmSelection", at=@At("HEAD"), cancellable=true)
    private void arcadia$choose(CallbackInfo ci) {
        if (!DragonPicker.ROW.equals(presenter.selectedOriginId())) return;
        ci.cancel();
        if (presenter.canConfirm()) DragonFlow.open(presenter, this::confirmSelection);
    }
}
