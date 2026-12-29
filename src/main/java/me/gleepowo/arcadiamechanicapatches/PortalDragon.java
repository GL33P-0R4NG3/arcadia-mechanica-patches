package me.gleepowo.arcadiamechanicapatches;

import net.magister.bookofdragons.entity.base.dragon.DragonBase;
import net.magister.liberanimalium.fauna.api.MoveIntent;
import net.magister.liberanimalium.fauna.api.Order;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// AP-PORTAL-05, AP-PORTAL-06 | Call only after DragonSupport.isDragon.
final class PortalDragon {
    static boolean ready(Entity pet) {
        return ((DragonBase) pet).faunaMind() != null;
    }

    static boolean following(Entity pet) {
        return ((DragonBase) pet).order() == Order.FOLLOW && ready(pet);
    }

    static void hold(Entity pet, boolean routed) {
        var dragon = (DragonBase) pet;
        if (routed && ready(pet)) dragon.faunaMind().forceRoute(null);
        dragon.applyMove(MoveIntent.hold(dragon.currentMode()));
    }

    static void stop(Entity pet) {
        if (!ready(pet)) return;
        var dragon = (DragonBase) pet;
        dragon.faunaMind().forceRoute(null);
        if (dragon.order() == Order.FOLLOW && !dragon.isVehicle()) hold(pet, false);
    }

    static void move(Entity pet, Vec3 delta, boolean aligned) {
        var dragon = (DragonBase) pet;
        dragon.applyMove(new MoveIntent(delta.normalize(), aligned ? 1.0f : 0.65f,
                dragon.currentMode(), false));
    }

    static boolean route(Entity pet, Vec3 target) {
        if (!ready(pet)) return false;
        ((DragonBase) pet).faunaMind().forceRoute(BlockPos.containing(target));
        return true;
    }
}
