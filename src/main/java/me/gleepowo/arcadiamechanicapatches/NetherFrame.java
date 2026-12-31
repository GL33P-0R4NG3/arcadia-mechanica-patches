package me.gleepowo.arcadiamechanicapatches;

import java.util.Set;
import java.util.function.Predicate;

// AP-PORTAL-13 | The mapped point is a search origin, not a valid bottom corner.
// Keep the full frame between the bedrock bands, including the logical Nether roof.
final class NetherFrame {
    private static final Set<String> TERRAIN = Set.of(
            "minecraft:netherrack", "minecraft:basalt", "minecraft:smooth_basalt",
            "minecraft:blackstone", "minecraft:magma_block", "minecraft:soul_sand",
            "minecraft:soul_soil", "minecraft:nether_quartz_ore", "minecraft:nether_gold_ore",
            "create:scoria", "mentalmagic:fire_ore", "modernfoundry:cobalt_ore",
            "malum:blazing_quartz_ore", "occultism:iesnium_ore_natural");

    // AP-PORTAL-14 | Match the actual block, never a fluid inside another block.
    enum Mode {
        AIR, REUSE, CARVE;

        boolean accepts(boolean rim, boolean air, boolean lava, boolean obsidian, boolean terrain) {
            if (this == REUSE && rim) return obsidian;
            return air || (this != AIR && lava) || (this == CARVE && terrain);
        }
    }

    record Base(int x, int y, int z) {}

    static boolean terrain(String id) {
        return TERRAIN.contains(id);
    }

    static Base find(int x, int y, int z, int dx, int dy, int dz, int floor, int roof,
                     Predicate<Base> clear) {
        int bottom = floor + 6;
        int top = roof - 6 - dy;
        if (top < bottom || dy < 3 || dx < 1 || dz < 1 || (dx != 1 && dz != 1)) return null;
        int preferred = Math.clamp(y - dy / 2, Math.min(top, floor + 36), top);
        for (int baseY : new int[]{preferred, Math.min(top, preferred + 16), top}) {
            for (int step : new int[]{0, -1, 1, -2, 2}) {
                Base base = new Base(x - dx / 2 + (dx == 1 ? step : 0), baseY,
                        z - dz / 2 + (dz == 1 ? step : 0));
                if (clear.test(base)) return base;
            }
            if (baseY == top) break;
        }
        return null;
    }
}
