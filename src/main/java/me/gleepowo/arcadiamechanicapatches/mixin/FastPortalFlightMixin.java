package me.gleepowo.arcadiamechanicapatches.mixin;

import me.gleepowo.arcadiamechanicapatches.FastPortalFlight;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import qouteall.imm_ptl.core.McHelper;
import qouteall.imm_ptl.core.portal.Portal;
import qouteall.imm_ptl.core.teleportation.TeleportationUtil;

// AP-PORTAL-15 | IPR 2.10.8 regular entities only. The native player and rider path,
// permission checks, ordering, cooldown and dimension transfer are untouched.
@Pseudo
@Mixin(targets = "qouteall.imm_ptl.core.teleportation.ServerTeleportationManager", remap = false)
abstract class FastPortalFlightMixin {
    @ModifyConstant(method = "getEntitiesToTeleport", constant = @Constant(doubleValue = 4.5),
        require = 1, allow = 1)
    private static double arcadia$scanMargin(double normal) {
        // Expand the same loaded-entity query. No second scan or chunk tickets.
        return FastPortalFlight.MAX_STEP;
    }

    @ModifyConstant(method = "startTeleportingRegularEntity", constant = @Constant(doubleValue = 20.0),
        require = 1, allow = 1)
    private double arcadia$movementLimit(double normal, Portal portal, Entity entity) {
        if (entity.position().distanceToSqr(McHelper.lastTickPosOf(entity)) <= normal) return normal;
        return arcadia$fastHit(entity, portal) != null
                ? FastPortalFlight.MAX_STEP * FastPortalFlight.MAX_STEP : normal;
    }

    @ModifyConstant(method = "teleportRegularEntity", constant = @Constant(doubleValue = 5.0),
        require = 1, allow = 1)
    private double arcadia$exitLimit(double normal, Entity entity, Portal portal,
                                     TeleportationUtil.PortalPointVelocity portalVelocity) {
        if (entity.getEyePosition().distanceToSqr(entity.getEyePosition(0)) <= normal * normal) return normal;
        return arcadia$fastHit(entity, portal) != null ? FastPortalFlight.MAX_STEP : normal;
    }

    @Unique
    private static Vec3 arcadia$fastHit(Entity entity, Portal portal) {
        return FastPortalFlight.intersection(entity.getEyePosition(0), entity.getEyePosition(1),
                McHelper.getWorldVelocity(entity), portal::rayTrace);
    }
}
