package dev.mayaqq.estrogen.mixin;

import dev.mayaqq.estrogen.content.EstrogenFluids;
import dev.mayaqq.estrogen.content.EstrogenItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PotionBrewing.class)
public class PotionBrewingMixin {
    @Unique
    private static boolean estrogen$isGenderChangeMix(ItemStack input, ItemStack ingredient) {
        if (!input.is(Items.POTION)) {
            return false;
        }
        PotionContents contents = input.get(DataComponents.POTION_CONTENTS);
        return contents != null && contents.is(Potions.AWKWARD)
            && ingredient.is(EstrogenFluids.INSTANCE.getGenderFluid().getBucket());
    }

    @Inject(method = "isIngredient", at = @At("HEAD"), cancellable = true)
    private void onIsIngredient(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack.is(EstrogenFluids.INSTANCE.getGenderFluid().getBucket())) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "hasMix", at = @At("HEAD"), cancellable = true)
    private void onHasMix(ItemStack input, ItemStack ingredient, CallbackInfoReturnable<Boolean> cir) {
        if (estrogen$isGenderChangeMix(input, ingredient)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mix", at = @At("HEAD"), cancellable = true)
    private void onMix(ItemStack ingredient, ItemStack input, CallbackInfoReturnable<ItemStack> cir) {
        if (estrogen$isGenderChangeMix(input, ingredient)) {
            cir.setReturnValue(EstrogenItems.INSTANCE.getGenderChangePotion().getValue().getDefaultInstance());
        }
    }
}
