package com.metoerite.xpdevhud.client.hud;

import com.metoerite.xpdevhud.XpDevHudMod;
import com.metoerite.xpdevhud.config.HudConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = XpDevHudMod.MOD_ID, value = Dist.CLIENT)
public class HudRenderer {
    // ========== 布局参数 ========== //
    // 每行行高，含行间距
    private static final int LINE_HEIGHT = 11;
    // 内边距（文本与背景框边缘的距离）
    private static final int PAD_H = 5;   // 水平内边距
    private static final int PAD_V = 4;   // 垂直内边距

    // ========== 颜色 ========== //
    // 背景框：半透明灰
    private static final int BG_COLOR = 0x99222222;
    // 背景框顶部高亮线
    private static final int BG_TOP_LINE = 0x40FFFFFF;
    // 文本默认颜色：白色
    private static final int TEXT_COLOR = 0xFFFFFFFF;

    // ========== HUD 状态 ========== //
    private static boolean hudVisible = true;
    public static boolean isHudVisible(){
        return hudVisible;
    }
    public static void setHudVisible(boolean visible) {
        hudVisible = visible;
    }
    public static void toggleHud() {
        hudVisible = !hudVisible;
    }

    // ========== hud渲染事件 ========== //
    @SubscribeEvent
    public static void onRenderHudLayer(RenderGuiLayerEvent.Post event) {
        if (!event.getName().equals(VanillaGuiLayers.EXPERIENCE_LEVEL)) return;

        if (!hudVisible) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        LocalPlayer player = mc.player;

        DisplayMode mode = DisplayMode.resolve(player,
                HudConfig.CREATIVE_ONLY.get(),
                HudConfig.HUD_ENABLED.get()
        );

        if (mode == DisplayMode.DISABLED) return;

        List<HudLine> lines = HudLineBuilder.collectLines(player, mode);
        if (lines.isEmpty()) return;

        renderLines(event.getGuiGraphics(), mc.font, lines, mode);
    }

    // ========== 渲染实现 ========== //
    private static void renderLines(GuiGraphics graphics, Font font, List<HudLine> lines, DisplayMode mode) {
        final int originX = HudConfig.OFFSET_X.get();
        final int originY = HudConfig.OFFSET_Y.get();

        // 计算所有行中最大文本宽度
        int maxTextWidth = lines.stream()
                .filter(l -> !l.content().getString().isEmpty())
                .mapToInt(l -> font.width(l.content()))
                .max()
                .orElse(0);

        // 将空行（分组分隔）替换为与内容等宽的动态分隔线
        List<HudLine> resolved = new ArrayList<>(lines.size());
        for (HudLine line : lines) {
            if (line.content().getString().isEmpty()) {
                resolved.add(HudLineBuilder.buildSeparator(maxTextWidth, font));
            } else {
                resolved.add(line);
            }
        }

        int totalHeight = resolved.size() * LINE_HEIGHT;

        // 背景框
        int bgX0 = originX - PAD_H;
        int bgY0 = originY - PAD_V;
        int bgX1 = originX + maxTextWidth + PAD_H;
        int bgY1 = originY + totalHeight + PAD_V;

        graphics.fill(bgX0, bgY0, bgX1, bgY1, BG_COLOR);

        // 顶部高亮线（1px）
        //graphics.fill(bgX0, bgY0, bgX1, bgY0 + 1, BG_TOP_LINE);

        // 逐行渲染文本
        int y = originY;
        for (HudLine line : resolved) {
            graphics.drawString(font, line.content(), originX, y, TEXT_COLOR, false);
            y += LINE_HEIGHT;
        }
    }

}
