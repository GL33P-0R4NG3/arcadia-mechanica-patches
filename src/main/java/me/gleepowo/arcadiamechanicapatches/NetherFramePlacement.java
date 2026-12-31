package me.gleepowo.arcadiamechanicapatches;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import qouteall.imm_ptl.core.portal.custom_portal_gen.PortalGenInfo;
import qouteall.imm_ptl.core.portal.nether_portal.BlockPortalShape;
import qouteall.imm_ptl.core.portal.nether_portal.NetherPortalGeneration;
import qouteall.q_misc_util.my_util.IntBox;

import java.util.HashMap;
import java.util.Map;

// AP-PORTAL-13 | Preflight only. Immersive Portals still creates the frame and portal blocks.
public final class NetherFramePlacement {
    private static final Logger LOG = LoggerFactory.getLogger("ArcadiaNetherFrame");

    private NetherFramePlacement() {}

    public static PortalGenInfo choose(ServerLevel level, BlockPos mapped, ServerLevel source,
            BlockPortalShape shape, ServerPlayer player) {
        if (!level.getServer().isSameThread()) {
            LOG.warn("Declined off-thread Nether placement at {}", mapped);
            return null;
        }
        BlockPos size = shape.totalAreaBox.getSize();
        // Suppress the upstream creative fallback, which uses mapped Y even when negative.
        IntBox box = NetherPortalGeneration.findAirCubePlacement(level, mapped, shape.axis, size, false);
        var check = new Check(level, shape);
        if (box != null && !check.fits(box.l, NetherFrame.Mode.AIR)) box = null;
        boolean survival = player.gameMode.getGameModeForPlayer() == GameType.SURVIVAL
                && !Boolean.getBoolean("arcadia.disableSurvivalNetherFallback");
        if (box == null && shape.axis != Direction.Axis.Y && (player.isCreative() || survival)) {
            // AP-PORTAL-14 | Reuse a complete, inactive rim before cutting another plane.
            for (var mode : new NetherFrame.Mode[]{NetherFrame.Mode.REUSE, NetherFrame.Mode.CARVE}) {
                var base = NetherFrame.find(mapped.getX(), mapped.getY(), mapped.getZ(),
                        size.getX(), size.getY(), size.getZ(), level.getMinBuildHeight(), check.roof,
                        b -> check.fits(new BlockPos(b.x(), b.y(), b.z()), mode));
                if (base == null) continue;
                box = IntBox.fromBasePointAndSize(new BlockPos(base.x(), base.y(), base.z()), size);
                LOG.info("Selected {} for Nether frame {} to {}", mode, box.l, box.h);
                break;
            }
        }
        if (box == null) {
            player.displayClientMessage(Component.literal("No suitable Nether exit. Try building a matching frame first."), true);
            return null;
        }
        return new PortalGenInfo(source.dimension(), level.dimension(), shape, shape.getShapeWithMovedTotalAreaBox(box));
    }

    private static final class Check {
        private final ServerLevel level;
        private final BlockPortalShape shape;
        private final int roof;
        private final Map<ChunkPos, Boolean> usable = new HashMap<>();

        Check(ServerLevel level, BlockPortalShape shape) {
            this.level = level;
            this.shape = shape;
            roof = Math.min(level.getMaxBuildHeight(), level.getMinBuildHeight() + level.dimensionType().logicalHeight());
        }

        boolean fits(BlockPos base, NetherFrame.Mode mode) {
            BlockPos delta = base.subtract(shape.totalAreaBox.l);
            for (BlockPos p : shape.frameAreaWithCorner) if (!replaceable(p.offset(delta), mode, true)) return false;
            for (BlockPos p : shape.area) if (!replaceable(p.offset(delta), mode, false)) return false;
            return true;
        }

        private boolean replaceable(BlockPos pos, NetherFrame.Mode mode, boolean rim) {
            if (pos.getY() < level.getMinBuildHeight() || pos.getY() >= roof
                    || !level.getWorldBorder().isWithinBounds(pos)
                    || !usable.computeIfAbsent(new ChunkPos(pos), this::available)) return false;
            var state = level.getBlockState(pos);
            boolean lava = state.is(Blocks.LAVA);
            if (state.hasBlockEntity() || (!lava && !state.getFluidState().isEmpty())) return false;
            boolean terrain = mode == NetherFrame.Mode.CARVE && NetherFrame.terrain(
                    BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
            return mode.accepts(rim, state.isAir(), lava, state.is(Blocks.OBSIDIAN), terrain);
        }

        private boolean available(ChunkPos chunk) {
            if (!level.hasChunk(chunk.x, chunk.z)) return false;
            if (!ModList.get().isLoaded("openpartiesandclaims")) return true;
            try {
                return Claims.unclaimed(level, chunk);
            } catch (RuntimeException | LinkageError failure) {
                LOG.warn("Cannot verify Nether claim at {}, skipping chunk", chunk, failure);
                return false;
            }
        }
    }

    // Isolate optional API linkage so hosts without OPAC can still create portals.
    private static final class Claims {
        static boolean unclaimed(ServerLevel level, ChunkPos chunk) {
            return xaero.pac.common.server.api.OpenPACServerAPI.get(level.getServer())
                    .getServerClaimsManager().get(level.dimension().location(), chunk) == null;
        }
    }
}
