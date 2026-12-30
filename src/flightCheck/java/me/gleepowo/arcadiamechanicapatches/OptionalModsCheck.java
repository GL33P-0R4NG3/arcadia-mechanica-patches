package me.gleepowo.arcadiamechanicapatches;

import java.util.List;
import java.util.Set;

public final class OptionalModsCheck {
    public static void main(String[] args) throws Exception {
        var common = Set.of("AfkSpawnMixin", "JoinBlockUseMixin", "ProtectedPlayerMixin");
        var names = Set.of(args);
        assert names.containsAll(common);
        assert !names.contains("PlayMovementEnhancementMixin") && !names.contains("PlayNavigationFixMixin");
        for (String name : names) {
            var required = PatchRequirements.required(name);
            assert PatchRequirements.applies(name, id -> false) == common.contains(name) : name;
            assert PatchRequirements.applies(name, required::contains) : name;
            for (String missing : required) {
                assert !PatchRequirements.applies(name, id -> !id.equals(missing)) : name + " / " + missing;
            }
        }
        assert PatchRequirements.applies("PortalMultipartMixin", "ip_aeronautics"::equals);
        assert PatchRequirements.applies("ProjectilePortalExitMixin", "ip_aeronautics"::equals);
        assert PatchRequirements.applies("FastPortalFlightMixin", "ip_aeronautics"::equals);
        assert !PatchRequirements.applies("MountedZoomMixin", "ip_aeronautics"::equals);
        assert PatchRequirements.applies("DragonCrouchMixin", "dragonsurvival"::equals);
        assert !PatchRequirements.applies("DragonInventoryButtonMixin", "dragonsurvival"::equals);

        // Reflect the same method signatures the subscriber scanner has to resolve.
        var loader = OptionalModsCheck.class.getClassLoader();
        for (String type : List.of("ArcadiaMechanicaPatches", "DragonSupport", "AfkProtection",
                "OriginProtection", "ClawOvergrowth", "DragonFormClient", "FlightSpawning",
                "JoinMovement", "JoinMovementClient", "PortalTrace", "PatchPlugin")) {
            Class.forName(OptionalModsCheck.class.getPackageName() + "." + type, false, loader)
                    .getDeclaredMethods();
        }
        System.out.println("Optional dependency checks passed for " + names.size() + " mixins and shared handlers");
    }
}
