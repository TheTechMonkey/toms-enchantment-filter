package com.techmonkey.tomsenchantmentfilter.mixin;

import com.tom.storagemod.util.AbstractSimpleItemFilter;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractSimpleItemFilter.class)
public interface AbstractSimpleItemFilterAccessor {
    @Accessor("stack")
    ItemStack tomsEnchantmentFilter$getStack();
}
