package me.gleepowo.arcadiamechanicapatches.mixin;

// AP-ORIGIN-01 | See PATCHES.md for scope, tests and retirement criteria.

import me.gleepowo.arcadiamechanicapatches.DragonPicker;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.resources.ResourceLocation;

import java.util.*;
import com.cyberday1.neoorigins.api.origin.OriginLayer;

@Pseudo
@Mixin(targets="com.cyberday1.neoorigins.screen.OriginSelectionPresenter", remap=false)
abstract class DragonRowsMixin implements DragonPicker.Choices {
    @Shadow public abstract OriginLayer currentLayer();
    @Unique private final Set<ResourceLocation> arcadia$eligible = new HashSet<>();
    @Override public Set<ResourceLocation> arcadia$forms() { return arcadia$eligible; }

    @Inject(method="buildRows", at=@At("HEAD"))
    private void arcadia$reset(CallbackInfo ci) { arcadia$eligible.clear(); }

    // Work after the normal availability/condition checks but before sorting and grouping.
    @Redirect(method="buildRows", at=@At(value="INVOKE", target="Ljava/util/List;add(Ljava/lang/Object;)Z"))
    private boolean arcadia$collapse(List<Object> rows, Object id) {
        if (!DragonPicker.FORMS.contains(id) || !DragonPicker.LAYER.equals(currentLayer().id()) || !DragonPicker.enabled())
            return rows.add(id);
        arcadia$eligible.add((ResourceLocation) id);
        return arcadia$eligible.size() == 1 && rows.add(DragonPicker.ROW);
    }

    @ModifyVariable(method="randomIdAmong", at=@At("HEAD"), argsOnly=true)
    private Collection<ResourceLocation> arcadia$excludePicker(Collection<ResourceLocation> candidates) {
        if (!candidates.contains(DragonPicker.ROW)) return candidates;
        List<ResourceLocation> copy = new ArrayList<>(candidates);
        copy.remove(DragonPicker.ROW);
        return copy;
    }

    @Inject(method="confirm", at=@At("HEAD"), cancellable=true)
    private void arcadia$neverSendPlaceholder(CallbackInfoReturnable<Boolean> ci) {
        if (DragonPicker.ROW.equals(selectedOriginId())) ci.setReturnValue(true);
    }
    @Shadow public abstract ResourceLocation selectedOriginId();
}
