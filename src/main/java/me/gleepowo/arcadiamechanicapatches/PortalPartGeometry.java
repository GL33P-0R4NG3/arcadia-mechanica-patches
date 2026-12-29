package me.gleepowo.arcadiamechanicapatches;

// AP-PORTAL-02 | See PATCHES.md for integration scope and removal checks.

/** Half the projected width of a hitbox along a portal's unit normal. */
final class PortalPartGeometry {
    static double radius(double nx, double ny, double nz, double width, double height, double depth) {
        return 0.5 * (Math.abs(nx) * width + Math.abs(ny) * height + Math.abs(nz) * depth);
    }

    static boolean straddles(double distance, double radius) {
        return Math.abs(distance) <= radius;
    }
}
