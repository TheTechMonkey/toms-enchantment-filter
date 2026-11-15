package com.techmonkey.tomsenchantmentfilter.mixin;

import com.techmonkey.tomsenchantmentfilter.EnchantmentMode;
import com.techmonkey.tomsenchantmentfilter.EnchantmentModeMenuAccess;
import com.tom.storagemod.menu.ItemFilterMenu;
import com.tom.storagemod.screen.AbstractFilteredScreen;
import com.tom.storagemod.screen.ItemFilterScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemFilterScreen.class)
public abstract class ItemFilterScreenMixin extends AbstractFilteredScreen<ItemFilterMenu> {
    @Unique
    private static final int TOMSEF_MODE_BUTTON_ID = 4;

    @Unique
    private Button tomsEnchantmentFilter$modeButton;

    protected ItemFilterScreenMixin(ItemFilterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void tomsEnchantmentFilter$addModeButton(CallbackInfo ci) {
        if (!(title.getContents() instanceof TranslatableContents contents)
                || !contents.getKey().equals("item.toms_enchantment_filter.enchantment_aware_filter")) {
            return;
        }

        tomsEnchantmentFilter$modeButton = Button.builder(
            tomsEnchantmentFilter$buttonLabel(),
            button -> tomsEnchantmentFilter$cycleMode()
        ).bounds(leftPos - 18, topPos + 41, 18, 18).build();
        addRenderableWidget(tomsEnchantmentFilter$modeButton);
        tomsEnchantmentFilter$refreshButton();
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void tomsEnchantmentFilter$refreshModeButton(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        tomsEnchantmentFilter$refreshButton();
    }

    @Unique
    private void tomsEnchantmentFilter$cycleMode() {
        EnchantmentModeMenuAccess access = (EnchantmentModeMenuAccess) menu;
        access.tomsEnchantmentFilter$setMode(
            EnchantmentMode.fromId(access.tomsEnchantmentFilter$getMode()).next().ordinal());
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, TOMSEF_MODE_BUTTON_ID);
        }
        tomsEnchantmentFilter$refreshButton();
    }

    @Unique
    private Component tomsEnchantmentFilter$buttonLabel() {
        EnchantmentMode mode = EnchantmentMode.fromId(
            ((EnchantmentModeMenuAccess) menu).tomsEnchantmentFilter$getMode());
        return Component.translatable("button.toms_enchantment_filter.mode." + switch (mode) {
            case ANY -> "any";
            case ENCHANTED -> "enchanted";
            case UNENCHANTED -> "unenchanted";
        });
    }

    @Unique
    private void tomsEnchantmentFilter$refreshButton() {
        if (tomsEnchantmentFilter$modeButton == null) {
            return;
        }
        EnchantmentMode mode = EnchantmentMode.fromId(
            ((EnchantmentModeMenuAccess) menu).tomsEnchantmentFilter$getMode());
        tomsEnchantmentFilter$modeButton.setMessage(tomsEnchantmentFilter$buttonLabel());
        tomsEnchantmentFilter$modeButton.setTooltip(Tooltip.create(Component.translatable(
            "tooltip.toms_enchantment_filter.mode_button",
            Component.translatable(mode.translationKey()))));
    }
}
