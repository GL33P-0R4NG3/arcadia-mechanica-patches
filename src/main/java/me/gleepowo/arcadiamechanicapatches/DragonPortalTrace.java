package me.gleepowo.arcadiamechanicapatches;

// AP-PORTAL-07 | See PATCHES.md for scope, tests and retirement criteria.

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import net.magister.bookofdragons.entity.custom.dragon.HobgobblerEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import qouteall.imm_ptl.core.portal.Portal;

/** Temporary server-side diagnostics. Never keep a level or a dragon alive. */
public final class DragonPortalTrace {
    private static final Logger LOG = LoggerFactory.getLogger(DragonPortalTrace.class);
    private static final boolean ENABLED = DragonSupport.BOOK && ModList.get().isLoaded("ip_aeronautics")
        && !Boolean.getBoolean("arcadia.disablePortalTrace");
    private static final Map<Entity, Sample> samples = new WeakHashMap<>();
    private static volatile int left = 600;
    static {
        if (ENABLED) LOG.debug("[ArcadiaPortal] Hobgobbler tracing enabled (600 lines)");
    }
    private static final class Sample {
        Vec3 last;
        int lastLine = -100, lastCheck = -100;
    }

    @SubscribeEvent
    public static void afterTick(EntityTickEvent.Post tick) {
        if (ENABLED && left > 0 && tick.getEntity() instanceof HobgobblerEntity dragon
                && LOG.isDebugEnabled() && dragon.level() instanceof ServerLevel level) {
            Probe.observe(dragon, level);
        }
    }

    public static void event(Entity entity, Object portal, String stage) {
        if (ENABLED && left > 0 && entity instanceof HobgobblerEntity dragon
                && LOG.isDebugEnabled() && dragon.level() instanceof ServerLevel) Probe.log(dragon, portal, stage);
    }

    public static void check(Entity entity, Object portal, boolean accepted) {
        if (ENABLED && left > 0 && entity instanceof HobgobblerEntity dragon
                && LOG.isDebugEnabled() && dragon.level() instanceof ServerLevel) Probe.check(dragon, portal, accepted);
    }

    private static synchronized Sample sample(Entity entity) {
        return samples.computeIfAbsent(entity, ignored -> new Sample());
    }

    private static synchronized void write(String line) {
        if (left <= 0) return;
        LOG.debug("[ArcadiaPortal] {}", line);
        if (--left == 0) LOG.debug("[ArcadiaPortal] Trace cap reached. Restart to rearm.");
    }

    // Keep optional IPR types out of the event subscriber's method signatures.
    private static final class Probe {
        static void observe(HobgobblerEntity mob, ServerLevel level) {
            Sample s = sample(mob);
            Vec3 eye = mob.getEyePosition();
            Vec3 previous = s.last;
            s.last = eye;
            boolean moving = previous != null && previous.distanceToSqr(eye) > 0.000001;
            if (!moving && mob.tickCount - s.lastLine < 100) return;
            if (!moving && mob.tickCount % 10 != 0) return;
            var portals = level.getEntitiesOfClass(Portal.class, mob.getBoundingBox().inflate(1.5));
            for (Portal portal : portals) {
                double d = portal.getDistanceToPlane(eye);
                double old = previous == null ? d : portal.getDistanceToPlane(previous);
                boolean crossed = old > 0 && d <= 0;
                if (!crossed && (d < 0 || old < 0 || mob.tickCount - s.lastLine < 10)) continue;
                log(mob, portal, (crossed ? "PLANE_CROSS" : "NEAR") + " priorEye=" + xyz(previous));
                s.lastLine = mob.tickCount;
                return;
            }
            if (portals.isEmpty() && mob.tickCount - s.lastLine >= 20
                    && BuiltInRegistries.BLOCK.getKey(mob.getInBlockState().getBlock()).getPath().contains("portal")) {
                log(mob, null, "PORTAL_BLOCK_NO_ENTITY");
                s.lastLine = mob.tickCount;
            }
        }

        static void check(HobgobblerEntity mob, Object source, boolean accepted) {
            if (!(source instanceof Portal portal)) return;
            Sample s = sample(mob);
            double a = portal.getDistanceToPlane(mob.getEyePosition(0));
            double b = portal.getDistanceToPlane(mob.getEyePosition(1));
            if (!accepted && s.lastCheck == mob.tickCount && !(a > 0 && b <= 0)) return;
            if (!accepted && !(a > 0 && b <= 0)
                    && (Math.abs(b) > 1.5 || mob.tickCount - s.lastCheck < 100)) return;
            s.lastCheck = mob.tickCount;
            log(mob, portal, "CHECK=" + accepted);
        }

        static String xyz(Vec3 v) {
            return v == null ? "-" : String.format(Locale.ROOT, "%.4f,%.4f,%.4f", v.x, v.y, v.z);
        }

        static void log(HobgobblerEntity mob, Object source, String stage) {
            String detail = "";
            if (source instanceof Portal p) {
                detail = " portal=" + p.getId() + " dest=" + p.getDestDim().location();
                if (p.level() == mob.level()) {
                    detail += String.format(Locale.ROOT, " plane=%.4f->%.4f",
                        p.getDistanceToPlane(mob.getEyePosition(0)), p.getDistanceToPlane(mob.getEyePosition(1)));
                }
            }
            write("tick=" + mob.level().getGameTime() + " " + stage + " uuid=" + mob.getUUID()
                + " id=" + mob.getId() + " dim=" + mob.level().dimension().location()
                + " pos=" + xyz(mob.position()) + " eye=" + xyz(mob.getEyePosition())
                + " velocity=" + xyz(mob.getDeltaMovement()) + " ground=" + mob.onGround()
                + " order=" + mob.order() + " mode=" + mob.currentMode() + detail);
        }
    }
}
