package com.possible_triangle.create_jetpack.config;

public record SyncedConfig(
    int usesPerTank,
    int usesPerTankHover,
    double horizontalSpeed,
    double verticalSpeed,
    double acceleration,
    double hoverSpeed,
    double swimModifier,
    double elytraBoost
) implements IServerConfig {
    public static SyncedConfig from(IServerConfig config) {
        return new SyncedConfig(
            config.usesPerTank(),
            config.usesPerTankHover(),
            config.horizontalSpeed(),
            config.verticalSpeed(),
            config.acceleration(),
            config.hoverSpeed(),
            config.swimModifier(),
            config.elytraBoost()
        );
    }
}
