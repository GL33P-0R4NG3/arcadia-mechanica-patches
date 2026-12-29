package me.gleepowo.arcadiamechanicapatches;

// AP-PORTAL-10 | See PATCHES.md for scope, tests and retirement criteria.

/** Search along the opening from the player's crossing, preferring the follower's side on ties. */
record PortalEntry(double lateral, int feet) {
    interface Clear { boolean test(double lateral, int feet); }

    static PortalEntry choose(double crossing, double follower, double clearance,
                              int bottom, int top, Clear clear) {
        if (clearance < 0 || bottom > top) return null;
        double start = Math.clamp(crossing, -clearance, clearance);
        double sign = follower < start ? -1 : 1;
        // Bound work on giant custom portals. Always try the centre as a last resort.
        for (int i = 0; i <= 32; i++) {
            double offset = start + sign * ((i + 1) / 2) * (i % 2 == 0 ? -0.5 : 0.5);
            if (Math.abs(offset) > clearance) continue;
            var spot = column(offset, bottom, top, clear);
            if (spot != null) return spot;
        }
        return column(0, bottom, top, clear);
    }

    private static PortalEntry column(double offset, int bottom, int top, Clear clear) {
        for (int y = top; y >= Math.max(bottom, top - 31); y--) {
            if (clear.test(offset, y)) return new PortalEntry(offset, y);
        }
        return top - bottom >= 32 && clear.test(offset, bottom) ? new PortalEntry(offset, bottom) : null;
    }
}
