package net.kruzzikkron.montesiaresearch;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Catálogo de investigaciones (datapack) y regla de bloqueo. */
public class ResearchManager extends SimpleJsonResourceReloadListener {
    public static final ResearchManager INSTANCE = new ResearchManager();

    private Map<ResourceLocation, Research> catalog = Map.of();

    private ResearchManager() {
        super(new Gson(), "montesia_research");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resources, ProfilerFiller profiler) {
        Map<ResourceLocation, Research> loaded = new HashMap<>();
        files.forEach((id, json) -> loaded.put(id, Research.CODEC.parse(JsonOps.INSTANCE, json)
                .getOrThrow(error -> new IllegalStateException(id + ": " + error))));
        Set<ResourceLocation> checked = new HashSet<>();
        loaded.keySet().forEach(id -> validate(id, loaded, new HashSet<>(), checked));
        catalog = Map.copyOf(loaded);
    }

    private static void validate(ResourceLocation id, Map<ResourceLocation, Research> all,
                                 Set<ResourceLocation> path, Set<ResourceLocation> checked) {
        if (checked.contains(id)) return;
        Research research = all.get(id);
        if (research == null) throw new IllegalStateException("No existe la investigación " + id);
        if (!path.add(id)) throw new IllegalStateException("Ciclo de padres en " + id);
        research.parents().forEach(parent -> validate(parent, all, path, checked));
        path.remove(id);
        checked.add(id);
    }

    public Map<ResourceLocation, Research> catalog() {
        return catalog;
    }

    /** Abierto por defecto. Si alguna investigación declara la receta, el equipo debe tener una de ellas. */
    public boolean canCraft(UUID playerId, ResourceLocation recipe) {
        var locking = catalog.entrySet().stream()
                .filter(e -> e.getValue().recipes().contains(recipe))
                .map(Map.Entry::getKey)
                .toList();
        if (locking.isEmpty()) return true;

        if (!FTBTeamsAPI.api().isManagerLoaded()) return false;
        var manager = FTBTeamsAPI.api().getManager();
        return manager.getTeamForPlayerID(playerId)
                .map(team -> {
                    var progress = TeamProgress.get(manager.getServer());
                    return locking.stream().anyMatch(id -> progress.has(team.getId(), id));
                })
                .orElse(false);
    }
}
