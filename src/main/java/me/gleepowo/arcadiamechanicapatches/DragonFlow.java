package me.gleepowo.arcadiamechanicapatches;

// AP-ORIGIN-01 | See PATCHES.md for scope, tests and retirement criteria.

import by.dragonsurvivalteam.dragonsurvival.client.gui.screens.DragonAltarScreen;
import by.dragonsurvivalteam.dragonsurvival.client.gui.screens.dragon_editor.DragonEditorScreen;
import by.dragonsurvivalteam.dragonsurvival.network.client.ClientProxy;
import com.cyberday1.neoorigins.screen.OriginSelectionPresenter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import java.util.Objects;

// Only a picker-initiated session may send a NeoOrigins choice.
// Ordinary Dragon Survival altars, skin edits and commands stay independent.
public final class DragonFlow {
    private static DragonFlow active;
    static { NeoForge.EVENT_BUS.addListener(DragonFlow::tick); }

    private final Minecraft mc = Minecraft.getInstance();
    private final Object player = mc.player;
    private final Screen picker = mc.screen;
    private final OriginSelectionPresenter presenter;
    private final Runnable resume;
    private final Screen waiting = new Screen(Component.literal("Opening Dragon Survival")) {
        @Override public boolean isPauseScreen() { return false; }
        @Override public boolean shouldCloseOnEsc() { return false; }
        @Override public void render(net.minecraft.client.gui.GuiGraphics g, int x, int y, float tick) {
            g.drawCenteredString(font, title, width / 2, height / 2, 0xffffff);
        }
    };
    private final long deadline = System.nanoTime() + 15_000_000_000L;
    private Screen altar;
    private Screen editor;

    private DragonFlow(OriginSelectionPresenter presenter, Runnable resume) {
        this.presenter = presenter;
        this.resume = resume;
    }

    public static void open(OriginSelectionPresenter presenter, Runnable resume) {
        DragonFlow flow = new DragonFlow(presenter, resume);
        if (flow.player == null || flow.picker == null) return;
        if (DragonPicker.FORMS.stream().noneMatch(id -> DragonPicker.available(presenter, id))) {
            flow.mc.player.displayClientMessage(Component.literal("No dragon species is available."), false);
            return;
        }
        active = flow;
        // The normal NeoOrigins overlap guard defers an altar opened over a picker.
        flow.mc.setScreen(flow.waiting);
        ClientProxy.openDragonAltar();
    }

    public static boolean bindAltar(Screen screen) {
        DragonFlow f = active;
        if (f == null || f.mc.player != f.player || f.editor != null) return false;
        if (f.altar == null) f.altar = screen;
        return f.altar == screen;
    }

    private static ResourceLocation origin(ResourceLocation species) {
        if (species == null || !"dragonsurvival".equals(species.getNamespace())) return null;
        return ResourceLocation.fromNamespaceAndPath("neoorigins", species.getPath());
    }

    public static boolean allowed(ResourceLocation species) {
        ResourceLocation id = origin(species);
        return active != null && id != null && DragonPicker.available(active.presenter, id);
    }

    public static boolean editing(Screen screen) {
        DragonFlow f = active;
        if (f == null || f.altar == null || f.mc.player != f.player) return false;
        if (f.editor == null && f.mc.screen == screen) f.editor = screen;
        return f.editor == screen;
    }

    public static void finish(Screen screen, ResourceLocation species) {
        DragonFlow f = active;
        if (f == null || f.editor != screen || f.player != f.mc.player) return;
        active = null;
        // Dragon Survival has already queued its own SyncComplete / skin packets.
        f.presenter.select(Objects.requireNonNull(origin(species)));
        f.resume.run();
        if (!f.presenter.isDone() && f.mc.screen == null) f.mc.setScreen(f.picker);
    }

    private static void tick(ClientTickEvent.Post event) {
        DragonFlow f = active;
        if (f == null) return;
        Minecraft mc = f.mc;
        if (mc.player != f.player || mc.level == null || !mc.player.isAlive()) {
            active = null;
            return;
        }
        if (mc.screen == f.waiting && System.nanoTime() < f.deadline) return;
        if (mc.screen instanceof DragonAltarScreen && bindAltar(mc.screen)) return;
        if (mc.screen instanceof DragonEditorScreen && editing(mc.screen)) return;
        // Discard, Escape or timeout goes back without sending any origin selection.
        active = null;
        if (mc.screen == null || mc.screen == f.waiting) mc.setScreen(f.picker);
    }
}
