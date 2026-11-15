package com.techmonkey.tomsenchantmentfilter;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public enum EnchantmentMode {
    ANY("tooltip.toms_enchantment_filter.mode.any"),
    ENCHANTED("tooltip.toms_enchantment_filter.mode.enchanted"),
    UNENCHANTED("tooltip.toms_enchantment_filter.mode.unenchanted");

    private final String translationKey;

    EnchantmentMode(String translationKey) {
        this.translationKey = translationKey;
    }

    public String translationKey() {
        return translationKey;
    }

    public EnchantmentMode next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public boolean matches(ItemStack stack) {
        boolean enchanted = EnchantmentHelper.hasAnyEnchantments(stack);
        return switch (this) {
            case ANY -> true;
            case ENCHANTED -> enchanted;
            case UNENCHANTED -> !enchanted;
        };
    }

    public static EnchantmentMode fromId(int id) {
        return id >= 0 && id < values().length ? values()[id] : ANY;
    }
}
