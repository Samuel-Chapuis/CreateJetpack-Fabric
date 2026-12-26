package com.possible_triangle.create_jetpack.client.config;

import com.possible_triangle.create_jetpack.CreateJetpackMod;
import com.zurrtum.create.catnip.config.Builder;
import com.zurrtum.create.catnip.config.ConfigBase;

import java.util.Calendar;

public class ClientConfig extends ConfigBase {

    private static final boolean IS_CHRISTMAS;

    static {
        Calendar calendar = Calendar.getInstance();
        IS_CHRISTMAS = (calendar.get(Calendar.MONTH) + 1 == 12) && (calendar.get(Calendar.DAY_OF_MONTH) <= 26);
    }

    private static ClientConfig instance;

    private final ConfigGroup overlay = group(0, "overlay", "HUD overlay settings");
    public final ConfigBool showOverlay = b(true, "enabled");
    public final ConfigInt overlayDistanceX = i(
        6,
        Integer.MIN_VALUE,
        Integer.MAX_VALUE,
        "position_x",
        "Use negative values to position relative to the right edge of the screen"
    );
    public final ConfigInt overlayDistanceY = i(
        6,
        Integer.MIN_VALUE,
        Integer.MAX_VALUE,
        "position_y",
        "Use negative values to position relative to the bottom edge of the screen"
    );
    public final ConfigFloat overlayDistanceScale = f(1.0F, 0.1F, 10.0F, "scale");

    private final ConfigGroup effects = group(0, "effects", "Visual effect settings");
    public final ConfigBool seasonalEffects = b(true, "seasonal");

    @Override
    public String getName() {
        return "client";
    }

    public boolean spawnSnowParticles() {
        return IS_CHRISTMAS && seasonalEffects.get();
    }

    public static void register() {
        instance = Builder.create(ClientConfig::new, CreateJetpackMod.MOD_ID, "client");
    }

    public static ClientConfig get() {
        return instance;
    }
}
