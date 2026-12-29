package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-ORIGIN-01 | See PATCHES.md for scope, tests and retirement criteria.

import me.gleepowo.arcadiamechanicapatches.DragonPicker;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.resources.ResourceLocation;

import com.cyberday1.neoorigins.api.origin.Origin;

@Pseudo
@Mixin(targets="com.cyberday1.neoorigins.data.OriginDataManager", remap=false)
abstract class DragonDisplayMixin {
    @Inject(method="getOrigin", at=@At("HEAD"), cancellable=true)
    private void arcadia$display(ResourceLocation id, CallbackInfoReturnable<Origin> ci) {
        if (DragonPicker.ROW.equals(id)) ci.setReturnValue(DragonPicker.display());
    }
}
