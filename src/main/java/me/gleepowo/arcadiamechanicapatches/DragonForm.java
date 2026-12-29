package me.gleepowo.arcadiamechanicapatches;

// AP-ORIGIN-03 | See PATCHES.md for scope, tests and retirement criteria.

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.motoko.playabledragons.entity.PossessedDragon;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DragonForm extends MobEffect {
    static final DeferredRegister<MobEffect> EFFECTS =
        DeferredRegister.create(Registries.MOB_EFFECT, "arcadia_mechanica_patches");
    static final DeferredHolder<MobEffect, DragonForm> MARKER = EFFECTS.register("dragon_form", DragonForm::new);

    private DragonForm() {
        super(MobEffectCategory.NEUTRAL, 0x739DB5);
    }

    // Same ownership check as PDKeys.POSSESSING. Never trust a removable effect for authorization.
    public static boolean possessing(ServerPlayer player) {
        return player.getVehicle() instanceof PossessedDragon dragon && dragon.isPossessor(player);
    }

    @SubscribeEvent
    public static void sync(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var marker = player.getEffect(MARKER);
        if (!player.isAlive() || !possessing(player)) {
            if (marker != null) player.removeEffect(MARKER);
        } else if (marker == null || marker.getDuration() <= 20) {
            // Short lifetime also bounds stale state across disconnects and respawns.
            player.addEffect(new MobEffectInstance(MARKER, 60, 0, false, false, false));
        }
    }
}
