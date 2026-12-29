package me.gleepowo.arcadiamechanicapatches;

// AP-ORIGIN-03 | See PATCHES.md for scope, tests and retirement criteria.

import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = "arcadia_mechanica_patches", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class DragonFormClient {
    @SubscribeEvent
    public static void register(RegisterClientExtensionsEvent event) {
        if (!net.neoforged.fml.ModList.get().isLoaded("playabledragons")) return;
        event.registerMobEffect(new IClientMobEffectExtensions() {
            @Override public boolean isVisibleInInventory(MobEffectInstance effect) { return false; }
            @Override public boolean isVisibleInGui(MobEffectInstance effect) { return false; }
        }, DragonForm.MARKER.get());
    }
}
