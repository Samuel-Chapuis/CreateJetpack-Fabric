package com.possible_triangle.create_jetpack.client.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.possible_triangle.create_jetpack.Content;
import com.possible_triangle.create_jetpack.item.JetpackItem;
import com.zurrtum.create.client.catnip.animation.AnimationTickHolder;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBufferRenderState;
import com.zurrtum.create.client.content.equipment.armor.BacktankRenderer;
import com.zurrtum.create.client.content.kinetics.base.Radians;
import com.zurrtum.create.content.equipment.armor.BacktankBlock;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.client.TrinketRenderer;
import eu.pb4.trinkets.api.client.TrinketRendererRegistry;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public final class TrinketsClientCompat implements TrinketRenderer {

    public static void register() {
        TrinketsClientCompat renderer = new TrinketsClientCompat();
        TrinketRendererRegistry.registerRenderer(Content.JETPACK_ITEM, renderer);
        TrinketRendererRegistry.registerRenderer(Content.NETHERITE_JETPACK_ITEM, renderer);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void submit(
        ItemStack stack,
        TrinketSlotAccess slotReference,
        EntityModel<? extends LivingEntityRenderState> contextModel,
        PoseStack matrices,
        SubmitNodeCollector queue,
        int light,
        LivingEntityRenderState state,
        float limbAngle,
        float limbDistance
    ) {
        if (state.pose == Pose.SLEEPING
            || !(stack.getItem() instanceof JetpackItem item)
            || !(contextModel instanceof HumanoidModel<?> humanoidModel)) {
            return;
        }
        if (state instanceof HumanoidRenderState humanoidState
            && humanoidState.chestEquipment.getItem() instanceof JetpackItem) {
            return;
        }

        BlockState blockState = item.getBlock().defaultBlockState()
            .setValue(BacktankBlock.HORIZONTAL_FACING, Direction.SOUTH);
        SuperByteBufferRenderState backtank = CachedBuffers.block(blockState).light(light).extractRenderState();
        SuperByteBufferRenderState cogs = CachedBuffers.partial(BacktankRenderer.getCogsModel(blockState), blockState)
            .light(light)
            .rotateYCentered(Radians.DEG_180)
            .translate(0, 0.40625f, 0.6875f)
            .rotateX(Mth.DEG_TO_RAD * (2 * AnimationTickHolder.getRenderTime() % 360))
            .translate(0, -0.40625f, -0.6875f)
            .extractRenderState();
        SuperByteBufferRenderState shaft = CachedBuffers.partial(BacktankRenderer.getShaftModel(blockState), blockState)
            .light(light)
            .translate(0, -0.1875f, 0)
            .extractRenderState();

        matrices.pushPose();
        humanoidModel.body.translateAndRotate(matrices);
        PoseStack.Pose pose = matrices.last();
        pose.translate(-0.5f, 0.625f, 1.0f);
        pose.scale(1, -1, -1);
        if (stack.hasFoil()) {
            RenderType glint = RenderTypes.armorCutoutNoCullGlint(TextureAtlas.LOCATION_BLOCKS);
            backtank.submit(glint, matrices, queue);
            cogs.submit(glint, matrices, queue);
            shaft.submit(glint, matrices, queue);
        } else {
            backtank.submit(matrices, queue);
            cogs.submit(matrices, queue);
            shaft.submit(matrices, queue);
        }
        matrices.popPose();
    }
}
