package me.gleepowo.arcadiamechanicapatches;

// AP-AFK-02 | See PATCHES.md for scope, tests and retirement criteria.

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContext;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.IContextAwareContainer;

// Loaded only when Sophisticated Backpacks is present.
final class PersonalBackpack {
    static boolean carried(AbstractContainerMenu menu) {
        return menu instanceof IContextAwareContainer backpack
            && personal(backpack.getBackpackContext().getType());
    }

    static boolean personal(BackpackContext.ContextType type) {
        return type == BackpackContext.ContextType.ITEM_BACKPACK
            || type == BackpackContext.ContextType.ITEM_SUB_BACKPACK;
    }
}
