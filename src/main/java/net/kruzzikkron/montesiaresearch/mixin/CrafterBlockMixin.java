package net.kruzzikkron.montesiaresearch.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.kruzzikkron.montesiaresearch.MontesiaResearch;
import net.kruzzikkron.montesiaresearch.ResearchManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CrafterBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/** Crafter automático de Minecraft: usa el equipo de quien lo colocó. Sin dueño, no fabrica lo bloqueado. */
@Mixin(CrafterBlock.class)
public class CrafterBlockMixin {
    @WrapOperation(method = "dispenseFrom", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/CrafterBlock;getPotentialResults(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/crafting/CraftingInput;)Ljava/util/Optional;"))
    private Optional<RecipeHolder<CraftingRecipe>> montesia$lock(
            Level level, CraftingInput input, Operation<Optional<RecipeHolder<CraftingRecipe>>> original,
            @Local(argsOnly = true) BlockPos pos) {
        BlockEntity crafter = level.getBlockEntity(pos);
        return original.call(level, input).filter(recipe -> crafter != null
                && ResearchManager.INSTANCE.canCraft(crafter.getData(MontesiaResearch.OWNER), recipe.id()));
    }
}
