package me.gleepowo.arcadiamechanicapatches;

// AP-AFK-01, AP-AFK-02 | See PATCHES.md for scope, tests and retirement criteria.

import java.util.WeakHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@EventBusSubscriber(modid="arcadia_mechanica_patches")
public final class AfkProtection {
    private static final long DELAY = 300_000L;
    private static final Map<ServerPlayer, Timer> timers = new WeakHashMap<>();
    private static final Set<ServerPlayer> away = ConcurrentHashMap.newKeySet();

    private static class Timer {
        long since;
        long lastAction;
        Vec3 position, joinPosition;
        boolean hasInput;
        float yaw, pitch;
    }

    public static boolean isAway(ServerPlayer player) { return away.contains(player); }
    public static boolean anyAway() { return !away.isEmpty(); }

    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGHEST)
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p instanceof FakePlayer
                || !p.isAlive() || p.isSpectator() || p.isCreative()) return;
        Timer t = new Timer();
        t.joinPosition = p.position();
        t.hasInput = p.connection.getConnection().isMemoryConnection()
            || net.neoforged.neoforge.network.registration.NetworkRegistry.hasChannel(p.connection, JoinMovement.TYPE.id());
        timers.put(p, t);
        away.add(p);
        OriginProtection.dropTargets(p);
        p.sendSystemMessage(Component.literal("Join protection active. Moving, attacking, mining or using blocks ends it. Opening chests or other containers ends it too."));
    }

    private static boolean externalMenu(ServerPlayer p, net.minecraft.world.inventory.AbstractContainerMenu menu) {
        if (menu == p.inventoryMenu) return false;
        return !net.neoforged.fml.ModList.get().isLoaded("sophisticatedbackpacks")
            || !PersonalBackpack.carried(menu);
    }

    // Covers block menus as well as entity containers (e.g. chest minecarts).
    @SubscribeEvent
    public static void opened(net.neoforged.neoforge.event.entity.player.PlayerContainerEvent.Open event) {
        if (event.getEntity() instanceof ServerPlayer p && isAway(p) && externalMenu(p, event.getContainer()))
            activity(p);
    }

    static boolean endsJoinOnUse(net.minecraft.world.InteractionResult result, boolean externalMenuOpen) {
        return externalMenuOpen || result.consumesAction();
    }

    public static void blockUsed(ServerPlayer p, net.minecraft.world.InteractionResult result) {
        boolean menu = p.containerMenu != p.inventoryMenu;
        if (menu && !externalMenu(p, p.containerMenu)) return;
        if (endsJoinOnUse(result, menu)) moved(p);
    }

    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST)
    public static void mine(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock e) {
        if (e.getEntity() instanceof ServerPlayer p && isAway(p)
                && e.getAction() == net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock.Action.START)
            moved(p);
    }

    static void moved(ServerPlayer player) {
        Timer t = timers.get(player);
        if (t != null && t.joinPosition != null) activity(player);
    }

    // Fall back to horizontal travel on legacy clients. Keep a server-side limit
    // for clients that advertise the channel but never report movement.
    static boolean travelled(Vec3 start, Vec3 current, boolean hasInput, boolean passenger) {
        if (passenger) return false;
        double dx = current.x - start.x, dz = current.z - start.z;
        return dx * dx + dz * dz >= (hasInput ? 16.0 : 0.01);
    }

    static void activity(ServerPlayer player) {
        Timer t = timers.get(player);
        boolean joining = t != null && t.joinPosition != null;
        if (t != null) {
            t.joinPosition = null;
            t.since = Util.getMillis();
        }
        if (away.remove(player))
            player.sendSystemMessage(Component.literal(joining ? "Join protection ended." : "Welcome back! AFK protection ended."));
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p instanceof FakePlayer) return;
        if (!p.isAlive() || p.isRemoved() || p.isSpectator() || p.isCreative()) {
            clear(p);
            return;
        }
        Timer t = timers.computeIfAbsent(p, ignored -> new Timer());
        if (t.joinPosition != null) {
            if (!OriginProtection.selecting(p) && travelled(t.joinPosition, p.position(), t.hasInput, p.isPassenger()))
                moved(p);
            return;
        }
        if (p.isSleeping() || OriginProtection.selecting(p)) {
            clear(p);
            return;
        }
        long now = Util.getMillis();
        // Vanilla's idle timestamp alone misses walking and camera movement.
        if (t.position == null || t.lastAction != p.getLastActionTime()
                || t.yaw != p.getYRot() || t.pitch != p.getXRot()
                || p.isUsingItem() || p.swinging || p.xxa != 0 || p.zza != 0
                || (!p.isPassenger() && t.position.distanceToSqr(p.position()) > 0.0001)) {
            t.position = p.position();
            t.lastAction = p.getLastActionTime();
            t.yaw = p.getYRot();
            t.pitch = p.getXRot();
            activity(p);
            return;
        }
        if (p.containerMenu != p.inventoryMenu && externalMenu(p, p.containerMenu)) {
            activity(p);
            return;
        }
        if (now - t.since >= DELAY && p.hurtTime == 0 && away.add(p)) {
            OriginProtection.dropTargets(p);
            p.sendSystemMessage(Component.literal("AFK protection active. Moving, looking around or acting ends it."));
        }
    }

    private static void clear(ServerPlayer p) {
        timers.remove(p);
        away.remove(p);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) clear(p);
    }

    @SubscribeEvent
    public static void clonePlayer(PlayerEvent.Clone event) {
        if (event.getOriginal() instanceof ServerPlayer p) clear(p);
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) clear(p);
    }

    @SubscribeEvent
    public static void stop(ServerStoppedEvent event) {
        timers.clear();
        away.clear();
    }
}
