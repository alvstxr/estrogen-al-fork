@file:Suppress("UNCHECKED_CAST")

package dev.mayaqq.estrogen.compat.recipeviewers

import dev.mayaqq.estrogen.compat.recipeviewers.api.*
import dev.mayaqq.estrogen.compat.recipeviewers.recipes.*
import dev.mayaqq.estrogen.config.EstrogenCommonConfig
import dev.mayaqq.estrogen.content.EstrogenBlocks
import dev.mayaqq.estrogen.content.EstrogenFluids
import dev.mayaqq.estrogen.content.EstrogenItems
import dev.mayaqq.estrogen.content.blocks.RichCauldronInteraction
import dev.mayaqq.estrogen.id
import dev.mayaqq.estrogen.utils.defaultInstance
import earth.terrarium.common_storage_lib.context.impl.ModifyOnlyContext
import earth.terrarium.common_storage_lib.fluid.FluidApi
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.block.AbstractCauldronBlock

@CRVPluginEntrypoint
object EstrogenRecipeViewerPlugin : CRVPlugin {
    override val removedItems: List<ItemStack>
        get() = listOf(EstrogenBlocks.ColonThreeBlock.value!!.asItem().defaultInstance)
    override val removedRecipes: List<ResourceLocation>
        get() = listOf(id("colon_three_manual_only"))
    override val recipes: List<ViewerInfo<*, *>> = listOf(
        EntityInteractionCRVRecipe,
        LiquidEstrogenCauldronCRVRecipe,
        SpongingCRVRecipe
    )
    override val itemSubtypes: Map<Item, (ItemStack) -> String?>
        get() = mapOf(
            EstrogenItems.Syringe.get() to { stack ->
                val storage = FluidApi.ITEM.find(stack, ModifyOnlyContext(stack))?.get(0)
                if (storage == null || storage.amount <= 0L) {
                    "empty"
                } else if (storage.contents.resource().isOf(EstrogenFluids.TestosteroneMixture.get())) {
                    "testosterone_mixture"
                } else {
                    "liquid_estrogen"
                }
            },
            EstrogenItems.EstrogenPatch.get() to { stack ->
                val storage = FluidApi.ITEM.find(stack, ModifyOnlyContext(stack))?.get(0)
                if (storage == null || storage.amount <= 0L) "empty" else "filled"
            }
        )
    override val brewingRecipes: List<CRVBrewingRecipe>
        get() = listOf(
            CRVBrewingRecipe(
                listOf(EstrogenFluids.GenderFluid.bucket.defaultInstance),
                listOf(PotionContents.createItemStack(Items.POTION, Potions.AWKWARD)),
                EstrogenItems.GenderChangePotion.defaultInstance(),
                id("gender_change_potion_brewing")
            )
        )
    override val pseudoRecipes: List<PseudoRecipeHolder<RecipeData>> = listOf(
        PseudoRecipeHolder({
            buildList {
                BuiltInRegistries.BLOCK.forEach {
                    if (it is AbstractCauldronBlock) {
                        it.interactions.map().forEach { (item, interaction) ->
                            if (interaction is RichCauldronInteraction) {
                                if (interaction.enabled) {
                                    add(CIPRData(item, interaction, it))
                                }
                            }
                        }
                    }
                }
                if (EstrogenCommonConfig.Recipes.cauldronInteractions) {
                    add(
                        CIPRData(
                            EstrogenFluids.TestosteroneMixture.bucket.defaultInstance,
                            EstrogenFluids.GenderFluid.bucket.defaultInstance,
                            EstrogenBlocks.LiquidEstrogenCauldron.get(),
                            customId = id("testosterone_bucket_to_liquid_estrogen_cauldron_mixing")
                        )
                    )
                    add(
                        CIPRData(
                            EstrogenFluids.LiquidEstrogen.bucket.defaultInstance,
                            EstrogenFluids.GenderFluid.bucket.defaultInstance,
                            EstrogenBlocks.TestosteroneMixtureCauldron.get(),
                            customId = id("liquid_estrogen_bucket_to_testosterone_mixture_cauldron_mixing")
                        )
                    )
                    add(
                        CIPRData(
                            ItemStack(EstrogenItems.TestosteroneChunk.get(), 3),
                            EstrogenFluids.TestosteroneMixture.bucket.defaultInstance,
                            EstrogenBlocks.TestosteroneMixtureCauldron.get(),
                            Ingredient.of(Items.MAGMA_BLOCK, Items.LAVA_BUCKET, Items.CAMPFIRE, Items.SOUL_CAMPFIRE),
                            id("testosterone_chunk_to_testosterone_mixture_cauldron_melting")
                        )
                    )
                }
            }
        }, { interaction -> CauldronInteractionPseudoRecipe(interaction as CIPRData) as CRVPseudoRecipe<RecipeData> },
            Items.CAULDRON.defaultInstance,
            Items.AIR.defaultInstance,
            id("cauldron_interaction"),
            177,
            70
        )
    )
}