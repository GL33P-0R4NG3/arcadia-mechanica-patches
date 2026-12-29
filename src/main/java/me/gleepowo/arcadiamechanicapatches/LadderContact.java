package me.gleepowo.arcadiamechanicapatches;

// AP-FOUNDRY-02 | See PATCHES.md for scope, tests and retirement criteria.

/** Modern Foundry leaves a 12/16 wide, 5/16 deep recess on the facing side. */
public final class LadderContact {
    private static final double EPS = 1.0e-6;
    public static final int NONE = Integer.MIN_VALUE;

    private LadderContact() {}

    // Positive approach means the player's maximum edge touches the block's low face.
    public static int block(double edge, boolean positive) {
        int cell = (int) Math.floor(edge + (positive ? EPS : -EPS));
        double depth = positive ? edge - cell : cell + 1.0 - edge;
        return depth <= 5.0 / 16 + EPS ? cell : NONE;
    }

    public static int first(double min) {
        return (int) Math.floor(min + 2.0 / 16 + EPS);
    }

    public static int last(double max) {
        return (int) Math.floor(max - 2.0 / 16 - EPS);
    }

    public static boolean matches(String namespace, String path) {
        return "modernfoundry".equals(namespace)
            && ("seared_ladder".equals(path) || "scorched_ladder".equals(path));
    }
}
