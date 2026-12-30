package me.gleepowo.arcadiamechanicapatches;

// AP-ORIGIN-03, AP-DRAGON-03 | See PATCHES.md for scope, tests and retirement criteria.

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;
import net.motoko.playabledragons.entity.PossessedDragon;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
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
    public static boolean possessing(Player player) {
        return player.getVehicle() instanceof PossessedDragon dragon && dragon.isPossessor(player);
    }

    // AP-DRAGON-03 | Ranged AI aims at the target entity's Y and height, independently
    // of its collision box. Respect earlier protection hooks and other target substitutions.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void redirectTarget(LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() instanceof ServerPlayer player
                && event.getEntity() instanceof Mob mob && possessing(player)) {
            event.setNewAboutToBeSetTarget(bodyTarget(mob, player));
        }
    }

    private static LivingEntity bodyTarget(Mob mob, ServerPlayer player) {
        if (!(player.getVehicle() instanceof LivingEntity body) || body == mob
                || !body.isAlive() || body.level() != mob.level() || mob.isPassengerOfSameVehicle(body)
                || player.isCreative() || player.isSpectator() || OriginProtection.active(player)
                || mob.isAlliedTo(player) || mob.isAlliedTo(body) || !mob.canAttack(body)) return null;
        return body;
    }

    // Only on entry. Reuse existing aggro without searching for new enemies each tick.
    private static void redirectExisting(ServerPlayer player) {
        for (Mob mob : player.serverLevel().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(64))) {
            var brain = mob.getBrain();
            boolean remembered = brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
                    && brain.getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null) == player;
            boolean selected = mob.getTarget() == player;
            if (!selected && !remembered) continue;
            var target = bodyTarget(mob, player);
            if (selected) mob.setTarget(target);
            if (remembered) {
                if (target == null) brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
                else brain.setMemory(MemoryModuleType.ATTACK_TARGET, target);
            }
        }
    }

    @SubscribeEvent
    public static void sync(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var marker = player.getEffect(MARKER);
        if (!player.isAlive() || !possessing(player)) {
            if (marker != null) player.removeEffect(MARKER);
        } else if (marker == null || marker.getDuration() <= 20) {
            // Short lifetime also bounds stale state across disconnects and respawns.
            boolean applied = player.addEffect(new MobEffectInstance(MARKER, 60, 0, false, false, false));
            if (marker == null && applied) redirectExisting(player);
        }
    }
}
