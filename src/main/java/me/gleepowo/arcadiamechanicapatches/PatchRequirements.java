package me.gleepowo.arcadiamechanicapatches;

import java.util.List;
import java.util.function.Predicate;

// AP-CORE-01 | Keep optional class references out of early Mixin discovery.
final class PatchRequirements {
    static boolean applies(String name, Predicate<String> present) {
        return required(name).stream().allMatch(present);
    }

    static List<String> required(String name) {
        return switch (name) {
            case "AfkSpawnMixin", "JoinBlockUseMixin", "ProtectedPlayerMixin" ->
                List.of();
            case "SpiritFactory", "SpiritTableMixin" ->
                List.of("mentalmagic");
            case "PossessorBoundsMixin", "PossessorTargetMixin" ->
                List.of("playabledragons");
            case "PossessorCastMixin", "PossessorAbilityMixin" ->
                List.of("playabledragons", "dragonsurvival");
            case "DragonCrouchMixin" ->
                List.of("dragonsurvival");
            case "DragonInventoryButtonMixin", "CircleTraceMixin", "CircleSendMixin" ->
                List.of("dragonsurvival", "mentalmagic");
            case "DragonActivationMixin", "DragonPowerMixin" ->
                List.of("neoorigins", "playabledragons");
            case "DragonRowsMixin", "DragonAltarMixin", "DragonDisplayMixin", "DragonSelectionMixin", "DragonEditorMixin" ->
                List.of("neoorigins", "dragonsurvival");
            case "OriginProtectionMixin" ->
                List.of("neoorigins");
            case "BarebackDragonMixin" ->
                List.of("bookofdragons", "faunaengine");
            case "FoundryCircleMixin" ->
                List.of("modernfoundry", "mentalmagic");
            case "FoundryLadderMixin" ->
                List.of("modernfoundry");
            case "AetherConversionMixin" ->
                List.of("aether", "ip_aeronautics");
            case "PortalMultipartMixin", "PetPortalStepMixin", "MultipartPortalRenderMixin",
                "ProjectilePortalExitMixin", "FastPortalFlightMixin", "NetherFrameMixin", "PortalLavaMixin",
                "DeadPlayerChunkTrackingMixin" ->
                List.of("ip_aeronautics");
            case "FaunaPortalCameraMixin", "FaunaGroundAccess", "MountedPortalViewMixin", "MountedZoomMixin" ->
                List.of("ip_aeronautics", "faunaengine");
            case "ParticularConfigMixin" ->
                List.of("particular");
            case "ParticleRemovalMixin" ->
                List.of("watut", "mentalmagic");
            case "SodiumAccessoriesCompatMixin" ->
                List.of("sodium", "accessories");
            default -> throw new IllegalArgumentException("Unclassified Arcadia mixin " + name);
        };
    }
}
