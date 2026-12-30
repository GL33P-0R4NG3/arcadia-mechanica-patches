package me.gleepowo.arcadiamechanicapatches;

public final class NetherFrameCheck {
    public static void main(String[] args) {
        // Replay the 59 x 50 cave. First plane intersects the old obsidian and lava.
        var base = NetherFrame.find(-193, -3, -364, 1, 50, 59, 0, 128, b -> b.x() != -193);
        assert base.equals(new NetherFrame.Base(-194, 36, -393));
        assert base.y() + 49 == 85 && base.z() + 58 == -335;
        var high = NetherFrame.find(0, 240, 0, 60, 64, 1, 0, 128, b -> true);
        assert high.equals(new NetherFrame.Base(-30, 58, 0));
        assert NetherFrame.find(0, -3, 0, 1, 50, 59, 0, 128, b -> false) == null;
        assert NetherFrame.find(0, 0, 0, 1, 117, 59, 0, 128, b -> true) == null;
        for (String id : new String[]{"bedrock", "chest", "lava", "obsidian", "ancient_debris", "nether_portal"}) {
            assert !NetherFrame.terrain("minecraft:" + id);
        }
        // Non-air block types in the saved X = -194 slice at Y 36..85.
        for (String id : new String[]{"minecraft:basalt", "minecraft:netherrack", "minecraft:blackstone",
                "create:scoria", "minecraft:smooth_basalt", "minecraft:nether_quartz_ore", "mentalmagic:fire_ore",
                "minecraft:nether_gold_ore", "modernfoundry:cobalt_ore", "minecraft:magma_block"}) {
            assert NetherFrame.terrain(id) : id;
        }
        System.out.println("Nether frame bounds, blocked placements and cave terrain checks passed");
    }
}
