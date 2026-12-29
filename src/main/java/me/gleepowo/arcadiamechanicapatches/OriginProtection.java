package me.gleepowo.arcadiamechanicapatches;

// AP-ORIGIN-02, AP-RIDE-01, AP-AFK-01 | See PATCHES.md for scope, tests and retirement criteria.

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid="arcadia_mechanica_patches")
public final class OriginProtection {
    private static final int TARGET_GRACE_TICKS = 5 * 60 * 20;
    // Server thread only. No saved ability flag, potion or permanent invulnerability.
    private static final Map<ServerPlayer, Session> sessions = new WeakHashMap<>();
    private static final class Session {
        boolean selecting;
        int remaining;
    }

    public static void begin(ServerPlayer player) {
        Session s = sessions.computeIfAbsent(player, p -> new Session());
        if (s.selecting) return;
        s.selecting = true;
        dropTargets(player);
    }

    static void dropTargets(ServerPlayer player) {
        // Drop existing pursuits once. New targets are filtered by events.
        for (var entity : player.serverLevel().getAllEntities()) {
            if (!(entity instanceof Mob mob)) continue;
            boolean attacking = mob.getTarget() == player;
            boolean remembered = mob.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
                && mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null) == player;
            if (attacking) mob.setTarget(null);
            if (remembered) mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
            if (attacking || remembered) {
                mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
                mob.getNavigation().stop();
            }
        }
    }

    public static void finish(ServerPlayer player, boolean committed) {
        Session s = sessions.get(player);
        if (s == null || !s.selecting) return;
        s.selecting = false;
        // NeoOrigins handles its own five seconds of damage immunity after first pick.
        if (committed) {
            s.remaining = TARGET_GRACE_TICKS + 1;
            player.sendSystemMessage(Component.literal(
                "Mobs won't target or chase you for 5 minutes. Attacking any living entity ends this protection early."));
        }
        if (s.remaining == 0) sessions.remove(player);
    }

    public static boolean selecting(ServerPlayer player) {
        Session s = sessions.get(player);
        return s != null && s.selecting;
    }

    public static boolean active(ServerPlayer player) {
        return sessions.containsKey(player) || AfkProtection.isAway(player);
    }

    @SubscribeEvent
    public static void tick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Session s = sessions.get(player);
        if (s != null && s.remaining > 0 && --s.remaining == 0 && !s.selecting) sessions.remove(player);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sessions.remove(player);
    }

    // Check the actual mount at damage time. No persistent flag or grace period after dismount.
    // Playable Dragons mounts the possessor internally; only real passengers get protection.
    private static boolean ridingDragon(ServerPlayer player) {
        var mount = player.getVehicle();
        if (mount == null || (DragonSupport.PLAYABLE && DragonForm.possessing(player))) return false;
        return DragonSupport.isDragon(mount) || DragonSupport.isDragonPlayer(mount);
    }

    private static boolean shielded(ServerPlayer player, DamageSource source) {
        if (AfkProtection.isAway(player))
            return !source.is(net.minecraft.world.damagesource.DamageTypes.FELL_OUT_OF_WORLD)
                && !source.is(net.minecraft.world.damagesource.DamageTypes.GENERIC_KILL);
        if (ridingDragon(player)) return true;
        return selecting(player) || (active(player) && source.getEntity() instanceof Player attacker && attacker != player);
    }

    // Block attacks from an open picker. Once committed, attacking forfeits grace
    // even if the victim is also protected. Do not treat self-damage as PvP.
    private static boolean forbidAttack(ServerPlayer attacker) {
        if (selecting(attacker)) return true;
        AfkProtection.activity(attacker);
        sessions.remove(attacker);
        return false;
    }

    private static boolean livingTarget(net.minecraft.world.entity.Entity entity) {
        return entity instanceof net.minecraft.world.entity.LivingEntity
            && !(entity instanceof net.minecraft.world.entity.decoration.ArmorStand);
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void projectile(net.neoforged.neoforge.event.entity.ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof net.minecraft.world.entity.projectile.AbstractArrow)
                || !(event.getProjectile().getOwner() instanceof ServerPlayer attacker)
                || !(event.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult hit)
                || !livingTarget(hit.getEntity()) || hit.getEntity() == attacker) return;
        if (forbidAttack(attacker) || (hit.getEntity() instanceof ServerPlayer target && active(target)))
            event.setCanceled(true);
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void attack(AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer attacker) || !livingTarget(event.getTarget())) return;
        if (forbidAttack(attacker) || (event.getTarget() instanceof ServerPlayer target && active(target)))
            event.setCanceled(true);
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void preventHit(EntityInvulnerabilityCheckEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && shielded(player, event.getSource()))
            event.setInvulnerable(true);
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void preventDamage(LivingIncomingDamageEvent event) {
        if (event.getAmount() > 0 && event.getSource().getEntity() instanceof ServerPlayer attacker && attacker != event.getEntity()
                && livingTarget(event.getEntity()) && forbidAttack(attacker)) {
            event.setCanceled(true);
            return;
        }
        if (event.getEntity() instanceof ServerPlayer player && shielded(player, event.getSource()))
            event.setCanceled(true);
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void preventTarget(LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() instanceof ServerPlayer player && active(player)) event.setCanceled(true);
    }
}
