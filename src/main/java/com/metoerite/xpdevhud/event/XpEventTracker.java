package com.metoerite.xpdevhud.event;

import com.metoerite.xpdevhud.XpDevHudMod;
import com.metoerite.xpdevhud.config.HudConfig;
import com.metoerite.xpdevhud.util.XpMath;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

@EventBusSubscriber(modid = XpDevHudMod.MOD_ID, value = Dist.CLIENT)
public class XpEventTracker {

    // 日志记录类
    public record XpLogEntry(
            long timestampMs,
            int delta,
            XpSource source,
            String label
    ) {
        public Component displayInfo() {
            return label.isEmpty()
                    ? Component.translatable(source.translationKey())
                    : Component.translatable(source.translationKey() + ".labeled", label);
        }
    }

    // 来源
    public enum XpSource {
        ORB,
        COMMAND,
        OTHER;

        public String translationKey() {
            return "tracker.xpdevhud.source." + name().toLowerCase();
        }
    }

    // 外部声明的待消耗记录
    private record PendingEntry(int delta, XpSource source, String label) {}

    // ========== 经验变化记录 ========== //
    // 内部缓冲：最多保留 MAX_HISTORY 条历史
    private static final int MAX_HISTORY = 128;
    private static final Deque<XpLogEntry> history = new ArrayDeque<>();
    private static final Deque<PendingEntry> pendingQueue = new ArrayDeque<>();

    // 上一 tick 的原始 XP，用于差值计算
    private static int lastRawXp = -1;

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof LocalPlayer player)) return;
        if (Minecraft.getInstance().level == null) return;

        // 仅在创造模式追踪日志
        if (HudConfig.CREATIVE_ONLY.get() && !player.isCreative()) {
            lastRawXp = -1;
            pendingQueue.clear();
            return;
        }

        int currentRaw = XpMath.rawXpFromPlayer(player.experienceLevel, player.experienceProgress);

        if (lastRawXp >= 0 && currentRaw != lastRawXp) {
            int tickDelta = currentRaw - lastRawXp;
            recordDelta(tickDelta);
        }

        lastRawXp = currentRaw;
        // 未被消耗的 pending（本 tick 没检测到对应变化）保留到下一 tick 再匹配，
        // 超过 2 tick 仍未匹配则丢弃，防止脏数据堆积。
        evictStalePending();
    }

    private static void recordDelta(int tickDelta) {
        // 尝试精确匹配
        PendingEntry matched = null;
        for (PendingEntry p : pendingQueue) {
            if (p.delta() == tickDelta) {
                matched = p;
                break;
            }
        }

        if (matched != null) {
            pendingQueue.remove(matched);
            pushEntry(new XpLogEntry(System.currentTimeMillis(), tickDelta, matched.source(), matched.label()));
        } else {
            // 没有匹配的外部声明 → 经验球或未声明的其他来源，默认 ORB
            pushEntry(new XpLogEntry(System.currentTimeMillis(), tickDelta, XpSource.ORB, ""));
        }
    }

    // 清理已在队列中等待超过 2 tick的 pending，防止误匹配
    private static void evictStalePending() {
        while (pendingQueue.size() > 8) {
            pendingQueue.pollLast();
        }
    }

    // ========== 公共API ========== //
    public static void markPending(int delta, XpSource source, String label) {
        pendingQueue.addFirst(new PendingEntry(delta, source, label == null ? "" : label));
    }

    public static void markPending(int delta, XpSource source) {
        markPending(delta, source, "");
    }

    // 返回当前应在 HUD 上显示的条目列表
    public static List<XpLogEntry> getVisibleEntries() {
        long now = System.currentTimeMillis();
        long ttl = HudConfig.EVENT_LOG_TTL_MS.get();
        int maxLines = HudConfig.EVENT_LOG_LINES.get();

        List<XpLogEntry> result = new ArrayList<>();

        for (XpLogEntry entry : history) {
            if (now - entry.timestampMs() > ttl) break;
            result.add(entry);
            if (result.size() >= maxLines) break;
        }
        return result;
    }

    // 返回完整历史记录
    public static List<XpLogEntry> getHistory(int lines) {
        if (lines <= 0) return new ArrayList<>(history);
        List<XpLogEntry> result = new ArrayList<>();
        for (XpLogEntry e : history) {
            result.add(e);
            if (result.size() >= lines) break;
        }
        return result;
    }

    // 清空所有历史记录
    public static void clearHistory() {
        history.clear();
        pendingQueue.clear();
        lastRawXp = -1;
    }

    // ========== 辅助方法 ========== //
    private static void pushEntry(XpLogEntry entry) {
        history.addFirst(entry);
        while (history.size() > MAX_HISTORY) {
            history.removeLast();
        }
    }
}
