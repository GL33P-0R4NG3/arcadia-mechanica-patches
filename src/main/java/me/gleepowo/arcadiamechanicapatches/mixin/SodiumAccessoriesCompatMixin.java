package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-CLIENT-03 | See PATCHES.md for scope, tests and retirement criteria.

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(
        targets = "io.wispforest.accessories.client.MPOATVConstructingVertexConsumer",
        remap = false
)
public abstract class SodiumAccessoriesCompatMixin {

    @Unique
    public boolean sodium$canUseIntrinsics() {
        return false;
    }
}
