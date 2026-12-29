package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-CLIENT-01 | See PATCHES.md for scope, tests and retirement criteria.

import java.util.function.Consumer;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = {"com.corosus.watut.PlayerStatusManagerClient", "com.corosus.watut.PlayerStatus"}, remap = false)
abstract class ParticleRemovalMixin {
    // Match either transformation order. The method reference avoids emitting
    // another direct Particle.remove invocation that the guard could rewrite.
    @Redirect(method = {"tickOtherPlayerClient", "resetParticles"}, require = 0, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/particle/Particle;remove()V"))
    private void arcadia_mechanica_patches$removeParticle(Particle particle) {
        Consumer<Particle> removeParticle = Particle::remove;
        removeParticle.accept(particle);
    }

    @Redirect(method = {"tickOtherPlayerClient", "resetParticles"}, require = 0, at = @At(value = "INVOKE",
        target = "Lcom/luoyanyuchen/mentalmagic/core/EntityRemovalGate;remove(Ljava/lang/Object;)V"))
    private void arcadia_mechanica_patches$restoreParticleCall(Object particle) {
        arcadia_mechanica_patches$removeParticle((Particle) particle);
    }
}
