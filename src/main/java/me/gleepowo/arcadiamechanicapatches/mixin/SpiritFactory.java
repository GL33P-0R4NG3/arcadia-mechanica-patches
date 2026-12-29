package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-MAGIC-02 | See PATCHES.md for scope, tests and retirement criteria.

import com.luoyanyuchen.mentalmagic.data.SpiritTable.SpiritDef;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = SpiritDef.class, remap = false)
public interface SpiritFactory {
    @Invoker("prefixed")
    static SpiritDef arcadia$make(String item, String entity, String archetype, int color, int color2,
            int color3, double damage, double cost, double speed, double range, double chance,
            String[] abilities, double drop, int xp) {
        throw new AssertionError("Spirit factory was not transformed");
    }
}
