package me.gleepowo.arcadiamechanicapatches;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import qouteall.imm_ptl.core.commands.PortalCommand;
import qouteall.imm_ptl.core.portal.Portal;
import qouteall.imm_ptl.core.teleportation.ClientTeleportationManager;

// AP-PORTAL-11 | Only the temporary Immersive Portals F5 probe may look past
// its source-world obstruction. The real camera keeps vanilla collision.
public final class MountedPortalView {
    private MountedPortalView() {}
    public static Camera probe;

    static boolean mayExtend(double requested, double clipped, double toPortal) {
        return requested > clipped && requested <= 64 && clipped >= 0
            && toPortal >= 0 && toPortal < requested && toPortal <= clipped + 0.18;
    }

    static double safeDistance(double length, double obstacle) {
        return Math.min(length, Math.max(0.001, obstacle - 0.1));
    }

    public static boolean crosses(Camera camera, float requested, float clipped) {
        if (!(requested > clipped) || !Float.isFinite(requested) || requested > 64) return false;
        var player = Minecraft.getInstance().player;
        if (player == null || camera.getEntity() != player) return false;
        Vec3 pivot = camera.getPosition();
        Vec3 end = pivot.subtract(new Vec3(camera.getLookVector()).scale(requested));
        var hit = PortalCommand.raytracePortals(player.level(), pivot, end, true).orElse(null);
        if (hit == null || !hit.getFirst().isVisible() || !hit.getFirst().canTeleportEntity(player)) return false;
        // Never skip a wall in front of the portal. Vanilla tests eight slightly
        // offset rays, so allow a small difference at the aperture itself.
        if (!mayExtend(requested, clipped, pivot.distanceTo(hit.getSecond()))) return false;
        Vec3 eye = ClientTeleportationManager.getPlayerEyePos(camera.getPartialTickTime());
        return hit.getFirst().rayTrace(eye, end) != null;
    }

    public static Vec3 destination(Portal portal, Vec3 crossing, Vec3 endpoint) {
        Vec3 start = portal.transformPoint(crossing);
        Vec3 end = portal.transformPoint(endpoint);
        double length = start.distanceTo(end);
        if (!Double.isFinite(length) || length > 128) return null;
        if (length < 0.002) return end;
        Vec3 direction = end.subtract(start).scale(1.0 / length);
        // Trace only the segment beyond the opening, in destination coordinates.
        var hit = portal.getDestinationWorld().clip(new ClipContext(start.add(direction.scale(0.001)), end,
            ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, Minecraft.getInstance().player));
        if (hit.getType() != HitResult.Type.BLOCK) return end;
        return start.add(direction.scale(safeDistance(length, start.distanceTo(hit.getLocation()))));
    }
}
