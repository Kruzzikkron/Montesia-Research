package net.kruzzikkron.montesiaresearch.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.kruzzikkron.montesiaresearch.ResearchManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Mesa de crafteo y cuadrícula 2x2 del inventario. */
@Mixin(CraftingMenu.class)
public class CraftingMenuMixin {
    @WrapOperation(method = "slotChangedCraftingGrid", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/ResultContainer;setRecipeUsed(Lnet/minecraft/world/level/Level;Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/item/crafting/RecipeHolder;)Z"))
    private static boolean montesia$lock(ResultContainer result, Level level, ServerPlayer player,
                                         RecipeHolder<?> recipe, Operation<Boolean> original) {
        return ResearchManager.INSTANCE.canCraft(player.getUUID(), recipe.id())
                && original.call(result, level, player, recipe);
    }
}
