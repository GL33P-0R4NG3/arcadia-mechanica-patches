package me.gleepowo.arcadiamechanicapatches.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import me.gleepowo.arcadiamechanicapatches.MultipartPortalView;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import qouteall.imm_ptl.core.McHelper;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import qouteall.imm_ptl.core.portal.Portal;
import qouteall.imm_ptl.core.render.FrontClipping;
import qouteall.imm_ptl.core.render.context_management.PortalRendering;

// AP-PORTAL-02, AP-PORTAL-13 | Immersive Portals 2.10.8 and Iris projection. See PATCHES.md.
@Pseudo
@Mixin(targets = "qouteall.imm_ptl.core.render.CrossPortalEntityRenderer", remap = false)
abstract class MultipartPortalRenderMixin {
    @Shadow private static boolean isCrossPortalRenderingEnabled() { throw new AssertionError(); }
    @Shadow private static void renderProjectedEntity(Entity entity, Portal portal, PoseStack stack) {
        throw new AssertionError();
    }
    @Shadow public static boolean isRenderingEntityProjection;
    @Unique private static Entity arcadia$clippedParent;

    @Inject(method = "onEntityTickClient", at = @At("TAIL"))
    private static void arcadia$track(Entity entity, CallbackInfo ci) {
        MultipartPortalView.tick(entity, isCrossPortalRenderingEnabled());
    }

    @Inject(method = "cleanUp", at = @At("HEAD"))
    private static void arcadia$reset(CallbackInfo ci) {
        MultipartPortalView.CONTACTS.clear();
        arcadia$clippedParent = null;
    }

    @Inject(method = "beforeRenderingEntity", at = @At("RETURN"))
    private static void arcadia$clipParent(Entity entity, PoseStack stack, CallbackInfo ci) {
        if (MultipartPortalView.CONTACTS.isEmpty() || arcadia$clippedParent != null
            || isRenderingEntityProjection || PortalRendering.isRendering()) return;
        Portal portal = MultipartPortalView.contact(entity);
        if (portal == null || !MultipartPortalView.enabled()) return;
        Minecraft.getInstance().renderBuffers().bufferSource().endBatch();
        FrontClipping.setupOuterClipping(stack, portal);
        arcadia$clippedParent = entity;
    }

    @Inject(method = "afterRenderingEntity", at = @At("HEAD"))
    private static void arcadia$restoreClip(Entity entity, CallbackInfo ci) {
        if (entity != arcadia$clippedParent) return;
        try {
            Minecraft.getInstance().renderBuffers().bufferSource().endBatch();
        } finally {
            arcadia$clippedParent = null;
            FrontClipping.disableClipping();
        }
    }

    @Redirect(method = "renderEntity", at = @At(value = "INVOKE",
        target = "Lqouteall/imm_ptl/core/McHelper;getBoundingBoxWithMovedPosition(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/AABB;"),
        require = 0)
    private static AABB arcadia$projectParts(Entity parent, Vec3 position,
                                              Entity rendering, Portal portal, PoseStack stack) {
        AABB original = McHelper.getBoundingBoxWithMovedPosition(parent, position);
        return parent == rendering ? MultipartPortalView.projectionBounds(parent, portal, original) : original;
    }

    // RETURN includes the early Iris return. Use the portal mod's own projection
    // transform, interpolation and reverse-portal checks for both contact types.
    @Inject(method = "onEndRenderingEntitiesAndBlockEntities", at = @At("RETURN"))
    private static void arcadia$drawFarHalf(PoseStack stack, CallbackInfo ci) {
        if (MultipartPortalView.CONTACTS.isEmpty() || isRenderingEntityProjection
            || !MultipartPortalView.enabled()) return;
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        for (Entity parent : MultipartPortalView.CONTACTS.keySet()) {
            Portal portal = MultipartPortalView.contact(parent);
            if (portal == null || portal.getDestDim() != level.dimension()) continue;
            try {
                renderProjectedEntity(parent, portal, stack);
            } finally {
                if (!PortalRendering.isRendering()) FrontClipping.disableClipping();
            }
        }
    }
}
