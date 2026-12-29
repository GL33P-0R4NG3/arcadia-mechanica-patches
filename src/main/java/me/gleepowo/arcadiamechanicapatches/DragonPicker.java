package me.gleepowo.arcadiamechanicapatches;

// AP-ORIGIN-01 | See PATCHES.md for scope, tests and retirement criteria.

import com.cyberday1.neoorigins.api.origin.Origin;
import com.cyberday1.neoorigins.api.origin.Impact;
import com.cyberday1.neoorigins.screen.OriginSelectionPresenter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;
import java.util.*;

// A view-only row. It is never registered as a selectable server origin.
public final class DragonPicker {
    public static final ResourceLocation ROW = id("arcadia_dragon_picker");
    public static final ResourceLocation LAYER = id("origin");
    public static final List<ResourceLocation> FORMS = List.of(id("cave_dragon"), id("forest_dragon"), id("sea_dragon"));

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("neoorigins", path);
    }

    public static boolean enabled() {
        return ModList.get().isLoaded("dragonsurvival") && !Boolean.getBoolean("arcadia.disableDragonPicker");
    }

    public static Origin display() {
        return new Origin(ROW, List.of(), Items.DRAGON_EGG.getDefaultInstance(), Impact.HIGH, 18, false, false,
            Component.translatableWithFallback("arcadia.picker.dragon", "Dragon"),
            Component.translatableWithFallback("arcadia.picker.dragon.description",
                "Open Dragon Survival to choose a Cave, Forest or Sea Dragon and customize your body and appearance. Your species determines your abilities. Confirm your design to begin."),
            List.of(), Optional.empty(), List.of(), Optional.empty(), Optional.empty());
    }

    public interface Choices {
        Set<ResourceLocation> arcadia$forms();
    }

    public static boolean available(OriginSelectionPresenter presenter, ResourceLocation id) {
        return ((Choices) presenter).arcadia$forms().contains(id) && presenter.claimedBy(id) == null;
    }
}
