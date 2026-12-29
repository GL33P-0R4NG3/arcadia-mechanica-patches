package me.gleepowo.arcadiamechanicapatches;

// AP-PORTAL-04 | See PATCHES.md for integration scope and removal checks.

/** Decide only whether a conventional trip belongs to another dimension pair. */
public final class AetherConversion {
    private static final String OVERWORLD = "minecraft:overworld";
    private static final String AETHER = "aether:the_aether";

    private AetherConversion() {}

    public static boolean unrelated(String rule, String source, String expected, String actual) {
        if (!"aether:convert_aether_portal_to".equals(rule)
                && !"aether:convert_aether_portal_from".equals(rule)) return false;
        // A generated reverse rule can retain the original identifier.
        boolean aetherPair = (OVERWORLD.equals(source) && AETHER.equals(expected))
                || (AETHER.equals(source) && OVERWORLD.equals(expected));
        return aetherPair && actual != null && !expected.equals(actual) && !source.equals(actual);
    }
}
