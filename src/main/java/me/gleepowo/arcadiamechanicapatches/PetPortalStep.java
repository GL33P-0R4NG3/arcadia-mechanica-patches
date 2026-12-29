package me.gleepowo.arcadiamechanicapatches;

// AP-PORTAL-05 | See PATCHES.md for scope, tests and retirement criteria.

import java.util.function.BooleanSupplier;

public interface PetPortalStep {
    void arcadia$setPortalStep(BooleanSupplier step);
}
