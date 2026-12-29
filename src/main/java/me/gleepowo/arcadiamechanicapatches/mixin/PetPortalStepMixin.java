package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-PORTAL-05 | See PATCHES.md for scope, tests and retirement criteria.

import java.util.function.BooleanSupplier;
import me.gleepowo.arcadiamechanicapatches.PetPortalStep;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Mob.class, remap = false)
abstract class PetPortalStepMixin implements PetPortalStep {
    // Transient, never copied to the destination entity. Run on the pet's own tick.
    @Unique private BooleanSupplier arcadia$portalStep;

    @Override public void arcadia$setPortalStep(BooleanSupplier step) {
        arcadia$portalStep = step;
    }

    @Inject(method = "serverAiStep", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/Mob;customServerAiStep()V", shift = At.Shift.AFTER))
    private void arcadia$afterPetAI(CallbackInfo ci) {
        if (arcadia$portalStep != null && !arcadia$portalStep.getAsBoolean()) {
            arcadia$portalStep = null;
        }
    }
}
