package com.possible_triangle.create_jetpack.mixin;

import com.possible_triangle.create_jetpack.Content;
import com.zurrtum.create.content.equipment.armor.BacktankBlockEntity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BacktankBlockEntity.class)
public abstract class BacktankBlockEntityMixin {

    @Inject(method = "getDefaultName", at = @At("HEAD"), cancellable = true)
    private static void createJetpack$getDefaultName(BlockState state, CallbackInfoReturnable<Component> cir) {
        if (state.is(Content.NETHERITE_JETPACK_BLOCK)) {
            cir.setReturnValue(Content.NETHERITE_JETPACK_ITEM.components()
                .getOrDefault(DataComponents.ITEM_NAME, CommonComponents.EMPTY));
        } else if (state.is(Content.JETPACK_BLOCK)) {
            cir.setReturnValue(Content.JETPACK_ITEM.components()
                .getOrDefault(DataComponents.ITEM_NAME, CommonComponents.EMPTY));
        }
    }
}
