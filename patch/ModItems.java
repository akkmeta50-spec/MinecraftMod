package ru.romych.vapormotion;

import java.util.function.Function;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class ModItems {
    public static final Item VAPOR_DEVICE = register(
            "vapor_device",
            properties -> new SmokeItem(properties, 40, 3, 2, 0.12f, 14, 12),
            new Item.Properties().stacksTo(1)
    );

    public static final Item NEBULA_VAPE = register(
            "nebula_vape",
            properties -> new SmokeItem(properties, 44, 4, 2, 0.135f, 16, 10),
            new Item.Properties().stacksTo(1)
    );

    public static final Item WOODEN_PIPE = register(
            "wooden_pipe",
            properties -> new SmokeItem(properties, 52, 3, 1, 0.13f, 16, 14),
            new Item.Properties().stacksTo(1)
    );

    public static final Item GLASS_PIPE = register(
            "glass_pipe",
            properties -> new SmokeItem(properties, 36, 3, 2, 0.105f, 14, 12),
            new Item.Properties().stacksTo(1)
    );

    private static final ResourceKey<CreativeModeTab> TAB_KEY = ResourceKey.create(
            BuiltInRegistries.CREATIVE_MODE_TAB.key(),
            Identifier.fromNamespaceAndPath(VaporMotion.MOD_ID, "items")
    );

    private static final CreativeModeTab TAB = FabricItemGroup.builder()
            .icon(() -> new ItemStack(VAPOR_DEVICE))
            .title(Component.translatable("itemGroup.vapormotion"))
            .displayItems((parameters, output) -> {
                output.accept(VAPOR_DEVICE);
                output.accept(NEBULA_VAPE);
                output.accept(WOODEN_PIPE);
                output.accept(GLASS_PIPE);
            })
            .build();

    private ModItems() {
    }

    private static <T extends Item> T register(String name, Function<Item.Properties, T> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(
                Registries.ITEM,
                Identifier.fromNamespaceAndPath(VaporMotion.MOD_ID, name)
        );
        T item = factory.apply(properties.setId(key));
        Registry.register(BuiltInRegistries.ITEM, key, item);
        return item;
    }

    public static void initialize() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, TAB_KEY, TAB);
    }
}
