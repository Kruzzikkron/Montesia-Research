package net.kruzzikkron.montesiaresearch;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public record Research(List<ResourceLocation> parents, List<ResourceLocation> recipes) {
    public static final Codec<Research> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceLocation.CODEC.listOf().optionalFieldOf("parents", List.of()).forGetter(Research::parents),
            ResourceLocation.CODEC.listOf().optionalFieldOf("recipes", List.of()).forGetter(Research::recipes)
    ).apply(i, Research::new));
}
