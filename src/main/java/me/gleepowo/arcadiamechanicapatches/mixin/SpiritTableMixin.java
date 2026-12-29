package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-MAGIC-02 | See PATCHES.md for scope, tests and retirement criteria.

import com.luoyanyuchen.mentalmagic.data.SpiritTable;
import com.luoyanyuchen.mentalmagic.data.SpiritTable.SpiritDef;
import me.gleepowo.arcadiamechanicapatches.ArcadiaSpirits;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SpiritTable.class, remap = false)
abstract class SpiritTableMixin {
    // Before Mental Magic builds either lookup map or its deferred item registry.
    @Inject(method = "build()Ljava/util/List;", at = @At("RETURN"))
    private static void arcadia$register(CallbackInfoReturnable<List<SpiritDef>> result) {
        ArcadiaSpirits.append(result.getReturnValue());
    }
}
