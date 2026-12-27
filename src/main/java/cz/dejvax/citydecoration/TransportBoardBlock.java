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

/** Head is authoritative; base keeps a removal-time backup for upper-part drops. */
public final class TransportBoardBlock extends FurnitureBlock implements EntityBlock {
    public TransportBoardBlock(Properties properties, FurnitureGeometry.ObjectShape shape) { super(properties, shape); }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TransportBoardEntity(pos, state);
    }
    public BlockPos head(BlockState state, BlockPos pos) { return pos.above(height() - 1 - state.getValue(SEGMENT)); }
    @Override protected InteractionResult useItemOn(net.minecraft.world.item.ItemStack stack,BlockState state,Level level,BlockPos pos,
            Player player,net.minecraft.world.InteractionHand hand,BlockHitResult hit) {
        return stack.isEmpty()?InteractionResult.TRY_WITH_EMPTY_HAND:InteractionResult.PASS;
    }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer serverPlayer) DecorationNetworking.open(serverPlayer, pos);
        return InteractionResult.SUCCESS;
    }
}
