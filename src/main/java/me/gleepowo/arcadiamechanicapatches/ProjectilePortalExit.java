package me.gleepowo.arcadiamechanicapatches;

import java.util.function.BiFunction;
import net.minecraft.world.phys.Vec3;

// AP-PORTAL-14 | Match the segment in ServerTeleportationManager.shouldEntityTeleport.
// Only the chosen portal may supply a hit. Null leaves IPR's original fallback intact.
public final class ProjectilePortalExit {
    private ProjectilePortalExit() {}

    public static Vec3 retry(Vec3 previous, Vec3 current, Vec3 velocity,
                             BiFunction<Vec3, Vec3, Vec3> trace) {
        Vec3 predicted = current.add(velocity);
        double lengthSquared = previous.distanceToSqr(predicted);
        if (!Double.isFinite(lengthSquared) || lengthSquared == 0) return null;
        return trace.apply(previous, predicted);
    }
}
