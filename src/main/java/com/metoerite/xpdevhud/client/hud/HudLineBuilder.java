package com.metoerite.xpdevhud.client.hud;

import com.metoerite.xpdevhud.config.HudConfig;
import com.metoerite.xpdevhud.event.XpEventTracker;
import com.metoerite.xpdevhud.platform.PlatformHelper;
import com.metoerite.xpdevhud.util.XpMath;
import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class HudLineBuilder {
    private HudLineBuilder() {
    }
    // ========== 本地化键名 ========== //
    // 标签
    private static final String K_LABEL_LEVEL = "hud.xpdevhud.label.level";
    private static final String K_LABEL_RAW_XP = "hud.xpdevhud.label.raw_xp";
    private static final String K_LABEL_TO_NEXT = "hud.xpdevhud.label.to_next";
    private static final String K_LABEL_PROGRESS = "hud.xpdevhud.label.progress";
    private static final String K_LABEL_MAIN = "hud.xpdevhud.label.main_hand";
    private static final String K_LABEL_OFF = "hud.xpdevhud.label.off_hand";

    // 修补状态
    private static final String K_MEND_FULL = "hud.xpdevhud.mending.full_durability";
    private static final String K_MEND_NEED = "hud.xpdevhud.mending.need_xp";
    private static final String K_MEND_LACK = "hud.xpdevhud.mending.lack_xp";

    // ========== 颜色常量 ========== //
    // 等级数值：金黄色
    private static final ChatFormatting C_LEVEL = ChatFormatting.YELLOW;
    // 普通数值：白色
    private static final ChatFormatting C_VALUE = ChatFormatting.WHITE;
    // 标签文字：灰色
    private static final ChatFormatting C_LABEL = ChatFormatting.GRAY;
    // 进度条已填充：绿色
    private static final ChatFormatting C_BAR_FILL = ChatFormatting.GREEN;
    // 进度条空白：深灰
    private static final ChatFormatting C_BAR_EMPTY = ChatFormatting.DARK_GRAY;
    // 进度百分比：灰色
    private static final ChatFormatting C_PCT = ChatFormatting.GRAY;
    // 经验修补：XP 充足 → 绿色
    private static final ChatFormatting C_MEND_OK = ChatFormatting.GREEN;
    // 经验修补：XP 不足 → 黄色
    private static final ChatFormatting C_MEND_WARN = ChatFormatting.YELLOW;
    // 经验修补：已满耐久/无附魔 → 灰
    private static final ChatFormatting C_MEND_NONE = ChatFormatting.GRAY;
    // 事件日志：XP 增加 → 绿色
    private static final ChatFormatting C_LOG_GAIN = ChatFormatting.GREEN;
    // 事件日志：XP 减少 → 红色
    private static final ChatFormatting C_LOG_LOSS = ChatFormatting.RED;
    // 分隔线：深灰
    private static final ChatFormatting C_SEP = ChatFormatting.DARK_GRAY;

    private static final String SEP_CHAR = "-";

    // ========== 标签信息行组装 ========== //
    public static List<HudLine> collectLines(LocalPlayer player, DisplayMode mode) {
        return switch (mode) {
            case CREATIVE -> buildCreativeLines(player);
            case SURVIVAL -> buildSurvivalLines(player);  // 预留，当前返回空
            case DISABLED -> List.of();
        };
    }

    private static List<HudLine> buildCreativeLines(LocalPlayer player) {
        List<HudLine> lines = new ArrayList<>();

        if (HudConfig.SHOW_LEVEL.get())
            lines.add(buildLevel(player));

        if (HudConfig.SHOW_RAW_XP.get())
            lines.add(buildRawXp(player));

        if (HudConfig.SHOW_XP_TO_NEXT.get())
            lines.add(buildXpToNext(player));

        if (HudConfig.SHOW_PROGRESS_BAR.get())
            lines.add(buildProgressBar(player));
        else if (HudConfig.SHOW_PROGRESS_PCT.get())
            lines.add(buildProgressPct(player));

        if (HudConfig.SHOW_MENDING_REPAIR.get()) {
            List<HudLine> mendingLines = buildMendingLines(player);
            if (!mendingLines.isEmpty()) {
                lines.add(HudLine.empty()); // 用空行作分组间距，分隔线在下方动态生成
                lines.addAll(mendingLines);
            }
        }

        // 事件日志：有记录才显示
        if (HudConfig.SHOW_EVENT_LOG.get()) {
            List<HudLine> logLines = buildEventLog();
            if (!logLines.isEmpty()) {
                lines.add(HudLine.empty());
                lines.addAll(logLines);
            }
        }

        return lines;
    }

    // 生存模式的信息行，先预留
    private static List<HudLine> buildSurvivalLines(LocalPlayer player) {
        return List.of();
    }

    // ========== xp 信息行 ========== //
    // 等级行
    public static HudLine buildLevel(LocalPlayer player) {
        return HudLine.of(label(K_LABEL_LEVEL)
                .append(Component.literal(String.valueOf(player.experienceLevel))
                        .withStyle(C_LEVEL))
        );
    }

    // 原始 XP 行
    public static HudLine buildRawXp(LocalPlayer player) {
        int raw = XpMath.rawXpFromPlayer(player.experienceLevel, player.experienceProgress);
        return HudLine.of(label(K_LABEL_RAW_XP)
                .append(value(formatPt(raw)))
        );
    }

    // 升级所需行
    public static HudLine buildXpToNext(LocalPlayer player) {
        int need = XpMath.xpNeededToNextLevel(player.experienceLevel, player.experienceProgress);
        return HudLine.of(label(K_LABEL_TO_NEXT)
                .append(value(formatPt(need)))
        );
    }

    // 进度条行
    public static HudLine buildProgressBar(LocalPlayer player) {
        int width = HudConfig.BAR_WIDTH.get();
        int pct = XpMath.progressPercent(player.experienceProgress);
        int filled = Math.round(width * player.experienceProgress);
        int empty = width - filled;

        MutableComponent bar = label(K_LABEL_PROGRESS)
                .append(Component.literal("█".repeat(Math.max(0, filled))).withStyle(C_BAR_FILL))
                .append(Component.literal("░".repeat(Math.max(0, empty))).withStyle(C_BAR_EMPTY))
                .append(Component.literal("  " + pct + "%").withStyle(C_PCT));

        return HudLine.of(bar);
    }

    // 纯百分比行，简化版进度条
    public static HudLine buildProgressPct(LocalPlayer player) {
        int pct = XpMath.progressPercent(player.experienceProgress);
        return HudLine.of(label(K_LABEL_PROGRESS)
                .append(Component.literal(pct + "%").withStyle(C_PCT))
        );
    }

    // 经验修补区
    public static Optional<HudLine> buildMendingRepair(LocalPlayer player, InteractionHand hand, String labelKey) {

        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty()) return Optional.empty();

        Optional<Enchantment> mendingOpt = PlatformHelper.get().getMendingEnchantment(player.level());
        if (mendingOpt.isEmpty()) return Optional.empty();

        int mendingLevel = PlatformHelper.get().getEnchantmentLevel(stack, mendingOpt.get());
        if (mendingLevel <= 0) return Optional.empty();

        int maxDamage = stack.getMaxDamage();
        if (maxDamage <= 0) return Optional.empty();

        MutableComponent base = label(labelKey);

        int needed = XpMath.xpToFullRepair(stack);
        int currentRaw = XpMath.rawXpFromPlayer(player.experienceLevel, player.experienceProgress);

        // 已满耐久
        if (needed == 0) {
            return Optional.of(HudLine.of(
                    base.append(Component.translatable(K_MEND_FULL).withStyle(C_MEND_NONE))
            ));
        }

        // 耐久百分比（附加在括号内）
        int durPct = (int) Math.round((1.0 - (double) stack.getDamageValue() / maxDamage) * 100);

        // 物品名：截断过长名称以保持 HUD 宽度可控
        String itemName = stack.getHoverName().getString();
        if (itemName.length() > 14) itemName = itemName.substring(0, 13) + "…";

        String neededStr = formatPt(needed);
        String detailStr = "  [" + itemName + " " + durPct + "%]";

        if (currentRaw >= needed) {
            return Optional.of(HudLine.of(base
                            .append(Component.translatable(K_MEND_NEED, neededStr).withStyle(C_MEND_OK))
                            .append(Component.literal(detailStr).withStyle(C_MEND_NONE))
            ));
        } else {
            String lackStr = formatPt(needed - currentRaw);
            return Optional.of(HudLine.of(base
                            .append(Component.translatable(K_MEND_LACK, lackStr).withStyle(C_MEND_WARN))
                            .append(Component.literal(detailStr).withStyle(C_MEND_NONE))
            ));
        }
    }

    // 根据配置构建经验修补行
    public static List<HudLine> buildMendingLines(LocalPlayer player) {
        List<HudLine> result = new ArrayList<>();
        HudConfig.MendingSlot slot = HudConfig.MENDING_SLOT.get();

        if (slot == HudConfig.MendingSlot.MAINHAND || slot == HudConfig.MendingSlot.BOTH) {
            buildMendingRepair(player, InteractionHand.MAIN_HAND, K_LABEL_MAIN)
                    .ifPresent(result::add);
        }
        if (slot == HudConfig.MendingSlot.OFFHAND || slot == HudConfig.MendingSlot.BOTH) {
            buildMendingRepair(player, InteractionHand.OFF_HAND, K_LABEL_OFF)
                    .ifPresent(result::add);
        }
        return result;
    }

    // 动态分隔线
    // 根据像素宽度动态生成分隔线，由渲染层传入目标宽度（单位：像素）
    public static HudLine buildSeparator(int targetPixelWidth, net.minecraft.client.gui.Font font) {
        int charWidth = font.width(SEP_CHAR);
        if (charWidth <= 0) charWidth = 1;
        int count = Math.max(1, targetPixelWidth / charWidth);
        return HudLine.of(Component.literal(SEP_CHAR.repeat(count)).withStyle(C_SEP));
    }

    // 事件日志行列表（最多 N 行，由 HudConfig.EVENT_LOG_LINES 控制）
    public static List<HudLine> buildEventLog() {
        List<HudLine> list = new ArrayList<>();
        for (XpEventTracker.XpLogEntry xpLogEntry : XpEventTracker.getVisibleEntries()) {
            boolean isGain = xpLogEntry.delta() >= 0;
            ChatFormatting color = isGain ? C_LOG_GAIN : C_LOG_LOSS;
            String sign = isGain ? "+" : "";
            String text = sign + formatPt(xpLogEntry.delta());

            HudLine apply = HudLine.of(Component.literal(text)
                    .withStyle(color)
                    .append(" ")
                    .append(xpLogEntry.displayInfo()));
            list.add(apply);
        }
        return list;
    }

    // ========== 辅助方法 ========== //
    // 创建灰色标签片段
    private static MutableComponent label(String translationKey) {
        return Component.translatable(translationKey).withStyle(C_LABEL);
    }

    // 创建白色的数值片段
    private static MutableComponent value(String text) {
        return Component.literal(text).withStyle(C_VALUE);
    }

    // 将整数格式化为带千位窄空格分隔符的字符串，并附加单位
    static String formatPt(int n) {
        return formatInt(n) + "pt";
    }

    // 千位分隔符格式化整数
    private static String formatInt(int n) {
        String s = String.valueOf(Math.abs(n));
        StringBuilder sb = new StringBuilder();
        int offset = s.length() % 3;
        for (int i = 0; i < s.length(); i++) {
            if (i > 0 && (i - offset) % 3 == 0) sb.append('\u202F');
            sb.append(s.charAt(i));
        }
        return (n < 0 ? "-" : "") + sb;
    }
}
