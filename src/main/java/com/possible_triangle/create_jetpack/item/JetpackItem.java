package com.possible_triangle.create_jetpack.item;

import com.possible_triangle.create_jetpack.config.Configs;
import com.zurrtum.create.content.equipment.armor.BacktankItem;
import com.zurrtum.create.content.equipment.armor.BacktankUtil;
import com.zurrtum.create.foundation.item.LayeredArmorItem;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class JetpackItem extends BacktankItem {

    private static final List<Vec3> THRUSTERS = List.of(
        new Vec3(-0.35, 0.7, -0.5),
        new Vec3(0.35, 0.7, -0.5)
    );

    public JetpackItem(Block block, Properties properties) {
        super(block, properties);
    }

    public List<Vec3> getThrusters() {
        return THRUSTERS;
    }

    public int getUsesPerTank(boolean hovering) {
        return hovering ? Configs.server().usesPerTankHover() : Configs.server().usesPerTank();
    }

    public boolean hasEnoughAir(LivingEntity entity, boolean hovering) {
        List<ItemStack> tanks = BacktankUtil.getAllWithAir(entity);
        if (tanks.isEmpty()) {
            return false;
        }
        int air = BacktankUtil.getAir(tanks.getFirst());
        int uses = getUsesPerTank(hovering);
        if (uses <= 0) {
            return true;
        }
        float cost = BacktankUtil.maxAirWithoutEnchants() / (float) uses;
        return air >= cost;
    }

    public void consumeAir(LivingEntity entity, boolean hovering) {
        BacktankUtil.canAbsorbDamage(entity, getUsesPerTank(hovering));
    }

    public static class Layered extends JetpackItem implements LayeredArmorItem {
        private final Identifier layerTexture;

        public Layered(Block block, Properties properties, Identifier layerTexture) {
            super(block, properties);
            this.layerTexture = layerTexture;
        }

        @Override
        public Identifier getLayerTexture() {
            return layerTexture;
        }
    }
}
