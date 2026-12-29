package me.gleepowo.arcadiamechanicapatches;

// AP-SPAWN-01 | See PATCHES.md for scope, tests and retirement criteria.

/** Server-thread only. Sample displacement over ten ticks to smooth uneven packets. */
final class Motion {
    private double x, y, z;
    private int ticks, qualifyingTicks;
    boolean fast;

    void update(boolean airborne, double px, double py, double pz) {
        if (!airborne) {
            fast = false;
            ticks = qualifyingTicks = 0;
            return;
        }
        if (fast) return;
        if (ticks == 0) {
            x = px;
            y = py;
            z = pz;
        }
        if (++ticks <= 10) return;
        double dx = px - x, dy = Math.max(0, py - y), dz = pz - z;
        double squared = dx * dx + dy * dy + dz * dz;
        // A fast ascent or horizontal travel arms the delay. Hovering keeps it armed.
        if (squared > 4096) qualifyingTicks = 0;
        else if (qualifyingTicks > 0 || squared >= 36) qualifyingTicks += 10;
        fast = qualifyingTicks >= 60;
        x = px;
        y = py;
        z = pz;
        ticks = 1;
    }
}
