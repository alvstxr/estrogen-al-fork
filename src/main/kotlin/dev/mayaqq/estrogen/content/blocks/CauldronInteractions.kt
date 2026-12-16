@file:Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")

package dev.mayaqq.estrogen.content.blocks

import dev.mayaqq.cynosure.events.PostInitEvent
import dev.mayaqq.cynosure.events.api.Subscription
import dev.mayaqq.cynosure.utils.of
import dev.mayaqq.estrogen.config.EstrogenCommonConfig
import dev.mayaqq.estrogen.content.EstrogenBlocks
import dev.mayaqq.estrogen.content.EstrogenFluids
import dev.mayaqq.estrogen.content.EstrogenItems
import dev.mayaqq.estrogen.content.EstrogenPotions
import dev.mayaqq.estrogen.utils.defaultInstance
import earth.terrarium.common_storage_lib.context.impl.PlayerContext
import earth.terrarium.common_storage_lib.fluid.FluidApi
import earth.terrarium.common_storage_lib.resources.fluid.FluidResource
import earth.terrarium.common_storage_lib.resources.fluid.util.FluidAmounts
import invoke.kitty.kritter.registry.api.entry.RegistryEntry
import invoke.kitty.kritter.registry.api.entry.holder
import net.minecraft.core.BlockPos
import net.minecraft.core.cauldron.CauldronInteraction
import net.minecraft.core.cauldron.CauldronInteraction.emptyBucket
import net.minecraft.core.cauldron.CauldronInteraction.fillBucket
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.stats.Stats
import net.minecraft.tags.BlockTags
import net.minecraft.tags.FluidTags
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.*
import net.minecraft.world.item.alchemy.Potion
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.CampfireBlock
import net.minecraft.world.level.block.LayeredCauldronBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.level.material.Fluid

object CauldronInteractions {
    private val PRE_HORSE_URINE by lazy { createMap(
        Items.BUCKET to bucket { EstrogenFluids.HorseUrine.bucket },
        Items.GLASS_BOTTLE to fillBottle(),
        EstrogenItems.HorseUrineBottle.get() to emptyBottle(EstrogenBlocks.HorseUrineCauldron)
    ) }
    private val PRE_FILTRATED_HORSE_URINE by lazy { createMap(
        Items.BUCKET to bucket { EstrogenFluids.FiltratedHorseUrine.bucket }
    ) }
    private val PRE_ESTROGEN by lazy { createMap(
        Items.BUCKET to bucket { EstrogenFluids.LiquidEstrogen.bucket },
        Items.GLASS_BOTTLE to fillPotionBottle(EstrogenPotions.EstrogenPotion),
        Items.COOKIE to cookie(),
        EstrogenItems.EstrogenPatch.get() to fillEstrogenPatch(),
        EstrogenItems.Syringe.get() to fillSyringe(EstrogenFluids.LiquidEstrogen.source),
        EstrogenFluids.TestosteroneMixture.bucket to mixIntoGenderFluid()
    ) }
    private val PRE_TESTOSTERONE_MIXTURE by lazy { createMap(
        Items.BUCKET to bucket { EstrogenFluids.TestosteroneMixture.bucket },
        Items.GLASS_BOTTLE to fillPotionBottle(EstrogenPotions.TestosteronePotion),
        EstrogenItems.Syringe.get() to fillSyringe(EstrogenFluids.TestosteroneMixture.source),
        EstrogenItems.TestosteroneChunk.get() to meltTestosteroneChunk(),
        EstrogenFluids.LiquidEstrogen.bucket to mixIntoGenderFluid()
    ) }
    private val PRE_GENDER_FLUID by lazy { createMap(
        Items.BUCKET to bucket { EstrogenFluids.GenderFluid.bucket }
    ) }
    private val PRE_WATER by lazy { createMap() }
    private val PRE_EMPTY by lazy { createMap(
        EstrogenFluids.HorseUrine.bucket to fill(EstrogenBlocks.HorseUrineCauldron),
        EstrogenFluids.FiltratedHorseUrine.bucket to fill(EstrogenBlocks.FiltratedHorseUrineCauldron),
        EstrogenFluids.LiquidEstrogen.bucket to fill(EstrogenBlocks.LiquidEstrogenCauldron),
        EstrogenFluids.TestosteroneMixture.bucket to fill(EstrogenBlocks.TestosteroneMixtureCauldron),
        EstrogenFluids.GenderFluid.bucket to fill(EstrogenBlocks.GenderFluidCauldron),
        EstrogenItems.HorseUrineBottle.get() to emptyBottle(EstrogenBlocks.HorseUrineCauldron),
        EstrogenItems.TestosteroneChunk.get() to meltTestosteroneChunk()
    ) }

    val HORSE_URINE: CauldronInteraction.InteractionMap = CauldronInteraction.newInteractionMap("horse_urine")
    val FILTRATED_HORSE_URINE: CauldronInteraction.InteractionMap = CauldronInteraction.newInteractionMap("filtrated_horse_urine")
    val ESTROGEN: CauldronInteraction.InteractionMap = CauldronInteraction.newInteractionMap("estrogen")
    val TESTOSTERONE_MIXTURE: CauldronInteraction.InteractionMap = CauldronInteraction.newInteractionMap("testosterone_mixture")
    val GENDER_FLUID: CauldronInteraction.InteractionMap = CauldronInteraction.newInteractionMap("gender_fluid")

    private fun fill(block: RegistryEntry<Block>): CauldronInteraction = object : RichCauldronInteraction {
        override val expectedOutput: ItemStack get() = Items.BUCKET.defaultInstance
        override val enabled get() = EstrogenCommonConfig.Recipes.cauldronInteractions

        override fun interact(
            state: BlockState,
            level: Level,
            pos: BlockPos,
            player: Player,
            hand: InteractionHand,
            stack: ItemStack
        ): ItemInteractionResult {
            if (!enabled) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
            return emptyBucket(level, pos, player, hand, stack,
                block.get().defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3),
                SoundEvents.BUCKET_EMPTY
            )
        }
    }

    private fun fillEstrogenPatch() = object : RichCauldronInteraction {
        override val expectedOutput: ItemStack get() = EstrogenItems.EstrogenPatch.get().getFullStack()
        override val enabled: Boolean get() = EstrogenCommonConfig.Recipes.cauldronInteractions

        override fun interact(
            state: BlockState,
            level: Level,
            pos: BlockPos,
            player: Player,
            hand: InteractionHand,
            stack: ItemStack
        ): ItemInteractionResult {
            if (!enabled) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
            if (state.hasProperty(LayeredCauldronBlock.LEVEL) && state.getValue(LayeredCauldronBlock.LEVEL) != 3)
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
            val storage = FluidApi.ITEM.find(stack, PlayerContext.ofHand(player, hand))
            val canInsert = storage?.insert(
                FluidResource.of(EstrogenFluids.LiquidEstrogen.source),
                FluidAmounts.BUCKET,
                true
            ) ?: 0L
            if (canInsert <= 0L) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
            if (!level.isClientSide) {
                val item: Item = stack.item
                storage?.insert(
                    FluidResource.of(EstrogenFluids.LiquidEstrogen.source),
                    FluidAmounts.BUCKET,
                    false
                )
                player.awardStat(Stats.USE_CAULDRON)
                player.awardStat(Stats.ITEM_USED.get(item))
                level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState())
                level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0f, 1.0f)
                level.gameEvent(null, GameEvent.FLUID_PICKUP, pos)
            }

            return ItemInteractionResult.sidedSuccess(level.isClientSide)
        }
    }

    private fun fillSyringe(fluid: Fluid) = object : RichCauldronInteraction {
        override val expectedOutput: ItemStack get() = EstrogenItems.Syringe.get().getOneBucketStack(fluid)
        override val enabled: Boolean get() = EstrogenCommonConfig.Recipes.cauldronInteractions

        override fun interact(
            state: BlockState,
            level: Level,
            pos: BlockPos,
            player: Player,
            hand: InteractionHand,
            stack: ItemStack
        ): ItemInteractionResult {
            if (!enabled) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
            if (state.hasProperty(LayeredCauldronBlock.LEVEL) && state.getValue(LayeredCauldronBlock.LEVEL) != 3)
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
            val storage = FluidApi.ITEM.find(stack, PlayerContext.ofHand(player, hand))
            val canInsert = storage?.insert(
                FluidResource.of(fluid),
                FluidAmounts.BUCKET,
                true
            ) ?: 0L
            if (canInsert <= 0L) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
            if (!level.isClientSide) {
                val item: Item = stack.item
                storage?.insert(
                    FluidResource.of(fluid),
                    FluidAmounts.BUCKET,
                    false
                )
                player.awardStat(Stats.USE_CAULDRON)
                player.awardStat(Stats.ITEM_USED.get(item))
                level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState())
                level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0f, 1.0f)
                level.gameEvent(null, GameEvent.FLUID_PICKUP, pos)
            }

            return ItemInteractionResult.sidedSuccess(level.isClientSide)
        }
    }

    private fun fillPotionBottle(potion: RegistryEntry<Potion>): CauldronInteraction = object : RichCauldronInteraction {
        override val expectedOutput: ItemStack get() = PotionContents.createItemStack(Items.POTION, potion.holder)
        override val enabled: Boolean get() = EstrogenCommonConfig.Recipes.cauldronInteractions

        override fun interact(
            state: BlockState,
            level: Level,
            pos: BlockPos,
            player: Player,
            hand: InteractionHand,
            stack: ItemStack
        ): ItemInteractionResult {
            if (!enabled) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
            if (!level.isClientSide) {
                val item: Item = stack.item
                player.setItemInHand(
                    hand,
                    ItemUtils.createFilledResult(
                        stack,
                        player,
                        PotionContents.createItemStack(Items.POTION, potion.holder)
                    )
                )
                player.awardStat(Stats.USE_CAULDRON)
                player.awardStat(Stats.ITEM_USED.get(item))
                LayeredCauldronBlock.lowerFillLevel(state, level, pos)
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0f, 1.0f)
                level.gameEvent(null, GameEvent.FLUID_PICKUP, pos)
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide)
        }
    }

    private fun isHeatSource(level: Level, pos: BlockPos): Boolean {
        val below = level.getBlockState(pos.below())
        if (below.`is`(Blocks.MAGMA_BLOCK) || below.`is`(Blocks.LAVA) || below.fluidState.`is`(FluidTags.LAVA)) {
            return true
        }
        return below.`is`(BlockTags.CAMPFIRES) && (!below.hasProperty(CampfireBlock.LIT) || below.getValue(CampfireBlock.LIT))
    }

    private fun meltTestosteroneChunk(): CauldronInteraction = CauldronInteraction { state, level, pos, player, _, stack ->
        if (!EstrogenCommonConfig.Recipes.cauldronInteractions) return@CauldronInteraction ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
        if (state.hasProperty(LayeredCauldronBlock.LEVEL) && state.getValue(LayeredCauldronBlock.LEVEL) == 3)
            return@CauldronInteraction ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
        if (!isHeatSource(level, pos)) return@CauldronInteraction ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
        if (!level.isClientSide) {
            val item: Item = stack.item
            if (!player.abilities.instabuild) {
                stack.shrink(1)
            }
            player.awardStat(Stats.USE_CAULDRON)
            player.awardStat(Stats.ITEM_USED.get(item))
            val target = EstrogenBlocks.TestosteroneMixtureCauldron.get()
            level.setBlockAndUpdate(
                pos,
                if (state of target) state.cycle(LayeredCauldronBlock.LEVEL)
                else target.defaultBlockState()
            )
            level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.5f, 1.5f)
            level.gameEvent(null, GameEvent.FLUID_PLACE, pos)
        }
        ItemInteractionResult.sidedSuccess(level.isClientSide)
    }

    private fun mixIntoGenderFluid(): CauldronInteraction = CauldronInteraction { state, level, pos, player, hand, stack ->
        if (!EstrogenCommonConfig.Recipes.cauldronInteractions) return@CauldronInteraction ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
        if (state.hasProperty(LayeredCauldronBlock.LEVEL) && state.getValue(LayeredCauldronBlock.LEVEL) != 3)
            return@CauldronInteraction ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
        emptyBucket(
            level, pos, player, hand, stack,
            EstrogenBlocks.GenderFluidCauldron.get().defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3),
            SoundEvents.BUCKET_EMPTY
        )
    }

    private fun bucket(bucket: () -> BucketItem): CauldronInteraction = object : RichCauldronInteraction {
        override val expectedOutput: ItemStack get() = bucket.invoke().defaultInstance
        override val enabled: Boolean get() = EstrogenCommonConfig.Recipes.cauldronInteractions

        override fun interact(
            state: BlockState,
            level: Level,
            pos: BlockPos,
            player: Player,
            hand: InteractionHand,
            stack: ItemStack
        ): ItemInteractionResult {
            if (!enabled) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
            return fillBucket(
                state,
                level,
                pos,
                player,
                hand,
                stack,
                bucket.invoke().defaultInstance,
                { it.getValue(LayeredCauldronBlock.LEVEL) == 3 },
                SoundEvents.BUCKET_FILL
            )
        }
    }

    private fun emptyBottle(cauldron: () -> LayeredCauldronBlock): CauldronInteraction = object : RichCauldronInteraction {
        override val expectedOutput: ItemStack get() = Items.GLASS_BOTTLE.defaultInstance
        override val enabled: Boolean get() = EstrogenCommonConfig.Recipes.cauldronInteractions

        override fun interact(
            state: BlockState,
            level: Level,
            pos: BlockPos,
            player: Player,
            hand: InteractionHand,
            stack: ItemStack
        ): ItemInteractionResult {
            if (!enabled) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
            if (state.hasProperty(LayeredCauldronBlock.LEVEL) && state.getValue(LayeredCauldronBlock.LEVEL) == 3)
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
            if (!level.isClientSide) {
                val item: Item = stack.item
                player.setItemInHand(hand, ItemUtils.createFilledResult(
                    stack,
                    player,
                    ItemStack(Items.GLASS_BOTTLE)
                ))
                player.awardStat(Stats.USE_CAULDRON)
                player.awardStat(Stats.ITEM_USED.get(item))
                level.setBlockAndUpdate(pos,
                    if (state of cauldron.invoke()) state.cycle(LayeredCauldronBlock.LEVEL)
                    else cauldron.invoke().defaultBlockState()
                )
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0f, 1.0f)
                level.gameEvent(null, GameEvent.FLUID_PLACE, pos)
            }

            return ItemInteractionResult.sidedSuccess(level.isClientSide)
        }
    }

    private fun fillBottle(): CauldronInteraction = object : RichCauldronInteraction {
        override val expectedOutput: ItemStack get() = EstrogenItems.HorseUrineBottle.defaultInstance()
        override val enabled: Boolean get() = EstrogenCommonConfig.Recipes.cauldronInteractions

        override fun interact(
            state: BlockState,
            level: Level,
            pos: BlockPos,
            player: Player,
            hand: InteractionHand,
            stack: ItemStack
        ): ItemInteractionResult {
            if (!enabled) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
            if (!level.isClientSide) {
                val item: Item = stack.item
                player.setItemInHand(
                    hand,
                    ItemUtils.createFilledResult(
                        stack,
                        player,
                        EstrogenItems.HorseUrineBottle.defaultInstance()
                    )
                )
                player.awardStat(Stats.USE_CAULDRON)
                player.awardStat(Stats.ITEM_USED.get(item))
                LayeredCauldronBlock.lowerFillLevel(state, level, pos)
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0f, 1.0f)
                level.gameEvent(null, GameEvent.FLUID_PICKUP, pos)
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide)
        }
    }

    private fun cookie(): CauldronInteraction = object : RichCauldronInteraction {
        override val expectedOutput: ItemStack get() = EstrogenItems.EstrogenPill.defaultInstance()
        override val enabled: Boolean get() = EstrogenCommonConfig.Recipes.cauldronInteractions

        override fun interact(
            state: BlockState,
            level: Level,
            pos: BlockPos,
            player: Player,
            hand: InteractionHand,
            stack: ItemStack
        ): ItemInteractionResult {
            if (!enabled) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
            if (!level.isClientSide) {
                val item: Item = stack.item
                player.setItemInHand(
                    hand,
                    ItemUtils.createFilledResult(
                        stack,
                        player,
                        EstrogenItems.EstrogenPill.defaultInstance()
                    )
                )
                player.awardStat(Stats.USE_CAULDRON)
                player.awardStat(Stats.ITEM_USED.get(item))
                LayeredCauldronBlock.lowerFillLevel(state, level, pos)
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0f, 1.0f)
                level.gameEvent(null, GameEvent.FLUID_PICKUP, pos)
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide)
        }

    }


    private fun createMap(vararg pairs: Pair<Item, CauldronInteraction>): MutableMap<Item, CauldronInteraction> {
        return object : LinkedHashMap<Item, CauldronInteraction>() {
            override fun get(key: Item): CauldronInteraction? {
                return super.get(key) ?: return CauldronInteraction { _, _, _, _, _, _ -> ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION }
            }
        }.apply { this.putAll(pairs) }
    }

    @Subscription
    fun registerAll(event: PostInitEvent) {
        CauldronInteraction.WATER.map().putAll(PRE_WATER)
        CauldronInteraction.EMPTY.map().putAll(PRE_EMPTY)
        ESTROGEN.map().putAll(PRE_ESTROGEN)
        TESTOSTERONE_MIXTURE.map().putAll(PRE_TESTOSTERONE_MIXTURE)
        GENDER_FLUID.map().putAll(PRE_GENDER_FLUID)
        HORSE_URINE.map().putAll(PRE_HORSE_URINE)
        FILTRATED_HORSE_URINE.map().putAll(PRE_FILTRATED_HORSE_URINE)
    }
}

interface RichCauldronInteraction : CauldronInteraction {
    val expectedOutput: ItemStack
    val enabled: Boolean
}

