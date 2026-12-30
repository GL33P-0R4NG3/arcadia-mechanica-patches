package me.gleepowo.arcadiamechanicapatches;

import java.util.function.BiFunction;
import net.minecraft.world.phys.Vec3;

// AP-PORTAL-15 | Bound the wider server scan. Never extrapolate a mob's movement.
public final class FastPortalFlight {
    public static final double MAX_STEP = 8.0;
    private FastPortalFlight() {}

    public static Vec3 intersection(Vec3 previous, Vec3 current, Vec3 velocity,
                                    BiFunction<Vec3, Vec3, Vec3> trace) {
        Vec3 movement = current.subtract(previous);
        double squared = movement.lengthSqr();
        double forward = movement.dot(velocity);
        // Reject unrelated position jumps. Allow drag and acceleration within this tick.
        if (!(squared > 20.0 && squared <= MAX_STEP * MAX_STEP)
                || !Double.isFinite(forward) || forward < squared * 0.5) return null;
        return trace.apply(previous, current);
    }
}
