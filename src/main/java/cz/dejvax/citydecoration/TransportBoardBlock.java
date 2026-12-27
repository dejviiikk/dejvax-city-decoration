package cz.dejvax.citydecoration;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Only the head owns data; all parts open the same editor. */
public final class TransportBoardBlock extends FurnitureBlock implements EntityBlock {
    public TransportBoardBlock(Properties properties, FurnitureGeometry.ObjectShape shape) { super(properties, shape); }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(SEGMENT) == height() - 1 ? new TransportBoardEntity(pos, state) : null;
    }
    public BlockPos head(BlockState state, BlockPos pos) { return pos.above(height() - 1 - state.getValue(SEGMENT)); }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer serverPlayer) TransportEditor.open(serverPlayer, head(state, pos));
        return InteractionResult.SUCCESS;
    }
}
