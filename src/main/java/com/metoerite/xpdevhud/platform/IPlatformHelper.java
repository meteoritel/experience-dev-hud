package com.metoerite.xpdevhud.platform;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;

import java.util.Optional;

public interface IPlatformHelper {
    /**
     * 获取物品栈上指定附魔的等级。
     * <p>
     * NeoForge 1.21.1：附魔以 Holder 形式存储，需从 Registry 解析。<br>
     * Forge    1.20.1：直接调用 EnchantmentHelper.getItemEnchantmentLevel(enchantment, stack)。
     *
     * @param stack      目标物品栈
     * @param enchantment 目标附魔（由调用方通过 Registry 或 BuiltInRegistries 获取）
     * @return 附魔等级，0 表示未附魔
     */
    int getEnchantmentLevel(ItemStack stack, Enchantment enchantment);

    /**
     * 从当前世界的注册表中查找 Mending 附魔。
     * <p>
     * NeoForge 1.21.1：附魔存在于世界注册表（level.registryAccess()），不在 BuiltInRegistries。<br>
     * Forge    1.20.1：Enchantments.MENDING 直接可用，或通过 ForgeRegistries.ENCHANTMENTS 获取。
     *
     * @param level 当前世界，用于访问动态注册表（客户端侧传 Minecraft.getInstance().level）
     * @return Mending 附魔实例，若不存在（极罕见）则返回 null
     */
    Optional<Enchantment> getMendingEnchantment(Level level);

    /**
     * 返回当前运行平台的描述字符串，用于日志与调试。
     * 示例："NeoForge 1.21.1" / "Forge 1.20.1"
     */
    String getPlatformName();
}
