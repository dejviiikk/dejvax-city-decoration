package cz.dejvax.citydecoration;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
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
    public static Identifier id(String path) { return Identifier.fromNamespaceAndPath(ID, path); }

    @Override public void onInitialize() {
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
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
            .register(entries -> BLOCKS.values().forEach(entries::accept));
    }
}
