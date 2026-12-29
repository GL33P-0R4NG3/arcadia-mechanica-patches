package me.gleepowo.arcadiamechanicapatches;

// AP-ORIGIN-03, AP-AFK-02 | See PATCHES.md for scope, tests and retirement criteria.

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

@Mod("arcadia_mechanica_patches")
public final class ArcadiaMechanicaPatches {
    public ArcadiaMechanicaPatches(net.neoforged.bus.api.IEventBus bus) {
        bus.addListener(JoinMovement::register);
        // AP-CORE-01 | Register optional handlers only after their dependencies are present.
        var mods = ModList.get();
        if (mods.isLoaded("playabledragons")) {
            DragonForm.EFFECTS.register(bus);
            NeoForge.EVENT_BUS.register(DragonForm.class);
        }
        if (mods.isLoaded("mentalmagic")) {
            NeoForge.EVENT_BUS.register(ForgettingRite.class);
            if (FMLEnvironment.dist == Dist.CLIENT && mods.isLoaded("dragonsurvival")) {
                NeoForge.EVENT_BUS.register(CircleTrace.class);
            }
        }
        if (mods.isLoaded("ip_aeronautics") && DragonSupport.BOOK) {
            NeoForge.EVENT_BUS.register(DragonPortalTrace.class);
        }
    }
}
