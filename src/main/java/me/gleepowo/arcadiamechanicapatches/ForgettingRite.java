package me.gleepowo.arcadiamechanicapatches;

// AP-MAGIC-01 | See PATCHES.md for scope, tests and retirement criteria.

import com.luoyanyuchen.mentalmagic.data.ModAttachments;
import com.luoyanyuchen.mentalmagic.data.PlayerMagic;
import com.luoyanyuchen.mentalmagic.data.SpellElement;
import com.luoyanyuchen.mentalmagic.event.MagicEvents;
import com.luoyanyuchen.mentalmagic.inscription.InscriptionCircleBlockEntity;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class ForgettingRite {
    private record Request(InscriptionCircleBlockEntity circle, SpellElement element,
                           boolean resetDomain, int tick) {}
    private static final Map<ServerPlayer, Request> pending = new WeakHashMap<>();

    @SubscribeEvent
    public static void expire(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && !pending.isEmpty()) {
            Request request = pending.get(player);
            if (request != null && (player.tickCount - request.tick > 160 || request.circle.isRemoved())) {
                pending.remove(player);
            }
        }
    }

    private static boolean depends(SpellElement choice, SpellElement base) {
        return choice != null && (choice == base || choice.parts().map(p -> p.contains(base)).orElse(false));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void interact(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || event.getHand() != InteractionHand.MAIN_HAND || !player.isShiftKeyDown()
                || !player.mayBuild() || player.isSpectator() || !player.isAlive()
                || !(event.getLevel().getBlockEntity(event.getPos()) instanceof InscriptionCircleBlockEntity circle)
                || circle.crafting || !circle.getItem().isEmpty()) return;
        // A separate gesture prevents held sneak-use from committing a choice.
        Request prior = pending.get(player);
        int now = player.tickCount;
        boolean preview = event.getItemStack().is(Items.EMERALD);
        if (!preview && (!event.getItemStack().isEmpty() || !player.getOffhandItem().is(Items.EMERALD))) return;
        if (!preview && (prior == null || prior.circle != circle || now - prior.tick > 160)) return;
        SpellElement base = SpellElement.byId(circle.element());
        if (base == null || !base.isBase()) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        PlayerMagic magic = player.getData(ModAttachments.PLAYER_MAGIC);
        pending.remove(player);
        if (magic.ascended || magic.isAwakened(SpellElement.BLOOD)) {
            player.sendSystemMessage(Component.literal("The Rite of Forgetting cannot undo Blood or ascension."));
            return;
        }
        if (!magic.isAwakened(base)) {
            player.sendSystemMessage(Component.literal("You have not awakened " + base.getId() + "."));
            return;
        }
        if (magic.domainActive || magic.castRemaining > 0 || magic.castContinuing || magic.shieldActive()) {
            player.sendSystemMessage(Component.literal("End your domain, shield or active spell before the rite."));
            return;
        }
        boolean reset = depends(magic.domainA(), base) || depends(magic.domainB(), base);
        if (preview || prior.element != base
                || prior.resetDomain != reset || now - prior.tick > 160) {
            pending.put(player, new Request(circle, base, reset, now));
            player.sendSystemMessage(Component.literal("Rite of Forgetting — Forget " + base.getId()
                    + " for 1 emerald? Dependent magic will become unavailable."
                    + (reset ? " Your domain selection will reset." : "")
                    + " Swap the emerald into your offhand, then sneak and right-click again with an empty main hand within 8 seconds."));
            return;
        }
        magic.awakened.remove(base);
        magic.elements.remove(base);
        if (reset) {
            magic.domainA = "";
            magic.domainB = "";
            magic.domainSelectionSeen = false;
        }
        magic.refreshStorageBonus();
        player.getOffhandItem().consume(1, player);
        MagicEvents.syncTo(player, magic);
        player.sendSystemMessage(Component.literal("You forgot " + base.getId()
                + ". An awakening slot is free. Perform the usual awakening ritual to choose a new element."));
    }
}
