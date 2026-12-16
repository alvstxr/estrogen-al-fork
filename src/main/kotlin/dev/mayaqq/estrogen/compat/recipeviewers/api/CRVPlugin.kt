package dev.mayaqq.estrogen.compat.recipeviewers.api

import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

data class CRVBrewingRecipe(
    val ingredients: List<ItemStack>,
    val inputs: List<ItemStack>,
    val output: ItemStack,
    val id: ResourceLocation
)

interface CRVPlugin {
    val removedItems: List<ItemStack>
    val removedRecipes: List<ResourceLocation>
    val recipes: List<ViewerInfo<*, *>>

    val pseudoRecipes: List<PseudoRecipeHolder<*>>?
        get() = null

    val itemSubtypes: Map<Item, (ItemStack) -> String?>
        get() = emptyMap()

    val brewingRecipes: List<CRVBrewingRecipe>
        get() = emptyList()
}