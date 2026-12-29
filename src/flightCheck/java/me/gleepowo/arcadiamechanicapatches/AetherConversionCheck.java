package me.gleepowo.arcadiamechanicapatches;

import static me.gleepowo.arcadiamechanicapatches.AetherConversion.unrelated;

public class AetherConversionCheck {
    public static void main(String[] args) {
        String to = "aether:convert_aether_portal_to", from = "aether:convert_aether_portal_from";
        String world = "minecraft:overworld", sky = "aether:the_aether", nether = "minecraft:the_nether";
        assert unrelated(to, world, sky, nether);
        assert unrelated(to, world, sky, "irons_spellbooks:pocket_dimension");
        assert unrelated(from, sky, world, nether);
        assert !unrelated(to, world, sky, sky);
        assert !unrelated(from, sky, world, world);
        assert !unrelated(to, world, sky, world);
        assert !unrelated("example:other", world, sky, nether);
        assert !unrelated(to, world, nether, sky);
        assert !unrelated(null, world, sky, nether);
        System.out.println("Aether conversion checks passed");
    }
}
