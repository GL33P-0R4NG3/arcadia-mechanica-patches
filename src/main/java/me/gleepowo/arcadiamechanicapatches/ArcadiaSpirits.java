package me.gleepowo.arcadiamechanicapatches;

// AP-MAGIC-02 | See PATCHES.md for scope, tests and retirement criteria.

import com.luoyanyuchen.mentalmagic.data.SpiritTable.SpiritDef;
import me.gleepowo.arcadiamechanicapatches.mixin.SpiritFactory;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

public final class ArcadiaSpirits {
    private ArcadiaSpirits() {}

    // Always use the same roster on both sides, independent of world and registry load order.
    public static void append(List<SpiritDef> definitions) {
        var existing = new HashMap<String, SpiritDef>();
        var ids = new HashSet<String>();
        for (SpiritDef d : definitions) {
            existing.put(d.entityId, d);
            ids.add(d.itemId);
        }
        var file = ArcadiaSpirits.class.getResourceAsStream("/arcadia-spirits.psv");
        try (var reader = new BufferedReader(new InputStreamReader(
                Objects.requireNonNull(file, "Missing Arcadia spirit roster"), StandardCharsets.UTF_8))) {
            for (String line; (line = reader.readLine()) != null;) {
                String[] row = line.split("[|]", -1);
                String entity = row[0];
                // Match the source mod roster without touching the entity registry during bootstrap.
                String namespace = entity.substring(0, entity.indexOf(':'));
                if (net.neoforged.fml.loading.LoadingModList.get().getModFileById(namespace) == null) continue;
                String item = "arcadia_" + entity.replace(':', '_') + "_spirit";
                if (existing.containsKey(entity) || !ids.add(item)) {
                    throw new IllegalStateException("Duplicate spirit for " + entity);
                }
                SpiritDef stats = Objects.requireNonNull(existing.get("minecraft:" + row[1]), row[1]);
                SpiritDef skin = Objects.requireNonNull(existing.get("minecraft:" + row[2]), row[2]);
                SpiritDef spirit = SpiritFactory.arcadia$make(item, entity, stats.archetype,
                        skin.color, skin.color2, skin.color3, stats.dmg, stats.cost, stats.speed,
                        stats.range, stats.abilityChance, stats.abilities.clone(),
                        Integer.parseInt(row[4]) / 100.0, Integer.parseInt(row[3]));
                definitions.add(spirit);
                existing.put(entity, spirit);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read Arcadia spirits", e);
        }
    }
}
