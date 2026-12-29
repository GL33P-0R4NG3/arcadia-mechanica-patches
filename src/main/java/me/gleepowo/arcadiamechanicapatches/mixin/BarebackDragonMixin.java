package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-RIDE-02 | See PATCHES.md for scope, tests and retirement criteria.

import net.magister.bookofdragons.entity.base.dragon.DragonBase;
import net.magister.liberanimalium.chassis.FaunaBase;
import net.magister.liberanimalium.fauna.api.Order;
import net.minecraft.world.entity.player.Player;
import me.gleepowo.arcadiamechanicapatches.DragonSupport;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FaunaBase.class, remap = false)
abstract class BarebackDragonMixin {
    @Unique
    private static boolean arcadia$eligible(FaunaBase mount, Player player) {
        return mount instanceof DragonBase && !DragonSupport.possessed(mount)
            && mount.isTame() && mount.isOwnedBy(player) && !mount.refusesTack();
    }

    // Only relax the two mount checks (server and client). Steering, jumps and
    // rider packets still see the real equipment. Wild rodeos use their own branch.
    @Redirect(method = "canBeMountedBy", require = 2, at = @At(value = "INVOKE",
        target = "Lnet/magister/liberanimalium/chassis/FaunaBase;isSaddled()Z"))
    private boolean arcadia$allowOwner(FaunaBase mount, Player player) {
        return mount.isSaddled() || arcadia$eligible(mount, player);
    }

    @Unique
    private boolean arcadia$bareback() {
        FaunaBase mount = (FaunaBase) (Object) this;
        return mount.getFirstPassenger() instanceof Player rider
            && !mount.isSaddled() && arcadia$eligible(mount, rider);
    }

    // Fauna Engine interprets a nonpositive limit as no automatic ejection.
    @Inject(method = "unsaddledRideTicks", at = @At("HEAD"), cancellable = true)
    private void arcadia$keepPassenger(CallbackInfoReturnable<Integer> cir) {
        if (arcadia$bareback()) cir.setReturnValue(0);
    }

    // FOLLOW would make the dragon follow its own passenger.
    @Inject(method = "order", at = @At("HEAD"), cancellable = true)
    private void arcadia$wander(CallbackInfoReturnable<Order> cir) {
        if (arcadia$bareback()) cir.setReturnValue(Order.FREE);
    }
}
