package com.possible_triangle.create_jetpack.config;

import com.zurrtum.create.catnip.config.ConfigBase;

public class ServerConfig extends ConfigBase implements IServerConfig {

    private final ConfigGroup air = group(0, "air", "Air consumption settings");
    private final ConfigInt usesPerTankValue = i(2048, 1, Integer.MAX_VALUE, "uses_per_tank");
    private final ConfigInt usesPerTankHoverValue = i(2048 * 10, 1, Integer.MAX_VALUE, "uses_per_tank_hover");

    private final ConfigGroup speed = group(0, "speed", "Movement speed settings");
    private final ConfigFloat horizontalSpeedValue = f(0.02F, 0.01F, 100.0F, "horizontal");
    private final ConfigFloat verticalSpeedValue = f(0.4F, 0.01F, 100.0F, "vertical");
    private final ConfigFloat accelerationValue = f(0.6F, 0.01F, 100.0F, "acceleration");
    private final ConfigFloat hoverSpeedValue = f(-0.03F, -100.0F, 0.0F, "hover_descend");
    private final ConfigFloat swimModifierValue = f(1.8F, 0.0F, 100.0F, "swim_modifier");

    private final ConfigGroup features = group(0, "features", "Feature modifiers");
    private final ConfigFloat elytraBoostValue = f(1.25F, 1.0F, 100.0F, "elytra_boost");

    @Override
    public String getName() {
        return "server";
    }

    @Override
    public int usesPerTank() {
        return usesPerTankValue.get();
    }

    @Override
    public int usesPerTankHover() {
        return usesPerTankHoverValue.get();
    }

    @Override
    public double horizontalSpeed() {
        return horizontalSpeedValue.getF();
    }

    @Override
    public double verticalSpeed() {
        return verticalSpeedValue.getF();
    }

    @Override
    public double acceleration() {
        return accelerationValue.getF();
    }

    @Override
    public double hoverSpeed() {
        return hoverSpeedValue.getF();
    }

    @Override
    public double swimModifier() {
        return swimModifierValue.getF();
    }

    @Override
    public double elytraBoost() {
        return elytraBoostValue.getF();
    }
}
