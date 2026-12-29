package me.gleepowo.arcadiamechanicapatches;

import by.dragonsurvivalteam.dragonsurvival.common.capability.DragonStateProvider;
import net.magister.bookofdragons.entity.base.dragon.DragonBase;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.motoko.playabledragons.entity.PossessedDragon;
import net.neoforged.fml.ModList;

// AP-CORE-01, AP-RIDE-01 | Optional types live in separate class files so the
// JVM can verify common handlers without resolving any dragon classes.
public final class DragonSupport {
    static final boolean PLAYABLE = ModList.get().isLoaded("playabledragons");
    static final boolean BOOK = ModList.get().isLoaded("bookofdragons") && ModList.get().isLoaded("faunaengine");
    private static final boolean SURVIVAL = ModList.get().isLoaded("dragonsurvival");

    public static boolean possessed(Entity entity) {
        return PLAYABLE && Playable.test(entity);
    }

    static boolean isDragon(Entity entity) {
        return BOOK && Book.test(entity);
    }

    static boolean isDragonPlayer(Entity entity) {
        return SURVIVAL && entity instanceof Player && Survival.test(entity);
    }

    private static class Playable {
        static boolean test(Entity entity) { return entity instanceof PossessedDragon; }
    }

    private static class Book {
        static boolean test(Entity entity) { return entity instanceof DragonBase; }
    }

    private static class Survival {
        static boolean test(Entity entity) { return DragonStateProvider.isDragon(entity); }
    }
}
