package com.metoerite.xpdevhud.client.hud;

import net.minecraft.client.player.LocalPlayer;

public enum DisplayMode {

    // 创造模式：显示完整调试信息，包含原始 XP、进度条、Mending 计算、事件日志
    CREATIVE,

    // 生存模式：显示简化信息
    SURVIVAL,

    // HUD 已禁用，不渲染任何内容
    DISABLED;

    public static DisplayMode resolve(LocalPlayer player, boolean creativeOnly, boolean hudEnabled) {
        if (!hudEnabled) return DISABLED;

        boolean isCreative = player.isCreative();

        if (isCreative) return CREATIVE;

        // 仅在 creativeOnly=false 时显示简化 HUD
        if (!creativeOnly) return SURVIVAL;

        return DISABLED;
    }
}
