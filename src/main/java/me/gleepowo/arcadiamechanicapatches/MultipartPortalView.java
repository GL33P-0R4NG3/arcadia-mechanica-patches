package me.gleepowo.arcadiamechanicapatches;

// AP-PORTAL-02 | See PATCHES.md for integration scope and removal checks.

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import qouteall.imm_ptl.core.IPGlobal;
import qouteall.imm_ptl.core.compat.iris_compatibility.IrisInterface;
import qouteall.imm_ptl.core.ducks.IEEntity;
import qouteall.imm_ptl.core.portal.Mirror;
import qouteall.imm_ptl.core.portal.Portal;

/** Client-only visual contacts. Never attach a synthetic collision to a physical entity. */
public final class MultipartPortalView {
    public static final WeakHashMap<Entity, WeakReference<Portal>> CONTACTS = new WeakHashMap<>();

    private MultipartPortalView() {}

    public static boolean enabled() {
        return IPGlobal.correctCrossPortalEntityRendering && IPGlobal.enableClippingMechanism
            && !IrisInterface.invoker.isRenderingShadowMap();
    }

    public static Portal contact(Entity parent) {
        WeakReference<Portal> ref = CONTACTS.get(parent);
        Portal portal = ref == null ? null : ref.get();
        if (portal == null || portal.isRemoved() || parent.isRemoved()
            || parent.level() != portal.level() || !portal.isVisible()) return null;
        return portal;
    }

    public static void tick(Entity parent, boolean nativeProjection) {
        if (parent instanceof PartEntity<?> || parent instanceof Portal || !parent.level().isClientSide()) return;
        IEntityExtension ext = (IEntityExtension) parent;
        if (!ext.isMultipartEntity()) {
            if (!CONTACTS.isEmpty()) CONTACTS.remove(parent);
            return;
        }
        CONTACTS.remove(parent);
        if (!IPGlobal.correctCrossPortalEntityRendering || !IPGlobal.enableClippingMechanism
            || parent.isRemoved() || !parent.isAlive()) return;
        IEEntity collision = (IEEntity) parent;
        // Leave the native path alone if it already tracks the root.
        if (nativeProjection && collision.ip_isCollidingWithPortal()) return;
        PartEntity<?>[] parts = ext.getParts();
        if (parts == null || parts.length == 0) return;
        AABB bounds = parent.getBoundingBox();
        boolean any = false;
        for (PartEntity<?> part : parts) {
            if (!usable(parent, part)) continue;
            bounds = bounds.minmax(part.getBoundingBox());
            any = true;
        }
        if (!any) return;
        Portal best = null;
        double nearest = Double.POSITIVE_INFINITY;
        Vec3 center = parent.getBoundingBox().getCenter();
        for (Portal portal : parent.level().getEntitiesOfClass(Portal.class, bounds.inflate(0.03))) {
            if (portal instanceof Mirror || !portal.isVisible() || !portal.isTeleportable()
                || portal.getDestDim() == null || portal.getInnerClipping() == null) continue;
            // Paired portals occupy the same plane. Only project from the body's side.
            double distance = portal.getDistanceToPlane(center);
            if (distance < 0 || distance >= nearest) continue;
            if (!touches(portal, center, parent.getBoundingBox())) {
                boolean hit = false;
                for (PartEntity<?> part : parts) {
                    if (usable(parent, part) && touches(portal, center, part.getBoundingBox())) {
                        hit = true;
                        break;
                    }
                }
                if (!hit) continue;
            }
            nearest = distance;
            best = portal;
        }
        if (best != null) CONTACTS.put(parent, new WeakReference<>(best));
    }

    /** Include limbs in the projected visibility test without growing the actual hitbox. */
    public static AABB projectionBounds(Entity parent, Portal portal, AABB original) {
        if (!((IEntityExtension) parent).isMultipartEntity()) return original;
        PartEntity<?>[] parts = ((IEntityExtension) parent).getParts();
        if (parts == null) return original;
        AABB bounds = parent.getBoundingBox();
        for (PartEntity<?> part : parts) {
            if (usable(parent, part)) bounds = bounds.minmax(part.getBoundingBox());
        }
        return original.minmax(qouteall.q_misc_util.Helper.transformBox(bounds, portal::transformPoint));
    }

    private static boolean usable(Entity parent, PartEntity<?> part) {
        // Ignore parts that have not yet been positioned after spawn or a dimension switch.
        return part != null && !part.isRemoved() && part.getParent() == parent
            && part.level() == parent.level() && part.distanceToSqr(parent) <= 64 * 64;
    }

    private static boolean touches(Portal portal, Vec3 root, AABB box) {
        Vec3 n = portal.getNormal();
        Vec3 point = box.getCenter();
        double d = portal.getDistanceToPlane(point);
        double radius = PortalPartGeometry.radius(n.x, n.y, n.z,
            box.getXsize(), box.getYsize(), box.getZsize());
        // A narrow neck or tail can span the opening between two disjoint hitboxes.
        if (d < 0 && portal.rayTrace(root, point) != null) return true;
        if (!PortalPartGeometry.straddles(d, radius)) return false;
        Vec3 plane = point.subtract(n.scale(d));
        return portal.rayTrace(plane.add(n), plane.subtract(n)) != null;
    }
}
