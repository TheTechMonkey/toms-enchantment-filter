package com.techmonkey.tomsenchantmentfilter.mixin;

import com.techmonkey.tomsenchantmentfilter.EnchantmentAwareFilterItem;
import com.techmonkey.tomsenchantmentfilter.EnchantmentMode;
import com.techmonkey.tomsenchantmentfilter.EnchantmentModeMenuAccess;
import com.techmonkey.tomsenchantmentfilter.TomsEnchantmentFilter;
import com.tom.storagemod.inventory.filter.SimpleItemFilter;
import com.tom.storagemod.menu.AbstractFilteredMenu;
import com.tom.storagemod.menu.ItemFilterMenu;
import java.util.function.BooleanSupplier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemFilterMenu.class)
public abstract class ItemFilterMenuMixin extends AbstractFilteredMenu implements EnchantmentModeMenuAccess {
    @Unique
    private static final int TOMSEF_MODE_BUTTON_ID = 4;

    @Shadow
    private SimpleItemFilter filter;

    @Unique
    private int tomsEnchantmentFilter$mode;

    protected ItemFilterMenuMixin(MenuType<?> type, int containerId, Inventory inventory) {
        super(type, containerId, inventory);
    }

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;)V", at = @At("TAIL"))
    private void tomsEnchantmentFilter$addClientModeSlot(int containerId, Inventory inventory, CallbackInfo ci) {
        tomsEnchantmentFilter$addModeSlot();
    }

    @Inject(
        method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lcom/tom/storagemod/inventory/filter/SimpleItemFilter;Ljava/util/function/BooleanSupplier;Ljava/lang/Runnable;)V",
        at = @At("TAIL")
    )
    private void tomsEnchantmentFilter$addServerModeSlot(
            int containerId, Inventory inventory, SimpleItemFilter simpleFilter,
            BooleanSupplier isValid, Runnable refresh, CallbackInfo ci) {
        ItemStack stack = ((AbstractSimpleItemFilterAccessor) (Object) simpleFilter)
            .tomsEnchantmentFilter$getStack();
        tomsEnchantmentFilter$mode = TomsEnchantmentFilter.getMode(stack).ordinal();
        tomsEnchantmentFilter$addModeSlot();
    }

    @Unique
    private void tomsEnchantmentFilter$addModeSlot() {
        addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return tomsEnchantmentFilter$mode;
            }

            @Override
            public void set(int value) {
                tomsEnchantmentFilter$mode = value;
            }
        });
    }

    @Inject(method = "clickMenuButton", at = @At("HEAD"), cancellable = true)
    private void tomsEnchantmentFilter$handleModeButton(
            Player player, int id, CallbackInfoReturnable<Boolean> cir) {
        if (id != TOMSEF_MODE_BUTTON_ID || filter == null) {
            return;
        }

        ItemStack stack = ((AbstractSimpleItemFilterAccessor) (Object) filter)
            .tomsEnchantmentFilter$getStack();
        if (!(stack.getItem() instanceof EnchantmentAwareFilterItem)) {
            return;
        }

        EnchantmentMode next = TomsEnchantmentFilter.getMode(stack).next();
        stack.set(TomsEnchantmentFilter.ENCHANTMENT_MODE, next.ordinal());
        tomsEnchantmentFilter$mode = next.ordinal();
        cir.setReturnValue(true);
    }

    @Override
    public int tomsEnchantmentFilter$getMode() {
        return tomsEnchantmentFilter$mode;
    }

    @Override
    public void tomsEnchantmentFilter$setMode(int mode) {
        tomsEnchantmentFilter$mode = mode;
    }
}
