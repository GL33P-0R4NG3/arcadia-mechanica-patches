package me.gleepowo.arcadiamechanicapatches;

// AP-MAGIC-03 | See PATCHES.md for scope, tests and retirement criteria.

import by.dragonsurvivalteam.dragonsurvival.common.capability.DragonStateProvider;
import com.luoyanyuchen.mentalmagic.inscription.InscriptionCircleBlockEntity;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;

public final class CircleTrace {
    public static final boolean ENABLED = Files.isRegularFile(Path.of("config", "arcadia-circle-debug.enabled"));
    private static BlockPos pending;
    private static int delay;
    private static Object dimension;
    private static int lines;
    static {
        if (ENABLED) System.out.println("[ArcadiaCircle] Client diagnostics enabled");
    }

    private static String item(ItemStack stack) {
        return stack.isEmpty() ? "empty" : BuiltInRegistries.ITEM.getKey(stack.getItem()) + "x" + stack.getCount();
    }

    private static String state(InscriptionCircleBlockEntity circle) {
        return "element=" + circle.element() + " offering=" + item(circle.getItem()) + " busy=" + circle.crafting;
    }

    public static void record(BlockPos pos, String stage) {
        if (!ENABLED) return;
        var mc = Minecraft.getInstance();
        if (!mc.isSameThread() || mc.level == null || mc.player == null || !mc.level.hasChunkAt(pos)
                || !(mc.level.getBlockEntity(pos) instanceof InscriptionCircleBlockEntity circle)) return;
        if (!pos.equals(pending)) {
            var p = mc.player;
            System.out.println("[ArcadiaCircle] " + state(circle) + " dragon=" + DragonStateProvider.isDragon(p)
                + " main=" + item(p.getMainHandItem()) + " off=" + item(p.getOffhandItem())
                + " sneak=" + p.isShiftKeyDown() + " using=" + p.isUsingItem() + " riding=" + p.isPassenger());
            lines = 0;
            pending = pos.immutable();
            dimension = mc.level.dimension();
            delay = 20;
        } else if (++lines >= 36) return;
        System.out.println("[ArcadiaCircle] " + stage);
    }

    @SubscribeEvent(priority=EventPriority.LOWEST, receiveCanceled=true)
    public static void mouse(InputEvent.MouseButton.Pre e) {
        if (!ENABLED || e.getAction()!=1 || e.getButton()!=1) return;
        var mc = Minecraft.getInstance();
        if (mc.screen == null && mc.hitResult instanceof BlockHitResult hit)
            record(hit.getBlockPos(), "right mouse canceled=" + e.isCanceled());
    }

    @SubscribeEvent(priority=EventPriority.LOWEST, receiveCanceled=true)
    public static void key(InputEvent.InteractionKeyMappingTriggered e) {
        if (ENABLED && e.isUseItem() && Minecraft.getInstance().hitResult instanceof BlockHitResult hit)
            record(hit.getBlockPos(), "use key " + e.getHand() + " canceled=" + e.isCanceled());
    }

    @SubscribeEvent(priority=EventPriority.LOWEST, receiveCanceled=true)
    public static void click(PlayerInteractEvent.RightClickBlock e) {
        if (ENABLED && e.getLevel().isClientSide && e.getEntity() == Minecraft.getInstance().player)
            record(e.getPos(), "right-click " + e.getHand() + " canceled=" + e.isCanceled()
                + " block=" + e.getUseBlock() + " item=" + e.getUseItem());
    }

    @SubscribeEvent(priority=EventPriority.LOWEST, receiveCanceled=true)
    public static void use(UseItemOnBlockEvent e) {
        if (ENABLED && e.getLevel().isClientSide && e.getPlayer() == Minecraft.getInstance().player)
            record(e.getPos(), "phase=" + e.getUsePhase() + " hand=" + e.getHand()
                + " stack=" + item(e.getItemStack()) + " canceled=" + e.isCanceled());
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        if (pending == null) return;
        var level = Minecraft.getInstance().level;
        if (level == null || level.dimension()!=dimension) pending = null;
        else if (--delay == 0) {
            System.out.println("[ArcadiaCircle] after 20 ticks: " +
                (level.hasChunkAt(pending) && level.getBlockEntity(pending) instanceof InscriptionCircleBlockEntity c
                    ? state(c) : "circle absent or unloaded"));
            pending = null;
        }
    }
}
