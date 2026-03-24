package com.metoerite.xpdevhud.config;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

public class HudConfig {
    public static final ModConfigSpec SPEC;

    // 总开关
    public static final ModConfigSpec.BooleanValue HUD_ENABLED;

    // 位置
    public static final ModConfigSpec.IntValue OFFSET_X;
    public static final ModConfigSpec.IntValue OFFSET_Y;

    // ========== 创造模式显示信息项 ========== //
    // XP 信息显示项
    public static final ModConfigSpec.BooleanValue SHOW_LEVEL;
    public static final ModConfigSpec.BooleanValue SHOW_RAW_XP;
    public static final ModConfigSpec.BooleanValue SHOW_XP_TO_NEXT;
    public static final ModConfigSpec.BooleanValue SHOW_PROGRESS_PCT;
    public static final ModConfigSpec.BooleanValue SHOW_PROGRESS_BAR;
    public static final ModConfigSpec.IntValue BAR_WIDTH;

    // 经验修补信息
    public static final ModConfigSpec.BooleanValue SHOW_MENDING_REPAIR;
    public static final ModConfigSpec.EnumValue<MendingSlot> MENDING_SLOT;

    // 事件日志
    public static final ModConfigSpec.BooleanValue SHOW_EVENT_LOG;
    public static final ModConfigSpec.IntValue EVENT_LOG_LINES;
    public static final ModConfigSpec.IntValue EVENT_LOG_TTL_MS;

    // 行为
    public static final ModConfigSpec.BooleanValue CREATIVE_ONLY;

    // 经验修补主手副手槽位枚举
    public enum MendingSlot {
        MAINHAND, OFFHAND, BOTH
    }

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("XpDev HUD Configuration").push("hud");

        HUD_ENABLED = builder
                .comment("Master switch for the HUD overlay.")
                .define("enabled", true);

        builder.push("position");
        OFFSET_X = builder
                .comment("HUD X offset from top-left corner (pixels).")
                .defineInRange("offsetX", 4, 0, 1920);
        OFFSET_Y = builder
                .comment("HUD Y offset from top-left corner (pixels).")
                .defineInRange("offsetY", 4, 0, 1080);
        builder.pop();

        builder.push("display");

        SHOW_LEVEL = builder
                .comment("Show XP level.")
                .define("showLevel", true);
        SHOW_RAW_XP = builder
                .comment("Show total raw XP points.")
                .define("showRawXp", true);
        SHOW_XP_TO_NEXT = builder
                .comment("Show XP points needed to reach next level.")
                .define("showXpToNext", true);
        SHOW_PROGRESS_PCT = builder
                .comment("Show progress percentage within current level.")
                .define("showProgressPct", true);
        SHOW_PROGRESS_BAR = builder
                .comment("Show ASCII progress bar.")
                .define("showProgressBar", false);
        BAR_WIDTH = builder
                .comment("Width of the ASCII progress bar in characters.")
                .defineInRange("barWidth", 20, 5, 50);

        builder.push("mending");
        SHOW_MENDING_REPAIR = builder
                .comment("Show how much raw XP is needed to fully repair Mending-enchanted",
                        "items in the selected hand slot(s).")
                .define("showMendingRepair", true);
        MENDING_SLOT = builder
                .comment("Which hand slot(s) to check for Mending items.",
                        "MAINHAND = main hand only | OFFHAND = off hand only | BOTH = both hands")
                .defineEnum("mendingSlot", MendingSlot.BOTH);
        builder.pop();

        SHOW_EVENT_LOG = builder
                .comment("Show recent XP change event log.")
                .define("showEventLog", true);
        EVENT_LOG_LINES = builder
                .comment("Maximum number of log entries to display on screen.")
                .defineInRange("eventLogLines", 4, 1, 10);
        EVENT_LOG_TTL_MS = builder
                .comment("How long (ms) each log entry remains visible.")
                .defineInRange("eventLogTtlMs", 6000, 1000, 30000);

        builder.pop();

        builder.push("behavior");
        CREATIVE_ONLY = builder
                .comment("Only show HUD when the player is in Creative mode.")
                .define("creativeOnly", true);
        builder.pop();

        builder.pop();

        SPEC = builder.build();
    }

    public static void register(ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, SPEC, "xpdevhud-client.toml");
    }
}
