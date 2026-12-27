package cz.dejvax.citydecoration;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.shapes.CollisionContext;

public class FurnitureGameTests {
    private static void place(GameTestHelper h, FurnitureBlock block, BlockPos pos, Direction facing) {
        h.setBlock(pos.below(), Blocks.STONE);
        var context = new DirectionalPlaceContext(h.getLevel(), h.absolutePos(pos), facing,
            new ItemStack(block.asItem()), Direction.UP);
        var result = ((BlockItem) block.asItem()).place(context);
        h.assertTrue(result.consumesAction(), "BlockItem must place complete furniture");
    }

    @GameTest public void allFortyTwoItemsPlaceWithMatchingCollision(GameTestHelper h) {
        h.assertTrue(CityDecoration.BLOCKS.size() == 42, "42 decoration items required");
        int index = 0;
        for (var entry : CityDecoration.BLOCKS.entrySet()) {
            var block = entry.getValue();
            h.assertTrue(h.getLevel().getServer().getRecipeManager().byKey(net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.RECIPE, CityDecoration.id(entry.getKey()))).isPresent(), "Recipe must load in Minecraft 26.3");
            var pos = new BlockPos(index % 7 + 1, 1, index / 7 + 1);
            place(h, block, pos, Direction.NORTH);
            for (int part = 0; part < block.height(); part++) {
                var state = h.getBlockState(pos.above(part));
                h.assertTrue(state.is(block) && state.getValue(FurnitureBlock.SEGMENT) == part, "Every vertical cell must exist");
                var shape = state.getShape(h.getLevel(), h.absolutePos(pos.above(part)), CollisionContext.empty());
                h.assertTrue(!shape.isEmpty() && shape.bounds().minY >= 0 && shape.bounds().maxY <= 1, "Collision must stay inside its cell");
            }
            index++;
        }
        h.runAfterDelay(5, () -> {
            int j = 0;
            for (var block : CityDecoration.BLOCKS.values()) {
                var base = new BlockPos(j % 7 + 1, 1, j / 7 + 1);
                for (int part = 0; part < block.height(); part++) h.assertBlockPresent(block, base.above(part));
                j++;
            }
            h.succeed();
        });
    }

    @GameTest public void lampsIlluminateAndUpperBreakDropsExactlyOneItem(GameTestHelper h) {
        var lamp = CityDecoration.BLOCKS.get("street_lamp");
        var modern = CityDecoration.BLOCKS.get("modern_street_lamp");
        var pos = new BlockPos(2,1,2);
        place(h, lamp, pos, Direction.NORTH);
        place(h, modern, new BlockPos(6,1,2), Direction.EAST);
        place(h, CityDecoration.BLOCKS.get("led_street_lamp"), new BlockPos(2,1,5), Direction.NORTH);
        place(h, CityDecoration.BLOCKS.get("twin_street_lamp"), new BlockPos(6,1,5), Direction.EAST);
        h.startSequence().thenWaitUntil(() -> {
            h.assertTrue(Block.getDrops(h.getBlockState(pos.above(2)), h.getLevel(), h.absolutePos(pos.above(2)), null).isEmpty(), "Upper segment must have empty loot");
            h.assertTrue(Block.getDrops(h.getBlockState(pos), h.getLevel(), h.absolutePos(pos), null).size() == 1, "Base segment must drop one item");
            for (int x : new int[]{2,6}) for(int z:new int[]{2,5}) {
                h.assertTrue(h.getLevel().getBrightness(LightLayer.BLOCK, h.absolutePos(new BlockPos(x,3,z))) == 15, "Lamp head emits level 15");
                h.assertTrue(h.getLevel().getBrightness(LightLayer.BLOCK, h.absolutePos(new BlockPos(x,3,z-1))) >= 14, "Light must propagate into adjacent air");
            }
        }).thenExecute(() -> h.getLevel().destroyBlock(h.absolutePos(pos.above(2)), true)).thenWaitUntil(() -> {
                for (int i=0;i<3;i++) h.assertBlockPresent(Blocks.AIR, pos.above(i));
                h.assertItemEntityCountIs(lamp.asItem(), pos, 3, 1);
        }).thenSucceed();
    }

    @GameTest public void obstructedAndWetPlacementIsRejected(GameTestHelper h) {
        var block = CityDecoration.BLOCKS.get("bus_shelter");
        var pos = new BlockPos(2,1,2);
        h.setBlock(pos.below(), Blocks.STONE);
        for (var obstruction : new Block[]{Blocks.STONE, Blocks.WATER}) {
            h.setBlock(pos.above(2), obstruction);
            var context = new DirectionalPlaceContext(h.getLevel(), h.absolutePos(pos), Direction.NORTH,
                new ItemStack(block.asItem()), Direction.UP);
            h.assertTrue(!((BlockItem)block.asItem()).place(context).consumesAction(), "Occupied upper cell must reject placement");
            h.assertBlockPresent(Blocks.AIR, pos);
            h.assertBlockPresent(obstruction, pos.above(2));
        }
        h.succeed();
    }

    @GameTest public void supportLossRemovesColumnAndRotationsMatchModels(GameTestHelper h) {
        var block = CityDecoration.BLOCKS.get("bus_shelter");
        var pos = new BlockPos(2,1,2);
        place(h, block, pos, Direction.NORTH);
        var state = block.defaultBlockState();
        h.assertTrue(state.rotate(Rotation.CLOCKWISE_90).getValue(FurnitureBlock.FACING) == Direction.EAST, "Model rotation must agree with state");
        var north = state.getShape(h.getLevel(), h.absolutePos(pos));
        var east = state.rotate(Rotation.CLOCKWISE_90).getShape(h.getLevel(), h.absolutePos(pos));
        h.assertTrue(Math.abs(north.bounds().minZ - east.bounds().minX) > 0.1, "Asymmetric shelter collision must rotate");
        h.setBlock(pos.below(), Blocks.AIR);
        h.runAfterDelay(5, () -> {
            for (int i=0;i<3;i++) h.assertBlockPresent(Blocks.AIR, pos.above(i));
            h.assertItemEntityCountIs(block.asItem(), pos.below(), 4, 1);
            h.succeed();
        });
    }
}
