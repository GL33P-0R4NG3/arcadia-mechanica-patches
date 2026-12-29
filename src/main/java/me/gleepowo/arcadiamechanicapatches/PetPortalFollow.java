package me.gleepowo.arcadiamechanicapatches;

// AP-PORTAL-05, AP-PORTAL-08, AP-PORTAL-09, AP-PORTAL-10 | See PATCHES.md for scope, tests and retirement criteria.

import java.lang.ref.WeakReference;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import qouteall.imm_ptl.core.teleportation.ServerTeleportationManager;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.phys.Vec3;
import qouteall.imm_ptl.core.portal.Portal;

// Only loaded from the optional Immersive Portals mixin.
public final class PetPortalFollow implements BooleanSupplier {
    private static final ConcurrentHashMap<UUID, WeakReference<PetPortalFollow>> ACTIVE = new ConcurrentHashMap<>();
    private final Mob pet;
    private final boolean chasing;
    private final UUID ownerId;
    private final WeakReference<Portal> entrance;
    private final Vec3 origin, normal, goal;
    private volatile long expires;
    private volatile long crossingTick = -1;
    private volatile Vec3 retreat;
    private int retries;
    private final boolean entryValid;
    private int steps;
    private boolean routed, aligned;
    private volatile boolean finished;

    public static void begin(ServerPlayer owner, Object source) {
        if (!(source instanceof Portal portal) || portal.level() != owner.level()
                || portal.getDestDim() == owner.level().dimension()) return;
        Vec3 crossing = portal.getPointProjectedToPlane(owner.position());
        for (TamableAnimal pet : owner.level().getEntitiesOfClass(TamableAnimal.class,
                owner.getBoundingBox().inflate(24), p -> p.distanceToSqr(owner) <= 24 * 24
                    && eligible(p, owner.getUUID()))) {
            if (portal.isInFrontOfPortal(pet.getEyePosition()) && portal.canTeleportEntity(pet)) {
                PortalTrace.event(pet, portal, "FOLLOW_START");
                PetPortalFollow follow = new PetPortalFollow(pet, owner, portal, crossing, false);
                ((PetPortalStep) pet).arcadia$setPortalStep(follow);
                ACTIVE.put(pet.getUUID(), new WeakReference<>(follow));
            }
        }
    }

    // Never submit a second transfer for a native attempt. Give the queued task
    // time to replace the entity before planning any physical retry.
    public static void attempted(Entity entity, Object source) {
        if (!(entity instanceof Mob)) return;
        var ref = ACTIVE.get(entity.getUUID());
        PetPortalFollow follow = ref == null ? null : ref.get();
        if (follow != null && follow.pet == entity) {
            if (source == follow.entrance.get()) follow.crossingTick = entity.level().getGameTime();
            else follow.finished = true;
        }
    }

    // On the first step back through a missed plane, ignore only the matching
    // reverse face. Unrelated portals and the actual forward entry remain native.
    public static boolean backingOut(Entity entity, Object source) {
        if (!(entity instanceof Mob) || ACTIVE.isEmpty()) return false;
        var ref = ACTIVE.get(entity.getUUID());
        PetPortalFollow f = ref == null ? null : ref.get();
        if (f == null || f.pet != entity || f.retreat == null || f.finished
                || !(source instanceof Portal reverse)) return false;
        Portal entry = f.entrance.get();
        return entry != null && reverse.level() == entry.level()
            && reverse.getDestDim() == entry.getDestDim()
            && reverse.getOriginPos().distanceToSqr(f.origin) < 0.0001
            && reverse.getNormal().dot(f.normal) < -0.999
            && entity.getEyePosition(1).subtract(entity.getEyePosition(0)).dot(f.normal) > 0;
    }

    // Only inspect active followers after IPR scanned its ticked portals. Do not
    // mutate its shared task queue from Tessellate entity workers.
    public static void checkMissed(MinecraftServer server, ServerLevel level, Object manager) {
        if (ACTIVE.isEmpty() || !server.isSameThread()) return;
        for (var entry : ACTIVE.entrySet()) {
            var ref = entry.getValue();
            PetPortalFollow f = ref.get();
            if (f == null || f.finished || f.pet.isRemoved() || f.pet.getServer() != server
                    || f.pet.level().getGameTime() >= f.expires) {
                ACTIVE.remove(entry.getKey(), ref);
                continue;
            }
            if (f.crossingTick >= 0 || f.retreat != null || (level != null && level != f.pet.level())) continue;
            Portal portal = f.entrance.get();
            if (portal == null || portal.isRemoved() || portal.level() != f.pet.level()) continue;
            Mob pet = f.pet;
            Vec3 from = pet.getEyePosition(0), to = pet.getEyePosition(1);
            if (portal.getDistanceToPlane(from) <= 0 || portal.getDistanceToPlane(to) > 0) continue;
            if (ACTIVE.get(entry.getKey()) != ref) continue;
            f.crossingTick = pet.level().getGameTime();
            ServerPlayer owner = server.getPlayerList().getPlayer(f.ownerId);
            if (owner == null || !owner.isAlive() || owner.level().dimension() != portal.getDestDim()
                    || !f.stillFollowing(owner) || portal.getOriginPos().distanceToSqr(f.origin) > 0.01
                    || portal.getNormal().dot(f.normal) < 0.999) continue;
            PortalTrace.event(pet, portal, "RECHECK");
            if (ServerTeleportationManager.shouldEntityTeleport(portal, pet)) {
                ((ServerTeleportationManager) manager).startTeleportingRegularEntity(portal, pet);
            }
        }
    }

    static boolean eligible(TamableAnimal p, UUID owner) {
        if (!p.isAlive() || !p.isTame() || !owner.equals(p.getOwnerUUID()) || p.isOrderedToSit()
                || p.isPassenger() || p.isVehicle() || p.isLeashed() || p.isNoAi()
                || p.getTarget() != null || DragonSupport.possessed(p)) return false;
        if (DragonSupport.isDragon(p)) return PortalDragon.following(p);
        // Other mods may have independent stay/wander commands we cannot interpret.
        return p.getType() == EntityType.WOLF || p.getType() == EntityType.CAT
            || p.getType() == EntityType.PARROT;
    }

    public static boolean beginChase(ServerPlayer player, Object source, Mob mob) {
        if (!(source instanceof Portal portal) || portal.level() != player.level()
                || mob.level() != player.level() || portal.getDestDim() == player.level().dimension()
                || Math.abs(portal.getNormal().y) > 0.001 || !canPursue(mob, player)
                || !portal.isInFrontOfPortal(mob.getEyePosition()) || !portal.canTeleportEntity(mob)) return false;
        var follow = new PetPortalFollow(mob, player, portal, portal.getPointProjectedToPlane(player.position()), true);
        ((PetPortalStep) mob).arcadia$setPortalStep(follow);
        ACTIVE.put(mob.getUUID(), new WeakReference<>(follow));
        return true;
    }

    private static boolean canPursue(Mob mob, ServerPlayer player) {
        return player != null && player.isAlive() && !player.isCreative() && !player.isSpectator()
            && mob.isAlive() && !mob.isNoAi() && !mob.isPassenger() && !mob.isVehicle() && !mob.isLeashed()
            && !(mob instanceof TamableAnimal animal && animal.isTame()) && !DragonSupport.possessed(mob)
            && (!DragonSupport.isDragon(mob) || PortalDragon.ready(mob))
            && (mob.getTarget() == null || mob.getTarget() == player);
    }

    private boolean stillFollowing(ServerPlayer player) {
        return chasing ? canPursue(pet, player) : pet instanceof TamableAnimal animal && eligible(animal, ownerId);
    }

    // IPR replaces the source mob. Consume its route only for this exact crossing.
    static ServerPlayer resumeChase(Mob arrived, Portal portal) {
        var ref = ACTIVE.get(arrived.getUUID());
        var route = ref == null ? null : ref.get();
        if (route == null || !route.chasing || route.finished || route.entrance.get() != portal
                || route.pet.getType() != arrived.getType() || route.pet.getServer() != arrived.getServer()
                || route.pet.level().getGameTime() >= route.expires || !ACTIVE.remove(arrived.getUUID(), ref)) return null;
        route.finished = true;
        var player = arrived.getServer().getPlayerList().getPlayer(route.ownerId);
        if (!canPursue(arrived, player) || player.level() != arrived.level() || !arrived.canAttack(player)) return null;
        arrived.setTarget(player);
        return arrived.getTarget() == player ? player : null;
    }

    static boolean exitingChase(Mob mob, UUID id) {
        return mob.getTarget() instanceof ServerPlayer player && id.equals(player.getUUID())
            && player.level() == mob.level() && canPursue(mob, player);
    }

    private PetPortalFollow(Mob pet, ServerPlayer owner, Portal portal, Vec3 crossing, boolean chasing) {
        this.chasing = chasing;
        this.pet = pet;
        ownerId = owner.getUUID();
        entrance = new WeakReference<>(portal);
        origin = portal.getOriginPos();
        normal = portal.getNormal();
        Vec3 floor = Math.abs(normal.y) <= 0.001 ? groundEntry(portal, crossing) : null;
        Vec3 center = floor != null ? floor : new Vec3(origin.x, crossing.y, origin.z);
        // Unsupported openings retain the previous centre / projected crossing fallback.
        Vec3 eye = center.add(0, pet.getEyeHeight(), 0);
        aligned = Math.abs(normal.y) > 0.001
            || portal.rayTrace(eye.add(normal), eye.subtract(normal)) == null;
        entryValid = !aligned;
        goal = (aligned ? crossing : center).subtract(normal.scale(0.85));
        expires = pet.level().getGameTime() + 200;
    }

    private Vec3 groundEntry(Portal portal, Vec3 crossing) {
        Vec3 side = new Vec3(-normal.z, 0, normal.x);
        double width = Math.abs(side.dot(portal.getAxisW())) * portal.getWidth()
            + Math.abs(side.dot(portal.getAxisH())) * portal.getHeight();
        double height = Math.abs(portal.getAxisW().y) * portal.getWidth()
            + Math.abs(portal.getAxisH().y) * portal.getHeight();
        int bottom = (int) Math.ceil(origin.y - height / 2 - 0.001);
        int top = (int) Math.floor(Math.min(Math.max(crossing.y, bottom),
            origin.y + height / 2 - pet.getEyeHeight()) + 0.001);
        Vec3 base = new Vec3(origin.x, 0, origin.z);
        Vec3 approach = normal.scale(0.85);
        var spot = PortalEntry.choose(crossing.subtract(origin).dot(side), pet.position().subtract(origin).dot(side),
            (width - pet.getBbWidth()) / 2 - 0.025, bottom, top, (offset, y) -> {
                Vec3 feet = base.add(side.scale(offset)).add(0, y, 0);
                BlockPos below = BlockPos.containing(feet).below();
                if (!pet.level().hasChunkAt(below) || pet.level().getBlockState(below).isAir()
                        || !PetPortalExit.safe(pet, feet)) return false;
                Vec3 eye = feet.add(0, pet.getEyeHeight(), 0);
                if (portal.rayTrace(eye.add(normal), eye.subtract(normal)) == null) return false;
                Vec3 front = feet.add(approach);
                return PetPortalExit.safe(pet, front) || PetPortalExit.safe(pet, front.add(0, -1, 0));
            });
        return spot == null ? null : base.add(side.scale(spot.lateral())).add(0, spot.feet(), 0);
    }

    private void hold() {
        pet.getNavigation().stop();
        if (DragonSupport.isDragon(pet)) PortalDragon.hold(pet, routed);
        routed = false;
        pet.setXxa(0);
        pet.setZza(0);
        pet.setDeltaMovement(pet.getDeltaMovement().multiply(0, 1, 0));
    }

    private boolean stopRetry(Portal portal) {
        finished = true;
        hold();
        PortalTrace.event(pet, portal, "RETRY_STOP");
        return false;
    }

    private boolean backUp(Portal portal, long now) {
        hold();
        Vec3 here = pet.position();
        Vec3 delta = retreat.subtract(here);
        if (Math.abs(delta.y) > 0.2 || delta.lengthSqr() > 49) return stopRetry(portal);
        delta = delta.multiply(1, 0, 1);
        if (delta.lengthSqr() < 0.0025) {
            aligned = !entryValid;
            steps = 0;
            expires = now + 200;
            crossingTick = -1;
            retreat = null;
            PortalTrace.event(pet, portal, "REENTER_" + retries);
            return true;
        }
        Vec3 step = delta.normalize().scale(Math.min(0.13, delta.length()));
        if (!PetPortalExit.safe(pet, here.add(step))) return stopRetry(portal);
        pet.move(net.minecraft.world.entity.MoverType.SELF, step);
        return true;
    }

    @Override public boolean getAsBoolean() {
        Portal portal = entrance.get();
        ServerPlayer owner = pet.getServer().getPlayerList().getPlayer(ownerId);
        if (finished || portal == null || portal.isRemoved() || portal.level() != pet.level()
                || pet.level().getGameTime() >= expires || owner == null || !owner.isAlive()
                || owner.level().dimension() != portal.getDestDim() || !stillFollowing(owner)
                || portal.getOriginPos().distanceToSqr(origin) > 0.01 || portal.getNormal().dot(normal) < 0.999
                || !portal.canTeleportEntity(pet)) {
            finished = true;
            if (routed) {
                if (DragonSupport.isDragon(pet)) PortalDragon.stop(pet);
                else pet.getNavigation().stop();
            }
            return false;
        }

        long now = pet.level().getGameTime();
        if (retreat != null) return backUp(portal, now);
        if (crossingTick < 0 && portal.getDistanceToPlane(pet.getEyePosition()) <= 0) {
            crossingTick = now;
            PortalTrace.event(pet, portal, "MISSED_PLANE");
        }
        if (crossingTick >= 0) {
            if (now - crossingTick < PortalRunUp.GRACE) {
                hold();
                return true;
            }
            // A successful transfer replaces the source entity. Only a pet still
            // standing at this same opening can reach this branch.
            Vec3 here = pet.position();
            double depth = portal.getDistanceToPlane(here);
            if (Math.abs(depth) > 1.5 || portal.getDistanceToNearestPointInPortal(pet.getEyePosition()) > 1.5
                    || Math.abs(normal.y) > 0.001 || !pet.onGround()
                    || pet.isInWaterOrBubble() || pet.isInLava()) return stopRetry(portal);
            Vec3 start = here.subtract(normal.scale(depth));
            Vec3 side = new Vec3(-normal.z, 0, normal.x);
            Vec3 entry = goal.add(normal.scale(0.85));
            var plan = PortalRunUp.choose(retries, (back, offset) -> {
                Vec3 end = start.add(normal.scale(back)).add(side.scale(offset));
                return PetPortalExit.clearLine(pet, here, end)
                    && PetPortalExit.clearLine(pet, end, new Vec3(entry.x, here.y, entry.z));
            });
            if (plan == null) return stopRetry(portal);
            retreat = start.add(normal.scale(plan.back())).add(side.scale(plan.side()));
            retries++;
            expires = now + 80;
            PortalTrace.event(pet, portal, "BACK_UP_" + retries + "=" + retreat);
            return backUp(portal, now);
        }

        // A path ending at the nearest block can stop just short of the portal plane.
        // Steer the final steps using normal locomotion. IPR alone transfers the pet.
        Vec3 approach = goal.add(normal.scale(1.7));
        // At a raised sill the approach itself is in the air. Let MoveControl
        // aim beyond the lip so the mob walks up to the obstacle and jumps.
        double rise = approach.y - pet.getY();
        boolean atLip = pet.onGround() && rise > 0 && rise <= 1.01
            && approach.subtract(pet.position()).horizontalDistanceSqr() < 0.09;
        if (!aligned && (atLip || approach.distanceToSqr(pet.position()) < 0.49
                || (portal.getDistanceToPlane(pet.position()) < 0.85
                    && goal.distanceToSqr(pet.position()) < 3.2))) aligned = true;
        Vec3 target = aligned ? goal : approach;
        Vec3 delta = target.subtract(pet.position());
        boolean near = delta.lengthSqr() < 4 || (aligned && atLip);
        boolean refresh = steps++ % 20 == 0;
        if (DragonSupport.isDragon(pet)) {
            if (near) PortalDragon.move(pet, delta, aligned);
            else if (refresh) routed = PortalDragon.route(pet, target);
        } else if (near) {
            pet.getMoveControl().setWantedPosition(target.x, target.y, target.z, 1.0);
        } else if (refresh) {
            routed |= pet.getNavigation().moveTo(target.x, target.y, target.z, 1.0);
        }
        return true;
    }
}
