package com.possible_triangle.create_jetpack.client.mixin;

import com.possible_triangle.create_jetpack.Content;
import com.zurrtum.create.client.Create;
import com.zurrtum.create.client.content.equipment.armor.NetheriteBacktankFirstPersonRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NetheriteBacktankFirstPersonRenderer.class)
public abstract class NetheriteBacktankFirstPersonRendererMixin {

    private static final Identifier NETHERITE_ARM_TEXTURE = Create.asResource(
        "textures/models/armor/netherite_diving_arm.png"
    );

    @Inject(method = "getHandTexture", at = @At("HEAD"), cancellable = true)
    private static void createJetpack$getHandTexture(
        AvatarRenderState state,
        CallbackInfoReturnable<Identifier> cir
    ) {
        if (state.chestEquipment.is(Content.NETHERITE_JETPACK_ITEM)) {
            cir.setReturnValue(NETHERITE_ARM_TEXTURE);
        }
    }
}
