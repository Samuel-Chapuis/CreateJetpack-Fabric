package com.possible_triangle.create_jetpack;

import com.possible_triangle.create_jetpack.block.JetpackBlock;
import com.possible_triangle.create_jetpack.item.JetpackItem;
import com.zurrtum.create.AllBlockEntityTypes;
import com.zurrtum.create.AllCreativeModeTabs;
import com.zurrtum.create.api.stress.BlockStressValues;
import com.zurrtum.create.content.equipment.armor.AllArmorMaterials;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

public final class Content {

    public static final ResourceKey<Block> JETPACK_BLOCK_KEY = blockKey("jetpack");
    public static final ResourceKey<Block> NETHERITE_JETPACK_BLOCK_KEY = blockKey("netherite_jetpack");

    public static final ResourceKey<Item> JETPACK_ITEM_KEY = itemKey("jetpack");
    public static final ResourceKey<Item> NETHERITE_JETPACK_ITEM_KEY = itemKey("netherite_jetpack");

    public static final JetpackBlock JETPACK_BLOCK = registerBlock(
        JETPACK_BLOCK_KEY,
        JetpackBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected())
    );

    public static final JetpackBlock NETHERITE_JETPACK_BLOCK = registerBlock(
        NETHERITE_JETPACK_BLOCK_KEY,
        JetpackBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.NETHERITE_BLOCK)
    );

    public static final JetpackItem JETPACK_ITEM = registerItem(
        JETPACK_ITEM_KEY,
        properties -> new JetpackItem(JETPACK_BLOCK, properties),
        AllArmorMaterials.chest(AllArmorMaterials.COPPER)
            .rarity(Rarity.RARE)
    );

    public static final JetpackItem NETHERITE_JETPACK_ITEM = registerItem(
        NETHERITE_JETPACK_ITEM_KEY,
        properties -> new JetpackItem.Layered(
            NETHERITE_JETPACK_BLOCK,
            properties,
            Identifier.fromNamespaceAndPath("create", "textures/models/armor/netherite_diving_layer.png")
        ),
        AllArmorMaterials.chest(AllArmorMaterials.NETHERITE)
            .rarity(Rarity.EPIC)
            .fireResistant()
    );

    private Content() {
    }

    private static ResourceKey<Block> blockKey(String path) {
        return ResourceKey.create(Registries.BLOCK, CreateJetpackMod.id(path));
    }

    private static ResourceKey<Item> itemKey(String path) {
        return ResourceKey.create(Registries.ITEM, CreateJetpackMod.id(path));
    }

    private static <T extends Block> T registerBlock(
        ResourceKey<Block> key,
        Function<BlockBehaviour.Properties, T> factory,
        BlockBehaviour.Properties properties
    ) {
        T block = factory.apply(properties.setId(key));
        return Registry.register(BuiltInRegistries.BLOCK, key, block);
    }

    private static <T extends Item> T registerItem(
        ResourceKey<Item> key,
        Function<Item.Properties, T> factory,
        Item.Properties properties
    ) {
        T item = factory.apply(properties.setId(key));
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static void register() {
        AllBlockEntityTypes.BACKTANK.addValidBlock(JETPACK_BLOCK);
        AllBlockEntityTypes.BACKTANK.addValidBlock(NETHERITE_JETPACK_BLOCK);

        BlockStressValues.IMPACTS.register(JETPACK_BLOCK, () -> 4.0);
        BlockStressValues.IMPACTS.register(NETHERITE_JETPACK_BLOCK, () -> 4.0);

        CreativeModeTabEvents.modifyOutputEvent(AllCreativeModeTabs.BASE_GROUP).register(output -> {
            output.accept(JETPACK_ITEM.getMaxAirStack());
            output.accept(NETHERITE_JETPACK_ITEM.getMaxAirStack());
        });
    }
}
