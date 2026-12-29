package me.gleepowo.arcadiamechanicapatches.mixin;

import net.magister.bookofdragons.entity.custom.dragon.HobgobblerEntity;
import net.magister.liberanimalium.fauna.api.AnimalHandle;
import net.magister.liberanimalium.fauna.behavior.Play;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// AP-AI-01 | DISABLED since 0.7.1 after reported play AI errors. Keep unregistered. See PATCHES.md.
@Mixin(value = Play.class, remap = false)
public abstract class PlayMovementEnhancementMixin {

    @Shadow
    private boolean tagGame;

    @Unique
    private static final float ARCADIA_WALK_SPEED = 1.1F;

    @Unique
    private static final float ARCADIA_RUN_SPEED = 2.2F;

    @Unique
    private static final long ARCADIA_RUN_TICKS = 40L;

    @Unique
    private static final long ARCADIA_WALK_TICKS = 50L;

    @Unique
    private boolean arcadia$enhanceMovement;

    @Unique
    private long arcadia$movementStart = Long.MIN_VALUE;

    @Unique
    private long arcadia$currentTick;

    @Inject(method = "tick", at = @At("HEAD"))
    private void arcadia$prepareMovement(
            AnimalHandle animal,
            net.magister.liberanimalium.fauna.behavior.MoveVerbs movement,
            long now,
            CallbackInfo ci
    ) {
        arcadia$enhanceMovement =
                tagGame && animal.entity() instanceof HobgobblerEntity;

        arcadia$currentTick = now;

        if (!arcadia$enhanceMovement) {
            arcadia$movementStart = Long.MIN_VALUE;
        } else if (arcadia$movementStart == Long.MIN_VALUE) {
            arcadia$movementStart = now;
        }
    }

    @ModifyArg(
            method = {"tease", "tagTick"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/magister/liberanimalium/fauna/behavior/MoveVerbs;back(Ljava/util/UUID;DDF)V"
            ),
            index = 3,
            require = 2
    )
    private float arcadia$modifyRetreatSpeed(float originalSpeed) {
        return arcadia$getPlaySpeed(originalSpeed);
    }

    @ModifyArg(
            method = "tagTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/magister/liberanimalium/fauna/behavior/MoveVerbs;display(Ljava/util/UUID;DDF)V"
            ),
            index = 3,
            require = 1
    )
    private float arcadia$modifyDisplaySpeed(float originalSpeed) {
        return arcadia$getPlaySpeed(originalSpeed);
    }

    @Unique
    private float arcadia$getPlaySpeed(float originalSpeed) {
        if (!arcadia$enhanceMovement) {
            return originalSpeed;
        }

        long cycleLength = ARCADIA_RUN_TICKS + ARCADIA_WALK_TICKS;

        long elapsed = Math.floorMod(
                arcadia$currentTick - arcadia$movementStart,
                cycleLength
        );

        return originalSpeed * (
                elapsed < ARCADIA_RUN_TICKS
                        ? ARCADIA_RUN_SPEED
                        : ARCADIA_WALK_SPEED
        );
    }

    @Inject(
            method = {"resetTag", "idle"},
            at = @At("HEAD")
    )
    private void arcadia$resetMovement(CallbackInfo ci) {
        arcadia$movementStart = Long.MIN_VALUE;
        arcadia$enhanceMovement = false;
    }
}
