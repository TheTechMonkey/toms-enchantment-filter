package com.techmonkey.tomsenchantmentfilter;

import com.tom.storagemod.inventory.filter.ItemFilter;
import com.tom.storagemod.item.FilterItem;
import com.tom.storagemod.util.BlockFaceReference;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

public final class EnchantmentAwareFilterItem extends FilterItem {
    public EnchantmentAwareFilterItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public ItemFilter createFilter(BlockFaceReference face, ItemStack stack) {
        return new EnchantmentAwarePredicate(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context,
            TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag type) {
        super.appendHoverText(stack, context, display, tooltip, type);
        EnchantmentMode mode = TomsEnchantmentFilter.getMode(stack);
        tooltip.accept(Component.translatable("tooltip.toms_enchantment_filter.description").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable(
            "tooltip.toms_enchantment_filter.mode",
            Component.translatable(mode.translationKey())).withStyle(ChatFormatting.AQUA));
        tooltip.accept(Component.translatable("tooltip.toms_enchantment_filter.controls").withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
