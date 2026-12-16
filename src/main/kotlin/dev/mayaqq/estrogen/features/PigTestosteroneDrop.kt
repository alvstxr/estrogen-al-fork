package dev.mayaqq.estrogen.features

import dev.mayaqq.cynosure.events.api.Subscription
import dev.mayaqq.cynosure.events.world.LoottableEvents
import dev.mayaqq.cynosure.injection.with
import dev.mayaqq.estrogen.content.EstrogenItems
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue

object PigTestosteroneDrop {
    @Subscription
    fun LoottableEvents.Modify.onLootModify() {
        if (id == EntityType.PIG.defaultLootTable.location()) {
            val pool = LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1f))
                .with(
                    LootItem.lootTableItem(EstrogenItems.TestosteroneChunk.get())
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1f)))
                        .build()
                )
            this.builder.withPool(pool)
        }
    }
}
