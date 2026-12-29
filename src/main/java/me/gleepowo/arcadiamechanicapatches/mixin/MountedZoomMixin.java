package me.gleepowo.arcadiamechanicapatches.mixin;

import me.gleepowo.arcadiamechanicapatches.MountedPortalView;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// AP-PORTAL-11 | Never change ordinary F5 or mount zoom outside IP's scratch probe.
@Mixin(Camera.class)
abstract class MountedZoomMixin {
    // Vanilla writes shorter distances back into its argument while testing corners.
    @Unique private float arcadia$requestedZoom;

    @Inject(method = "getMaxZoom(F)F", at = @At("HEAD"))
    private void arcadia$rememberZoom(float requested, CallbackInfoReturnable<Float> result) {
        arcadia$requestedZoom = requested;
    }

    @Inject(method = "getMaxZoom(F)F", at = @At("RETURN"), cancellable = true)
    private void arcadia$zoom(float remaining, CallbackInfoReturnable<Float> result) {
        if ((Object) this == MountedPortalView.probe
            && MountedPortalView.crosses((Camera) (Object) this, arcadia$requestedZoom, result.getReturnValueF())) {
            result.setReturnValue(arcadia$requestedZoom);
        }
    }
}
