package com.possible_triangle.create_jetpack.client;

import com.possible_triangle.create_jetpack.CreateJetpackMod;
import com.possible_triangle.create_jetpack.client.config.ClientConfig;
import com.possible_triangle.create_jetpack.flight.JetpackFlightHandler;
import com.possible_triangle.create_jetpack.item.JetpackItem;
import com.zurrtum.create.content.equipment.armor.BacktankUtil;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;

import java.util.List;

public final class ControlsDisplay {

    private static final Identifier CONTROLS_TEXTURE = CreateJetpackMod.id("textures/gui/controls.png");
    private static final Identifier AIR_INDICATOR_TEXTURE = CreateJetpackMod.id("textures/gui/air_indicator.png");

    private static final Component LABEL_ACTIVE = Component.translatable("overlay.create_jetpack.control.toggle_active");
    private static final Component LABEL_HOVER = Component.translatable("overlay.create_jetpack.control.toggle_hover");

    private ControlsDisplay() {
    }

    public static void register() {
        HudElementRegistry.attachElementAfter(
            VanillaHudElements.AIR_BAR,
            CreateJetpackMod.id("controls"),
            ControlsDisplay::render
        );
    }

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        ClientConfig cfg = ClientConfig.get();
        if (!cfg.showOverlay.get() || mc.gui.hud.isHidden()) {
            return;
        }
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }
        JetpackItem jetpack = JetpackFlightHandler.findJetpack(player);
        if (jetpack == null) {
            return;
        }

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        int margin = 6;
        float scale = cfg.overlayDistanceScale.getF();
        int spriteWidth = 16 + margin;

        int rawX = cfg.overlayDistanceX.get();
        int startX = (int) ((rawX >= 0 ? rawX : width + rawX - 50) / scale);
        int rawY = cfg.overlayDistanceY.get();
        int startY = (int) ((rawY >= 0 ? rawY : height + rawY - 24) / scale);

        boolean engineActive = FlightClientHandler.isEngineActive();
        boolean hoverActive = FlightClientHandler.isHoverActive();

        int renderedIcons = 0;
        renderControlIcon(graphics, mc, scale, startX, startY, spriteWidth, renderedIcons++, 0, engineActive, LABEL_ACTIVE);
        if (engineActive) {
            renderControlIcon(graphics, mc, scale, startX, startY, spriteWidth, renderedIcons++, 1, hoverActive, LABEL_HOVER);
            renderAirBar(graphics, player, scale, startX + spriteWidth * renderedIcons, startY);
        }
    }

    private static void renderControlIcon(
        GuiGraphicsExtractor graphics,
        Minecraft mc,
        float scale,
        int startX,
        int startY,
        int spriteWidth,
        int slotIndex,
        int baseSpriteIndex,
        boolean active,
        Component label
    ) {
        int spriteIndex = baseSpriteIndex + (active ? 0 : 2);
        float u = (spriteIndex % 2) * 16.0F;
        float v = (spriteIndex / 2) * 16.0F;

        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.scale(scale, scale);
        graphics.blit(
            RenderPipelines.GUI_TEXTURED,
            CONTROLS_TEXTURE,
            startX + spriteWidth * slotIndex,
            startY,
            u,
            v,
            16,
            16,
            32,
            32
        );

        float textScale = 0.5F;
        pose.scale(textScale, textScale);
        int textX = (int) ((startX + 8 + spriteWidth * slotIndex) / textScale);
        int textColor = active ? 0xFFFFFFFF : 0xFFBBBBBB;
        graphics.centeredText(mc.font, label, textX, startY * 2 + 36, textColor);
        pose.popMatrix();
    }

    private static void renderAirBar(
        GuiGraphicsExtractor graphics,
        LocalPlayer player,
        float scale,
        int x,
        int startY
    ) {
        int barWidth = 5;
        boolean blink = player.level().getGameTime() % 20 < 5;
        List<ItemStack> sources = BacktankUtil.getAllWithAir(player);
        ItemStack airSource = sources.isEmpty() ? ItemStack.EMPTY : sources.getFirst();
        int maxAir = Math.max(1, BacktankUtil.maxAir(airSource));
        int air = BacktankUtil.getAir(airSource);
        int barHeight = Math.min(14, (int) Math.ceil((air / (double) maxAir) * 14.0));
        boolean shrinking = JetpackFlightHandler.isThrusting(player);

        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.scale(scale, scale);

        // Background frame (index 1)
        blitBar(graphics, x, startY, barWidth, 1, 16, 0);

        // Filled bar (index 0)
        int displayHeight = (shrinking && barHeight > 0 && blink) ? barHeight - 1 : barHeight;
        if (displayHeight > 0) {
            blitBar(graphics, x, startY, barWidth, 0, displayHeight, 1);
        }

        pose.popMatrix();
    }

    private static void blitBar(
        GuiGraphicsExtractor graphics,
        int x,
        int startY,
        int barWidth,
        int index,
        int barHeight,
        int spriteOffset
    ) {
        graphics.blit(
            RenderPipelines.GUI_TEXTURED,
            AIR_INDICATOR_TEXTURE,
            x,
            startY + (19 - barHeight) - spriteOffset,
            barWidth * index,
            16.0F - barHeight - spriteOffset,
            barWidth,
            barHeight,
            16,
            16
        );
    }
}
