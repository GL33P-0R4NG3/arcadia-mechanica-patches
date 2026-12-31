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
        // AP-PORTAL-14 | The flooded frame at X -191 has 214 obsidian rim blocks,
        // 2653 air and 83 lava. The active X -194 portal must never qualify for reuse.
        var reuse = NetherFrame.Mode.REUSE;
        assert reuse.accepts(true, false, false, true, false);
        assert !reuse.accepts(true, true, false, false, false);
        assert reuse.accepts(false, true, false, false, false);
        assert reuse.accepts(false, false, true, false, false);
        assert !reuse.accepts(false, false, false, false, true);
        for (var mode : NetherFrame.Mode.values()) {
            assert !mode.accepts(false, false, false, false, false);
            assert !mode.accepts(false, false, false, true, false);
        }
        assert !NetherFrame.Mode.AIR.accepts(false, false, true, false, false);
        assert NetherFrame.Mode.CARVE.accepts(true, false, true, false, false);
        assert NetherFrame.Mode.CARVE.accepts(false, false, true, false, false);
        assert NetherFrame.Mode.CARVE.accepts(false, false, false, false, true);
        // Non-air block types in the saved X = -194 slice at Y 36..85.
        for (String id : new String[]{"minecraft:basalt", "minecraft:netherrack", "minecraft:blackstone",
                "create:scoria", "minecraft:smooth_basalt", "minecraft:nether_quartz_ore", "mentalmagic:fire_ore",
                "minecraft:nether_gold_ore", "modernfoundry:cobalt_ore", "minecraft:magma_block"}) {
            assert NetherFrame.terrain(id) : id;
        }
        System.out.println("Nether frame bounds, blocked placements and cave terrain checks passed");
    }
}
