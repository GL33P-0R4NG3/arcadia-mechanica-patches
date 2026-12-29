package me.gleepowo.arcadiamechanicapatches;

// AP-PORTAL-06 | See PATCHES.md for scope, tests and retirement criteria.

/** Coordinates relative to the exit plane, independent of world axis and facing. */
record ExitPlan(double depth, double offset) {
    interface Clear { boolean test(double depth, double offset); }

    static ExitPlan choose(double depth, double lateral, double center, double halfSpan, Clear clear) {
        double base = Math.floor(lateral) + 0.5;
        int direction = lateral >= base ? 1 : -1;
        // Visit block centres in order of distance. Bound work for giant custom portals.
        for (int i = 0; i <= 28; i++) {
            double pos = base + (i % 2 == 0 ? -1 : 1) * direction * ((i + 1) / 2);
            if (Math.abs(pos - center) > halfSpan + 1e-5) continue;
            if (clear.test(1, pos - lateral)) return new ExitPlan(1, pos - lateral);
        }
        // Keep the centre of the pet over the supporting sill, with a small margin.
        for (int i = 8; i > 0 && i * 0.05 > depth; i--) {
            if (clear.test(i * 0.05, 0)) return new ExitPlan(i * 0.05, 0);
        }
        return clear.test(depth, 0) ? new ExitPlan(depth, 0) : null;
    }
}
