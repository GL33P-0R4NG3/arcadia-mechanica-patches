package me.gleepowo.arcadiamechanicapatches.mixin;

import net.magister.liberanimalium.fauna.api.AnimalHandle;
import net.magister.liberanimalium.fauna.behavior.MoveVerbs;
import net.magister.liberanimalium.fauna.behavior.Play;
import net.magister.liberanimalium.fauna.core.PairSession;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// AP-AI-02 | DISABLED since 0.7.1 after reported play AI errors. Keep unregistered. See PATCHES.md.
@Mixin(value = Play.class, remap = false)
public abstract class PlayNavigationFixMixin {

    @Shadow
    private double hopTarget;

    @Shadow
    private long lookUntil;

    @Shadow
    private boolean legging;

    @Shadow
    private Vec3 estimate;

    @Shadow
    protected abstract void end(
            AnimalHandle animal,
            MoveVerbs movement,
            long now,
            boolean played
    );

    @Unique
    private static final long ARCADIA_RECOVERY_TICKS = 60L;

    @Unique
    private static final long ARCADIA_TIMEOUT_TICKS = 120L;

    @Unique
    private static final double ARCADIA_MIN_MOVEMENT_SQUARED = 0.04;

    @Unique
    private Vec3 arcadia$lastPosition;

    @Unique
    private long arcadia$lastProgressTick;

    @Unique
    private long arcadia$lastCheckTick = Long.MIN_VALUE;

    @Unique
    private boolean arcadia$recoveryAttempted;

    @Inject(
            method = "tease",
            at = @At("HEAD"),
            cancellable = true
    )
    private void arcadia$checkTeaseMovement(
            AnimalHandle animal,
            MoveVerbs movement,
            long now,
            PairSession session,
            CallbackInfo ci
    ) {
        if (Double.isNaN(hopTarget)
                || estimate == null
                || (lookUntil != Long.MIN_VALUE && now < lookUntil)
                || animal.bodyPosition().distanceTo(estimate) >= hopTarget) {

            arcadia$resetWatchdog();
            return;
        }

        if (arcadia$checkMovement(animal, movement, now)) {
            ci.cancel();
        }
    }

    @Inject(
            method = "tagTick",
            at = @At("HEAD"),
            cancellable = true
    )
    private void arcadia$checkTagMovement(
            AnimalHandle animal,
            MoveVerbs movement,
            long now,
            double tagDistance,
            double distance,
            CallbackInfo ci
    ) {
        if (!legging || distance >= tagDistance * 3.75) {
            arcadia$resetWatchdog();
            return;
        }

        if (arcadia$checkMovement(animal, movement, now)) {
            ci.cancel();
        }
    }

    @Unique
    private boolean arcadia$checkMovement(
            AnimalHandle animal,
            MoveVerbs movement,
            long now
    ) {
        Vec3 position = animal.bodyPosition();

        if (arcadia$lastPosition == null
                || now < arcadia$lastCheckTick
                || now - arcadia$lastCheckTick > 20L) {

            arcadia$resetWatchdog();
            arcadia$lastPosition = position;
            arcadia$lastProgressTick = now;
        }

        arcadia$lastCheckTick = now;

        if (position.distanceToSqr(arcadia$lastPosition)
                >= ARCADIA_MIN_MOVEMENT_SQUARED) {

            arcadia$lastPosition = position;
            arcadia$lastProgressTick = now;
            arcadia$recoveryAttempted = false;
            return false;
        }

        long stuckTicks = now - arcadia$lastProgressTick;

        if (stuckTicks >= ARCADIA_TIMEOUT_TICKS) {
            movement.stop();
            end(animal, movement, now, false);
            arcadia$resetWatchdog();
            return true;
        }

        if (stuckTicks >= ARCADIA_RECOVERY_TICKS
                && !arcadia$recoveryAttempted) {

            movement.unstick();
            arcadia$recoveryAttempted = true;
            return true;
        }

        return false;
    }

    @Inject(
            method = {"resetTag", "idle"},
            at = @At("HEAD")
    )
    private void arcadia$clearWatchdog(CallbackInfo ci) {
        arcadia$resetWatchdog();
    }

    @Unique
    private void arcadia$resetWatchdog() {
        arcadia$lastPosition = null;
        arcadia$lastProgressTick = 0L;
        arcadia$lastCheckTick = Long.MIN_VALUE;
        arcadia$recoveryAttempted = false;
    }
}
