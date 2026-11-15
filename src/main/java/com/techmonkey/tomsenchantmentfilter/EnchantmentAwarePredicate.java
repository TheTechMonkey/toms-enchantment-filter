package com.techmonkey.tomsenchantmentfilter;

import com.tom.storagemod.inventory.StoredItemStack;
import com.tom.storagemod.inventory.filter.ItemFilter;
import com.tom.storagemod.util.AbstractSimpleItemFilter;
import net.minecraft.world.item.ItemStack;

public final class EnchantmentAwarePredicate extends AbstractSimpleItemFilter implements ItemFilter {
    private final EnchantmentMode enchantmentMode;

    public EnchantmentAwarePredicate(ItemStack filterStack) {
        super(filterStack);
        this.enchantmentMode = TomsEnchantmentFilter.getMode(filterStack);
    }

    @Override
    public boolean test(StoredItemStack candidate) {
        boolean itemMatches = false;
        ItemStack candidateStack = candidate.getStack();

        for (int slot = 0; slot < filter.getContainerSize(); slot++) {
            ItemStack configured = filter.getItem(slot);
            if (configured.isEmpty()) {
                continue;
            }

            boolean same = matchNBT
                ? ItemStack.isSameItemSameComponents(candidateStack, configured)
                : ItemStack.isSameItem(candidateStack, configured);
            if (same) {
                itemMatches = true;
                break;
            }
        }

        boolean combinedMatch = itemMatches && enchantmentMode.matches(candidateStack);
        return combinedMatch == allowList;
    }

    @Override
    public boolean configMatch(ItemStack stack) {
        return stack == this.stack;
    }
}
