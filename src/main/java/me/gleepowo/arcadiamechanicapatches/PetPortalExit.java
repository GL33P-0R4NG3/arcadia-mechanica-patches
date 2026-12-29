package me.gleepowo.arcadiamechanicapatches;

// AP-PORTAL-06, AP-PORTAL-09 | See PATCHES.md for scope, tests and retirement criteria.

import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import qouteall.imm_ptl.core.portal.Portal;

/** Short, local exit manoeuvre for upright portals. No dimension or chunk loading. */
public final class PetPortalExit implements BooleanSupplier {
    private final Mob pet;
    private final boolean chasing;
    private final UUID owner;
    private final Vec3 plane, outward;
    private final long deadline;
    private final double halfSpan;
    private Vec3 goal;

    public static void begin(Entity entity, Object source) {
        if (!(source instanceof Portal portal) || !(entity instanceof Mob pet)
                || pet.level().dimension() != portal.getDestDim()) return;
        var target = PetPortalFollow.resumeChase(pet, portal);
        UUID id;
        if (target != null) id = target.getUUID();
        else if (pet instanceof TamableAnimal animal && animal.getOwnerUUID() != null
                && PetPortalFollow.eligible(animal, animal.getOwnerUUID())) id = animal.getOwnerUUID();
        else return;
        Vec3 n = portal.getContentDirection();
        if (Math.max(Math.abs(n.x), Math.abs(n.z)) < 0.999999) return;
        PortalTrace.event(pet, portal, "EXIT_START");
        ((PetPortalStep) pet).arcadia$setPortalStep(new PetPortalExit(pet, portal, n, id, target != null));
    }

    private PetPortalExit(Mob pet, Portal portal, Vec3 outward, UUID id, boolean chasing) {
        this.pet = pet;
        this.owner = id;
        this.chasing = chasing;
        this.plane = portal.getDestPos();
        Vec3 side = new Vec3(-outward.z, 0, outward.x);
        halfSpan = (Math.abs(side.dot(portal.transformLocalVecNonScale(portal.getAxisW()))) * portal.getWidth()
            + Math.abs(side.dot(portal.transformLocalVecNonScale(portal.getAxisH()))) * portal.getHeight())
            * 0.5 * Math.abs(portal.getScaling());
        this.outward = outward;
        deadline = pet.level().getGameTime() + 100;
    }

    @Override public boolean getAsBoolean() {
        Vec3 here = pet.position();
        double depth = here.subtract(plane).dot(outward);
        if (pet.level().getGameTime() >= deadline || !(chasing
                ? PetPortalFollow.exitingChase(pet, owner)
                : pet instanceof TamableAnimal animal && PetPortalFollow.eligible(animal, owner))
                || depth < -0.01 || depth > 1.01 || pet.isInWaterOrBubble() || pet.isInLava()) return false;
        if (goal == null) {
            goal = choose(here, depth);
            PortalTrace.event(pet, null, "EXIT_TARGET=" + goal);
        }
        if (goal == null || Math.abs(goal.y - here.y) > 0.2) return false;

        // A normal pathfinder can route around the frame and back through the reverse
        // portal. Take only short collision-resolved steps on the checked straight line.
        Vec3 delta = goal.subtract(here).multiply(1, 0, 1);
        pet.getNavigation().stop();
        if (DragonSupport.isDragon(pet)) PortalDragon.hold(pet, false);
        pet.setDeltaMovement(pet.getDeltaMovement().multiply(0, 1, 0));
        pet.setXxa(0);
        pet.setZza(0);
        if (delta.lengthSqr() < 0.0025 || delta.dot(outward) < -0.001 || delta.lengthSqr() > 225) return false;
        Vec3 step = delta.normalize().scale(Math.min(0.16, delta.length()));
        if (!safe(pet, here.add(step))) return false;
        pet.move(MoverType.SELF, step);
        return true;
    }

    private Vec3 choose(Vec3 here, double depth) {
        Vec3 side = new Vec3(-outward.z, 0, outward.x);
        double lateral = side.dot(here);
        var choice = ExitPlan.choose(depth, lateral, side.dot(plane), halfSpan,
            (d, offset) -> clearLine(pet, here, here.add(outward.scale(d - depth)).add(side.scale(offset))));
        return choice == null ? null : here.add(outward.scale(choice.depth() - depth))
            .add(side.scale(choice.offset()));
    }
    static boolean clearLine(Mob pet, Vec3 from, Vec3 to) {
        int count = Math.max(1, (int) Math.ceil(from.distanceTo(to) / 0.15));
        for (int i = 1; i <= count; i++) {
            if (!safe(pet, from.lerp(to, (double) i / count))) return false;
        }
        return true;
    }

    static boolean safe(Mob pet, Vec3 point) {
        Level level = pet.level();
        AABB box = pet.getBoundingBox().move(point.subtract(pet.position())).deflate(0.001);
        BlockPos floor = BlockPos.containing(point.add(0, -0.06, 0));
        if (!level.hasChunksAt(BlockPos.containing(box.minX, box.minY - 1, box.minZ),
                BlockPos.containing(box.maxX, box.maxY, box.maxZ))
                || !level.getWorldBorder().isWithinBounds(floor)
                || !level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP)
                || !level.noCollision(pet, box) || level.containsAnyLiquid(box)) return false;
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY - 0.06, box.minZ),
                BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
            BlockState b = level.getBlockState(pos);
            if (b.is(BlockTags.FIRE) || b.is(Blocks.MAGMA_BLOCK) || b.is(Blocks.CACTUS)
                    || b.is(Blocks.POWDER_SNOW) || b.is(Blocks.SWEET_BERRY_BUSH)
                    || b.is(Blocks.CAMPFIRE) || b.is(Blocks.SOUL_CAMPFIRE)
                    || b.is(Blocks.WITHER_ROSE) || b.is(Blocks.POINTED_DRIPSTONE)) return false;
        }
        return true;
    }
}
