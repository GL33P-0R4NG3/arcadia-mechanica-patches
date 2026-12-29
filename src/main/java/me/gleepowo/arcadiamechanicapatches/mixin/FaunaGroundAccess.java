package me.gleepowo.arcadiamechanicapatches.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

// AP-PORTAL-12 | Fauna 1.3 owns the previous footing position. See PATCHES.md.
@Pseudo
@Mixin(targets = "net.magister.liberanimalium.chassis.FaunaBase", remap = false)
public interface FaunaGroundAccess {
    @Invoker("readGround") void arcadia$readGround();
}
