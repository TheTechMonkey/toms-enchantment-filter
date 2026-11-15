package com.techmonkey.tomsenchantmentfilter;

import com.mojang.serialization.Codec;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTabs;

public final class TomsEnchantmentFilter implements ModInitializer {
    public static final String MOD_ID = "toms_enchantment_filter";
    public static final Identifier FILTER_ID = Identifier.fromNamespaceAndPath(MOD_ID, "enchantment_aware_filter");
    public static final ResourceKey<Item> FILTER_KEY = ResourceKey.create(Registries.ITEM, FILTER_ID);

    public static final DataComponentType<Integer> ENCHANTMENT_MODE = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        Identifier.fromNamespaceAndPath(MOD_ID, "enchantment_mode"),
        DataComponentType.<Integer>builder()
            .persistent(Codec.INT)
            .networkSynchronized(ByteBufCodecs.VAR_INT)
            .build()
    );

    public static final Item ENCHANTMENT_AWARE_FILTER = Registry.register(
        BuiltInRegistries.ITEM,
        FILTER_KEY,
        new EnchantmentAwareFilterItem(new Item.Properties()
            .setId(FILTER_KEY)
            .stacksTo(1)
            .component(ENCHANTMENT_MODE, EnchantmentMode.ANY.ordinal()))
    );

    @Override
    public void onInitialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS)
            .register(output -> output.accept(ENCHANTMENT_AWARE_FILTER));
    }

    public static EnchantmentMode getMode(ItemStack stack) {
        return EnchantmentMode.fromId(stack.getOrDefault(ENCHANTMENT_MODE, EnchantmentMode.ANY.ordinal()));
    }
}
