package com.metoerite.xpdevhud.command;

import com.metoerite.xpdevhud.XpDevHudMod;
import com.metoerite.xpdevhud.client.hud.HudRenderer;
import com.metoerite.xpdevhud.event.XpEventTracker;
import com.metoerite.xpdevhud.util.XpMath;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.List;

@EventBusSubscriber(modid = XpDevHudMod.MOD_ID)
public class XpDevCommand {
    private XpDevCommand() {}

    private static final String LABEL_SET = "/xpdev set";
    private static final String LABEL_LEVELS = "/xpdev add levels";
    private static final String LABEL_RAW = "/xpdev add raw";
    private static final String LABEL_RESET = "/xpdev reset";

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("xpdev")
                        .requires(src -> src.hasPermission(2))
                        .then(setCommand())
                        .then(addCommand())
                        .then(resetCommand())
                        .then(logCommand())
                        .then(hudCommand())
        );
    }

    // =========== 子命令构建 ========== //
    // 将玩家经验等级精确设置为指定值
    // /xpdev set levels <amount>
    private static LiteralArgumentBuilder<CommandSourceStack> setCommand() {
        return Commands.literal("set")
                .then(Commands.argument("level", IntegerArgumentType.integer(0, 32767))
                        .executes(ctx -> {
                            int level = IntegerArgumentType.getInteger(ctx, "level");
                            ServerPlayer player = ctx.getSource().getPlayerOrException();

                            int prevRaw = XpMath.rawXpFromPlayer(
                                    player.experienceLevel, player.experienceProgress);

                            player.setExperienceLevels(level);
                            player.setExperiencePoints(0);

                            int delta = XpMath.rawXpFromPlayer(
                                    player.experienceLevel, player.experienceProgress) - prevRaw;

                            if (delta != 0) {
                                XpEventTracker.markPending(delta, XpEventTracker.XpSource.COMMAND, LABEL_SET);
                            }

                            ctx.getSource().sendSuccess(
                                    () -> Component.translatable("commands.xpdevhud.set.success", level),
                                    false);
                            return level;
                        })
                );
    }

    // 增减经验等级
    // /xpdev add levels <amount>
    // /xpdev add raw <points>
    private static LiteralArgumentBuilder<CommandSourceStack> addCommand() {
        return Commands.literal("add")
                .then(addLevelsNode())
                .then(addRawNode());
    }

    // 按等级增减
    private static LiteralArgumentBuilder<CommandSourceStack> addLevelsNode() {
        return Commands.literal("levels")
                .then(Commands.argument("amount", IntegerArgumentType.integer())
                        .executes(ctx -> {
                            int amount = IntegerArgumentType.getInteger(ctx, "amount");
                            ServerPlayer player = ctx.getSource().getPlayerOrException();

                            int prevRaw = XpMath.rawXpFromPlayer(
                                    player.experienceLevel, player.experienceProgress);

                            player.giveExperienceLevels(amount);

                            int delta = XpMath.rawXpFromPlayer(
                                    player.experienceLevel, player.experienceProgress) - prevRaw;

                            if (delta != 0) {
                                XpEventTracker.markPending(delta, XpEventTracker.XpSource.COMMAND, LABEL_LEVELS);
                            }

                            ctx.getSource().sendSuccess(
                                    () -> Component.translatable("commands.xpdevhud.add.success", amount),
                                    false);
                            return amount;
                        })
                );
    }

    // 按 xp 点数增减
    private static LiteralArgumentBuilder<CommandSourceStack> addRawNode() {
        return Commands.literal("raw")
                .then(Commands.argument("points", IntegerArgumentType.integer())
                        .executes(ctx -> {
                            int points = IntegerArgumentType.getInteger(ctx, "points");
                            ServerPlayer player = ctx.getSource().getPlayerOrException();

                            player.giveExperiencePoints(points);

                            if (points != 0) {
                                XpEventTracker.markPending(points, XpEventTracker.XpSource.COMMAND, LABEL_RAW);
                            }

                            ctx.getSource().sendSuccess(
                                    () -> Component.translatable("commands.xpdevhud.add_raw.success", points),
                                    false);
                            return points;
                        })
                );
    }


    // 将经验等级全部归零
    // /xpdev reset
    private static LiteralArgumentBuilder<CommandSourceStack> resetCommand() {
        return Commands.literal("reset")
                .executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();

                    int prevRaw = XpMath.rawXpFromPlayer(
                            player.experienceLevel, player.experienceProgress);

                    player.setExperienceLevels(0);
                    player.setExperiencePoints(0);

                    if (prevRaw != 0) {
                        XpEventTracker.markPending(-prevRaw, XpEventTracker.XpSource.COMMAND, LABEL_RESET);
                    }

                    ctx.getSource().sendSuccess(
                            () -> Component.translatable("commands.xpdevhud.reset.success"),
                            false);
                    return 1;
                });
    }

    // 打印最近 N 条 XP 事件记录（默认 10 条）
    // /xpdev log [lines]
    private static LiteralArgumentBuilder<CommandSourceStack> logCommand() {
        return Commands.literal("log")
                .executes(ctx -> sendLog(ctx.getSource(), 10))
                .then(Commands.argument("lines", IntegerArgumentType.integer(1, 128))
                        .executes(ctx -> sendLog(
                                ctx.getSource(),
                                IntegerArgumentType.getInteger(ctx, "lines")))
                );
    }

    // 切换 HUD 可见性
    // /xpdev hud toggle
    private static LiteralArgumentBuilder<CommandSourceStack> hudCommand() {
        return Commands.literal("hud")
                .then(Commands.literal("toggle")
                        .executes(ctx -> {
                            HudRenderer.toggleHud();
                            boolean visible = HudRenderer.isHudVisible();
                            ctx.getSource().sendSuccess(
                                    () -> Component.translatable(
                                            visible ? "commands.xpdevhud.hud.show"
                                                    : "commands.xpdevhud.hud.hide"),
                                    false);
                            return visible ? 1 : 0;
                        })
                );
    }

    // 日志命令
    private static int sendLog(CommandSourceStack source, int lines) {
        List<XpEventTracker.XpLogEntry> entries = XpEventTracker.getHistory(lines);
        if (entries.isEmpty()) {
            source.sendSuccess(
                    () -> Component.translatable("commands.xpdevhud.log.empty"),
                    false);
            return 0;
        }

        source.sendSuccess(
                () -> Component.translatable("commands.xpdevhud.log.header", entries.size()),
                false);

        for (XpEventTracker.XpLogEntry e : entries) {
            String sign = e.delta() >= 0 ? "+" : "";
            long secsAgo = (System.currentTimeMillis() - e.timestampMs()) / 1000L;
            String timeStr = secsAgo + "s ago";
            Component display = e.displayInfo();
            source.sendSuccess(
                    () -> Component.translatable(
                            "commands.xpdevhud.log.entry",
                            sign + e.delta(),
                            display,
                            timeStr),
                    false);
        }
        return entries.size();
    }
}
