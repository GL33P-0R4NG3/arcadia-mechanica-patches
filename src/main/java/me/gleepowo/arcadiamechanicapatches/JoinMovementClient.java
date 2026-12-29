package me.gleepowo.arcadiamechanicapatches;

// AP-AFK-02 | See PATCHES.md for scope, tests and retirement criteria.

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

@EventBusSubscriber(modid="arcadia_mechanica_patches", value=Dist.CLIENT)
public final class JoinMovementClient {
    private static boolean waiting;

    @SubscribeEvent
    public static void login(ClientPlayerNetworkEvent.LoggingIn event) { waiting = true; }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) { waiting = false; }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (!waiting) return;
        var mc = Minecraft.getInstance();
        var connection = mc.getConnection();
        if (connection == null || mc.player == null || mc.screen != null || mc.getOverlay() != null
                || !mc.isWindowActive() || !mc.player.isAlive()) return;
        var keys = mc.options;
        var input = mc.player.input;
        if (!(keys.keyUp.isDown() || keys.keyDown.isDown() || keys.keyLeft.isDown()
                || keys.keyRight.isDown() || keys.keyJump.isDown()
                || (input != null && (input.forwardImpulse != 0 || input.leftImpulse != 0 || input.jumping)))) return;
        waiting = false;
        if (connection.getConnection().isMemoryConnection() || NetworkRegistry.hasChannel(connection, JoinMovement.TYPE.id()))
            PacketDistributor.sendToServer(JoinMovement.INSTANCE);
    }
}
