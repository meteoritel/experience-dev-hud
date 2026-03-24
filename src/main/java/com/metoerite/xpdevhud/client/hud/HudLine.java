package com.metoerite.xpdevhud.client.hud;

import net.minecraft.network.chat.Component;

public record HudLine(Component content) {

    // 用已有 Component 创建（保留其样式）
    public static HudLine of(Component component) {
        return new HudLine(component);
    }

    // 创建一条空白分隔行
    public static HudLine empty() {
        return new HudLine(Component.empty());
    }
}
