package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-ORIGIN-01 | See PATCHES.md for scope, tests and retirement criteria.

import me.gleepowo.arcadiamechanicapatches.DragonPicker;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.resources.ResourceLocation;

import me.gleepowo.arcadiamechanicapatches.DragonFlow;
import net.minecraft.client.gui.screens.Screen;
import by.dragonsurvivalteam.dragonsurvival.common.codecs.UnlockableBehavior;
import by.dragonsurvivalteam.dragonsurvival.config.ServerConfig;
import java.util.List;
import java.util.stream.Stream;

@Pseudo
@Mixin(targets="by.dragonsurvivalteam.dragonsurvival.client.gui.screens.DragonAltarScreen", remap=false)
abstract class DragonAltarMixin {
    @Redirect(method="init", at=@At(value="FIELD", target="Lby/dragonsurvivalteam/dragonsurvival/config/ServerConfig;noHumansAllowed:Ljava/lang/Boolean;"))
    private Boolean arcadia$dragonsOnly() {
        return DragonFlow.bindAltar((Screen)(Object)this) ? Boolean.TRUE : ServerConfig.noHumansAllowed;
    }

    @Redirect(method="init", at=@At(value="INVOKE", target="Ljava/util/List;stream()Ljava/util/stream/Stream;", ordinal=0))
    private Stream<UnlockableBehavior.SpeciesEntry> arcadia$available(List<UnlockableBehavior.SpeciesEntry> entries) {
        if (!DragonFlow.bindAltar((Screen)(Object)this)) return entries.stream();
        return entries.stream().filter(entry -> DragonFlow.allowed(entry.species().unwrapKey().orElseThrow().location()));
    }
}
