package me.gleepowo.arcadiamechanicapatches;

// AP-PORTAL-08 | See PATCHES.md for scope, tests and retirement criteria.

/** Distances from the entry point along the original normal and across the sill. */
record PortalRunUp(double back, double side) {
    static final int LIMIT = 2;
    static final int GRACE = 10;
    interface Clear { boolean test(double back, double side); }

    static PortalRunUp choose(int retries, Clear clear) {
        if (retries >= LIMIT) return null;
        for (int distance = 5; distance >= 2; distance--) {
            for (int back = distance; back >= 2; back--) {
                double lateral = Math.sqrt(distance * distance - back * back);
                if (clear.test(back, lateral)) return new PortalRunUp(back, lateral);
                if (lateral > 0 && clear.test(back, -lateral)) return new PortalRunUp(back, -lateral);
            }
        }
        return null;
    }
}
