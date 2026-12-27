package net.kruzzikkron.montesiaresearch;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Investigaciones terminadas por equipo. */
public class TeamProgress extends SavedData {
    private final Map<UUID, Set<ResourceLocation>> done = new HashMap<>();

    public static TeamProgress get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new Factory<>(TeamProgress::new, TeamProgress::load), "montesiaresearch_progress");
    }

    public boolean has(UUID team, ResourceLocation research) {
        return done.getOrDefault(team, Set.of()).contains(research);
    }

    public void complete(UUID team, ResourceLocation research) {
        done.computeIfAbsent(team, k -> new HashSet<>()).add(research);
        setDirty();
    }

    public void reset(UUID team) {
        done.remove(team);
        setDirty();
    }

    public void copy(UUID from, UUID to) {
        done.put(to, new HashSet<>(done.getOrDefault(from, Set.of())));
        setDirty();
    }

    private static TeamProgress load(CompoundTag tag, HolderLookup.Provider registries) {
        TeamProgress progress = new TeamProgress();
        for (String team : tag.getAllKeys()) {
            Set<ResourceLocation> ids = new HashSet<>();
            for (Tag id : tag.getList(team, Tag.TAG_STRING)) ids.add(ResourceLocation.parse(id.getAsString()));
            progress.done.put(UUID.fromString(team), ids);
        }
        return progress;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        done.forEach((team, ids) -> {
            ListTag list = new ListTag();
            ids.forEach(id -> list.add(StringTag.valueOf(id.toString())));
            tag.put(team.toString(), list);
        });
        return tag;
    }
}
