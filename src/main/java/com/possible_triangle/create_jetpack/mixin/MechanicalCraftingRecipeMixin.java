package com.possible_triangle.create_jetpack.mixin;

import com.possible_triangle.create_jetpack.item.JetpackItem;
import com.zurrtum.create.content.equipment.armor.BacktankItem;
import com.zurrtum.create.content.kinetics.crafter.MechanicalCraftingRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MechanicalCraftingRecipe.class)
public abstract class MechanicalCraftingRecipeMixin {

    @Inject(method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"))
    private void createJetpack$copyBacktankComponents(CraftingInput input, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack result = cir.getReturnValue();
        if (!(result.getItem() instanceof JetpackItem)) {
            return;
        }
        for (int i = 0; i < input.size(); i++) {
            ItemStack ingredient = input.getItem(i);
            if (ingredient.getItem() instanceof BacktankItem) {
                result.applyComponents(ingredient.getComponentsPatch());
                return;
            }
        }
    }
}
