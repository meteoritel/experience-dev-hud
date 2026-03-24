package com.metoerite.xpdevhud.platform;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;

import java.util.Optional;

// neoforge 1.21.1 平台的实现
public class NeoForgePlatformHelper implements IPlatformHelper {
    @Override
    public int getEnchantmentLevel(ItemStack stack, Enchantment enchantment) {
        if (stack.isEmpty() || enchantment == null) return 0;

        ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
        if (enchantments == null) return 0;

        for (Holder<Enchantment> holder : enchantments.keySet()) {
            if (holder.value() == enchantment) {
                return enchantments.getLevel(holder);
            }
        }
        return 0;
    }

    @Override
    public Optional<Enchantment> getMendingEnchantment(Level level) {
        if (level == null) return Optional.empty();
        var registry = level.registryAccess().registry(Registries.ENCHANTMENT);
        return registry.flatMap(reg -> reg.getOptional(Enchantments.MENDING));
    }

    @Override
    public String getPlatformName() {
        return "NeoForge 1.21.1";
    }

}
