package me.gleepowo.arcadiamechanicapatches;

// AP-SPAWN-01 | See PATCHES.md for scope, tests and retirement criteria.

import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@EventBusSubscriber(modid="arcadia_mechanica_patches")
public final class FlightSpawning {
    private static final WeakHashMap<ServerPlayer, Motion> motion = new WeakHashMap<>();
    private static int flying;

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        var mount = p.getRootVehicle();
        boolean airborne = p.isAlive() && !p.isSpectator() && !mount.onGround()
                && !mount.isInWater() && !mount.isInLava() && !p.onClimbable();
        Motion m = motion.computeIfAbsent(p, ignored -> new Motion());
        boolean before = m.fast;
        m.update(airborne, p.getX(), p.getY(), p.getZ());
        if (before != m.fast) flying += m.fast ? 1 : -1;
    }

    private static void forget(PlayerEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            Motion m = motion.remove(p);
            if (m != null && m.fast) flying--;
        }
    }

    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e) { forget(e); }
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) { forget(e); }
    @SubscribeEvent public static void respawn(PlayerEvent.Clone e) {
        Motion m = motion.remove(e.getOriginal());
        if (m != null && m.fast) flying--;
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent e) { motion.clear(); flying = 0; }

    public static boolean active() { return flying > 0; }
    public static boolean fast(ServerPlayer p) {
        Motion m = motion.get(p);
        return m != null && m.fast;
    }
}
