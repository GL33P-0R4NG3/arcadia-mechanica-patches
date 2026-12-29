package me.gleepowo.arcadiamechanicapatches;

// AP-AFK-02 | See PATCHES.md for scope, tests and retirement criteria.

import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

// No player ID or state supplied by the client. This can only drop the sender's login shield.
public record JoinMovement() implements CustomPacketPayload {
    public static final JoinMovement INSTANCE = new JoinMovement();
    public static final Type<JoinMovement> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(
            "arcadia_mechanica_patches", "join_movement"));

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToServer(TYPE, StreamCodec.unit(INSTANCE), (packet, context) -> {
            if (context.player() instanceof ServerPlayer player) AfkProtection.moved(player);
        });
    }

    @Override public Type<JoinMovement> type() { return TYPE; }
}
