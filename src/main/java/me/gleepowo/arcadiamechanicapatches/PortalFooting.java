package me.gleepowo.arcadiamechanicapatches;

import java.util.Arrays;
import net.magister.liberanimalium.anim.core.limb.AttitudeState;

// AP-PORTAL-12 | Discard world-space terrain samples on a mounted crossing. See PATCHES.md.
public final class PortalFooting {
    private PortalFooting() {}

    public static void reset(AttitudeState state) {
        if (state == null) return;
        // Match AttitudeSolver's change-of-footing markers. The next normal
        // solve must sample destination ground, not extrapolate a giant stride.
        state.footing = null;
        state.castX = state.height = state.heightO = Double.NaN;
        state.castTick = state.motionTick = state.tick = Integer.MIN_VALUE;
        state.measured = state.shifting = state.wrote = false;
        Arrays.fill(state.grounds, Double.NaN);
        state.falling = state.dropping = false;
        state.fallShare = state.fallShareO = state.fallen = 0;
        state.motion.reset();
        state.body.reset();
        state.bodyLast.clear();
        state.bodyLastDelta.clear();
        state.bodyWrites.clear();
    }
}
