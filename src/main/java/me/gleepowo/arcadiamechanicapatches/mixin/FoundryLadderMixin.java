package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-FOUNDRY-02 | See PATCHES.md for scope, tests and retirement criteria.

import java.util.Optional;
import me.gleepowo.arcadiamechanicapatches.LadderContact;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class FoundryLadderMixin {
    @Shadow private Optional<BlockPos> lastClimbablePos;

    @Inject(method = "onClimbable", at = @At("RETURN"), cancellable = true)
    private void arcadia$checkRecess(CallbackInfoReturnable<Boolean> result) {
        if (result.getReturnValueZ() || !((Object) this instanceof Player player)
                || player.isSpectator() || player.isPassenger() || player.noPhysics) return;
        AABB box = player.getBoundingBox();
        BlockPos pos = arcadia$face(player, Direction.NORTH, box.maxZ, box.minX, box.maxX);
        if (pos == null) pos = arcadia$face(player, Direction.SOUTH, box.minZ, box.minX, box.maxX);
        if (pos == null) pos = arcadia$face(player, Direction.WEST, box.maxX, box.minZ, box.maxZ);
        if (pos == null) pos = arcadia$face(player, Direction.EAST, box.minX, box.minZ, box.maxZ);
        if (pos != null) {
            lastClimbablePos = Optional.of(pos);
            result.setReturnValue(true);
        }
    }

    @Unique
    private static BlockPos arcadia$face(Player player, Direction facing, double edge, double min, double max) {
        int cell = LadderContact.block(edge, facing == Direction.NORTH || facing == Direction.WEST);
        if (cell == LadderContact.NONE) return null;
        boolean alongX = facing.getAxis() == Direction.Axis.Z;
        int last = LadderContact.last(max);
        var cursor = new BlockPos.MutableBlockPos();
        for (int i = LadderContact.first(min); i <= last; i++) {
            cursor.set(alongX ? i : cell, player.getBlockY(), alongX ? cell : i);
            var level = player.level();
            if (!level.hasChunkAt(cursor)) continue;
            var state = level.getBlockState(cursor);
            if (!state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                    || state.getValue(BlockStateProperties.HORIZONTAL_FACING) != facing) continue;
            var id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
            if (LadderContact.matches(id.getNamespace(), id.getPath())) return cursor.immutable();
        }
        return null;
    }
}
