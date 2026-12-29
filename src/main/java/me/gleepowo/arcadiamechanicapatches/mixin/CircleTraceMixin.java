package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-MAGIC-03 | See PATCHES.md for scope, tests and retirement criteria.

import com.luoyanyuchen.mentalmagic.inscription.InscriptionCircleBlock;
import me.gleepowo.arcadiamechanicapatches.CircleTrace;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=InscriptionCircleBlock.class, remap=false)
abstract class CircleTraceMixin {
    @Inject(method="useItemOn", at=@At("RETURN"))
    private void arcadia$circleResult(ItemStack held, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<ItemInteractionResult> ci) {
        if (level.isClientSide && CircleTrace.ENABLED)
            CircleTrace.record(pos, "Mental Magic " + hand + " empty=" + held.isEmpty() + " result=" + ci.getReturnValue());
    }
}

@Mixin(ClientCommonPacketListenerImpl.class)
abstract class CircleSendMixin {
    @Inject(method="send", at=@At("RETURN"))
    private void arcadia$circleSend(Packet<?> packet, CallbackInfo ci) {
        if (packet instanceof ServerboundUseItemOnPacket use && CircleTrace.ENABLED)
            CircleTrace.record(use.getHitResult().getBlockPos(), "client send " + use.getHand()
                + " sequence=" + use.getSequence() + " face=" + use.getHitResult().getDirection());
    }
}
