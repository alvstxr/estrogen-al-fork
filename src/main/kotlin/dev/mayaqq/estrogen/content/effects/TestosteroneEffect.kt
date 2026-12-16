package dev.mayaqq.estrogen.content.effects

import dev.mayaqq.estrogen.content.EstrogenAttributes
import dev.mayaqq.estrogen.content.EstrogenEffects
import dev.mayaqq.estrogen.id
import invoke.kitty.kritter.registry.api.entry.holder
import invoke.kitty.kritter.utils.color.Color
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.player.Player

class TestosteroneEffect(category: MobEffectCategory, color: Color) : MobEffect(category, color.toInt()) {
    init {
        addAttributeModifier(
            Attributes.ATTACK_DAMAGE,
            attackDamageID,
            3.0,
            AttributeModifier.Operation.ADD_VALUE
        )
    }

    override fun onEffectAdded(entity: LivingEntity, amplifier: Int) {
        super.onEffectAdded(entity, amplifier)
        if (!entity.level().isClientSide) {
            entity.removeEffect(EstrogenEffects.Estrogen.holder)
            if (entity is Player) {
                entity.getAttribute(EstrogenAttributes.ShowBoobs.holder)?.baseValue = 0.0
                entity.getAttribute(EstrogenAttributes.BoobGrowingStartTime.holder)?.baseValue = -1.0
                entity.getAttribute(EstrogenAttributes.BoobInitialSize.holder)?.baseValue = 0.0
            }
        }
    }

    companion object {
        private val attackDamageID = id("testosterone_attack_damage")
    }
}
