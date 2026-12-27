package cz.dejvax.citydecoration;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.*;
import net.minecraft.resources.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.*;
import java.util.*;

public final class CityDecoration implements ModInitializer {
    public static final String ID = "dejvax_city_decoration";
    public static final Map<String, FurnitureBlock> BLOCKS = new LinkedHashMap<>();
    public static BlockEntityType<TransportBoardEntity> BOARD_ENTITY;
    public static DataComponentType<DecorationConfig> CONFIG;
    public static Item EDITOR;
    public static CreativeModeTab TAB;
    public static Identifier id(String path) { return Identifier.fromNamespaceAndPath(ID, path); }

    @Override public void onInitialize() {
        CONFIG = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,id("decoration_config"),
            DataComponentType.<DecorationConfig>builder().persistent(DecorationConfig.CODEC).networkSynchronized(DecorationConfig.STREAM).build());
        for (var entry : FurnitureGeometry.OBJECTS.entrySet()) {
            var name = entry.getKey();
            var geometry = entry.getValue();
            var key = ResourceKey.create(Registries.BLOCK, id(name));
            var properties = BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.METAL)
                .strength(2.5f, 6.0f).sound(SoundType.METAL).noOcclusion()
                .pushReaction(PushReaction.IMMOVEABLE)
                .lightLevel(state -> geometry.lamp() && state.getValue(FurnitureBlock.SEGMENT) == geometry.height() - 1 ? 15 : 0);
            var block = Registry.register(BuiltInRegistries.BLOCK, key, geometry.board()
                ? new TransportBoardBlock(properties, geometry) : new FurnitureBlock(properties, geometry));
            BLOCKS.put(name, block);
            var itemKey = ResourceKey.create(Registries.ITEM, id(name));
            Registry.register(BuiltInRegistries.ITEM, itemKey,
                new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
        }
        var boardBlocks = new HashSet<Block>();
        BLOCKS.values().stream().filter(FurnitureBlock::isBoard).forEach(boardBlocks::add);
        BOARD_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("transport_board"),
            new BlockEntityType<>(TransportBoardEntity::new, boardBlocks));
        CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) -> TransportEditor.register(dispatcher));
        EDITOR = Registry.register(BuiltInRegistries.ITEM,id("decoration_editor"),new DecorationTool(
            new Item.Properties().setId(ResourceKey.create(Registries.ITEM,id("decoration_editor"))).stacksTo(1)));
        TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,id("decorations"),FabricCreativeModeTab.builder()
            .title(Component.translatable("itemGroup.dejvax_city_decoration"))
            .icon(() -> EDITOR.getDefaultInstance())
            .displayItems((parameters,output)->DecorationInventory.items().forEach(output::accept)).build());
        DecorationNetworking.initialize();
    }
}
