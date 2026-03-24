package com.metoerite.xpdevhud.util;

import net.minecraft.world.item.ItemStack;

// 原版的经验计算公式
public final class XpMath {
    private XpMath() {}

    // ── 基础公式 ──────────────────────────────────────────────

    // 返回从 level 升到 level+1 所需的原始 XP 点数
    public static int xpToNextLevel(int level) {
        if (level <= 15) return 2 * level + 7;
        if (level <= 30) return 5 * level - 38;
        return 9 * level - 158;
    }

    // 返回达到指定 level 累计所需的原始 XP 总量（从 0 级算起）
    public static int totalXpForLevel(int level) {
        if (level <= 16) return level * level + 6 * level;
        if (level <= 31) return (int) (2.5 * level * level - 40.5 * level + 360);
        return (int) (4.5 * level * level - 162.5 * level + 2220);
    }

    /**
     * 根据玩家当前等级与等级内已积累的经验进度计算玩家持有的原始 XP 总量。
     *
     * @param level         玩家当前等级
     * @param levelProgress 等级内进度（Player#experienceProgress，0.0~1.0）
     */
    public static int rawXpFromPlayer(int level, float levelProgress) {
        int base   = totalXpForLevel(level);
        int toNext = xpToNextLevel(level);
        return base + Math.round(toNext * levelProgress);
    }

    /**
     * 计算距升到下一级还缺多少原始 XP 点数。
     *
     * @param level         玩家当前等级
     * @param levelProgress 等级内进度（0.0~1.0）
     */
    public static int xpNeededToNextLevel(int level, float levelProgress) {
        int toNext = xpToNextLevel(level);
        return toNext - Math.round(toNext * levelProgress);
    }

    // 将进度值（0.0~1.0）转换为整数百分比（0~100）
    public static int progressPercent(float levelProgress) {
        return Math.round(levelProgress * 100f);
    }

    // ── Mending 修复计算 ──────────────────────────────────────
    //
    // 经验修补机制（来源：Minecraft Wiki "Mending"词条）：
    //   拾取经验球时，优先将 XP 用于修复持有的 Mending 工具，
    //   转换率为：每消耗 2 点原始 XP，修复 1 点耐久。
    //   多个 Mending 工具同时存在时，游戏随机选其中一件。

    /**
     * 计算将物品从当前耐久修复至满耐久所需消耗的原始 XP 点数。
     *
     * @param stack 目标物品栈（调用方自行确认已附魔 Mending）
     * @return 所需原始 XP 点数；物品已满耐久返回 0；
     *         物品无耐久系统（maxDamage == 0）返回 -1 供调用方过滤。
     */
    public static int xpToFullRepair(ItemStack stack) {
        if (stack.isEmpty()) return -1;
        int maxDamage = stack.getMaxDamage();
        if (maxDamage <= 0) return -1;

        int currentDamage = stack.getDamageValue(); // 0 = 满耐久
        if (currentDamage <= 0) return 0;

        // 每 2 XP 修复 1 耐久，向上取整
        return (int) Math.ceil(currentDamage * 2.0);
    }

    /**
     * 判断给定原始 XP 是否足以将目标物品修复至满耐久。
     *
     * @param currentRawXp 玩家当前原始 XP 总量
     * @param stack        目标物品栈
     * @return true = XP 充足可完全修复
     */
    public static boolean canFullyRepairWithXp(int currentRawXp, ItemStack stack) {
        int needed = xpToFullRepair(stack);
        return needed >= 0 && currentRawXp >= needed;
    }

    /**
     * 返回修复完成后玩家将剩余的原始 XP 点数。
     * XP 不足以完全修复时返回 0。
     *
     * @param currentRawXp 玩家当前原始 XP 总量
     * @param stack        目标物品栈
     */
    public static int remainingXpAfterRepair(int currentRawXp, ItemStack stack) {
        int needed = xpToFullRepair(stack);
        if (needed <= 0) return currentRawXp;
        return Math.max(0, currentRawXp - needed);
    }

}
