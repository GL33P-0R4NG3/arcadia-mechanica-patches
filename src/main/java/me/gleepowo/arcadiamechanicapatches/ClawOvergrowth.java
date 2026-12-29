package me.gleepowo.arcadiamechanicapatches;

// AP-FOUNDRY-03 | See PATCHES.md for scope, tests and retirement criteria.

import by.dragonsurvivalteam.dragonsurvival.common.capability.DragonStateProvider;
import by.dragonsurvivalteam.dragonsurvival.registry.attachments.ClawInventoryData;
import modernmods.modernfoundry.library.modifiers.ModifierHooks;
import modernmods.modernfoundry.library.modifiers.modules.capacity.OverslimeModule;
import modernmods.modernfoundry.library.tools.item.IModifiable;
import modernmods.modernfoundry.library.tools.nbt.ToolStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = "arcadia_mechanica_patches")
public final class ClawOvergrowth {
    @SubscribeEvent
    public static void afterTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0
                || !player.isAlive() || player.isSpectator()) return;
        if (ModList.get().isLoaded("dragonsurvival") && ModList.get().isLoaded("modernfoundry"))
            Integration.tick(player);
    }

    // Isolate references to the two optional mods from event subscriber loading.
    static final class Integration {
        static void tick(ServerPlayer player) {
            if (!DragonStateProvider.isDragon(player)) return;
            var claws = ClawInventoryData.getData(player);
            var inventory = claws.getContainer();
            boolean changed = false;
            for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
                ItemStack stack = inventory.getItem(slot);
                // Dragon Survival temporarily moves tools to the hand during use.
                if (stack.isEmpty() || stack == player.getMainHandItem() || stack == player.getOffhandItem()
                        || stack == player.getUseItem() || !(stack.getItem() instanceof IModifiable)) continue;
                var tool = ToolStack.from(stack);
                for (var entry : tool.getModifierList()) {
                    if (!"modernfoundry:overgrowth".equals(entry.getId().toString())) continue;
                    int before = OverslimeModule.INSTANCE.getAmount(tool);
                    // Delegate capacity, level, conditions and RNG to Foundry. No unrelated inventory effects.
                    entry.getHook(ModifierHooks.INVENTORY_TICK)
                        .onInventoryTick(tool, entry, player.level(), player, slot, false, false, stack);
                    if (OverslimeModule.INSTANCE.getAmount(tool) != before) {
                        tool.updateStack(stack);
                        changed = true;
                    }
                    break;
                }
            }
            if (changed) {
                inventory.setChanged();
                claws.sync(player);
            }
        }
    }
}
