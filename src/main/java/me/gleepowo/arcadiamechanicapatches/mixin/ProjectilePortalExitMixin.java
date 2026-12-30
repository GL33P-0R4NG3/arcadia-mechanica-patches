package me.gleepowo.arcadiamechanicapatches.mixin;

import me.gleepowo.arcadiamechanicapatches.FastPortalFlight;
import me.gleepowo.arcadiamechanicapatches.ProjectilePortalExit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import qouteall.imm_ptl.core.McHelper;
import qouteall.imm_ptl.core.portal.Portal;

// AP-PORTAL-14 | IPR 2.10.8 predicts a full tick for projectiles but traces only one
// block forward when placing them. Preserve the native hit and all transfer decisions.
@Pseudo
@Mixin(targets = "qouteall.imm_ptl.core.teleportation.ServerTeleportationManager", remap = false)
abstract class ProjectilePortalExitMixin {
    @Redirect(method = "getRegularEntityTeleportedEyePos", at = @At(value = "INVOKE",
        target = "Lqouteall/imm_ptl/core/portal/Portal;rayTrace(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;"),
        require = 1, allow = 1)
    private static Vec3 arcadia$traceProjectile(Portal portal, Vec3 start, Vec3 end,
                                                Entity entity, Portal crossing) {
        Vec3 hit = portal.rayTrace(start, end);
        if (hit != null || portal != crossing) return hit;
        Vec3 previous = entity.getEyePosition(0);
        Vec3 current = entity.getEyePosition(1);
        Vec3 velocity = McHelper.getWorldVelocity(entity);
        // AP-PORTAL-15 | A completed step can exceed the five-block backward trace.
        hit = FastPortalFlight.intersection(previous, current, velocity, portal::rayTrace);
        if (hit != null || !(entity instanceof Projectile)) return hit;
        return ProjectilePortalExit.retry(previous, current, velocity, portal::rayTrace);
    }
}
