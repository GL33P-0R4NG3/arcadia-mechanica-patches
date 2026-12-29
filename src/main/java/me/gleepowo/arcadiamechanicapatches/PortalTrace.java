package me.gleepowo.arcadiamechanicapatches;

import net.minecraft.world.entity.Entity;

// AP-PORTAL-07 | General portal travel also runs without Hobgobblers.
public final class PortalTrace {
    public static void event(Entity entity, Object portal, String stage) {
        if (DragonSupport.BOOK) DragonPortalTrace.event(entity, portal, stage);
    }

    public static void check(Entity entity, Object portal, boolean accepted) {
        if (DragonSupport.BOOK) DragonPortalTrace.check(entity, portal, accepted);
    }
}
