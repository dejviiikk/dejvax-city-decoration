package cz.dejvax.citydecoration;

import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.*;
import java.util.*;

public final class TransportBoardEntity extends BlockEntity {
    private final String[] lines = new String[BoardText.LINE_COUNT];
    public TransportBoardEntity(BlockPos pos, BlockState state) {
        super(CityDecoration.BOARD_ENTITY, pos, state);
        var defaults = BoardText.defaults(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath());
        for (int i = 0; i < lines.length; i++) lines[i] = defaults.get(i);
    }
    public List<String> lines() { return List.copyOf(Arrays.asList(lines)); }
    @Override public void preRemoveSideEffects(BlockPos pos,BlockState newState) {
        if(level!=null && !level.isClientSide() && getBlockState().getBlock() instanceof TransportBoardBlock block
                && getBlockState().getValue(FurnitureBlock.SEGMENT)==block.height()-1 && !newState.is(block)) {
            var base=worldPosition.below(block.height()-1);
            if(level.getBlockState(base).is(block)) {
                var entity=level.getBlockEntity(base);
                if(!(entity instanceof TransportBoardEntity)) {
                    entity=new TransportBoardEntity(base,level.getBlockState(base));level.setBlockEntity(entity);
                }
                var backup=(TransportBoardEntity)entity;
                for(int i=0;i<4;i++)backup.setLine(i,lines[i]);
            }
        }
        super.preRemoveSideEffects(pos,newState);
    }
    public void setLine(int index, String value) {
        if (index < 0 || index >= lines.length) throw new IllegalArgumentException("Řádek musí být 1 až 4.");
        lines[index] = BoardText.validate(value);
        setChanged();
        backup();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
    }
    public void backup() {
        if(level!=null && !level.isClientSide() && getBlockState().getBlock() instanceof TransportBoardBlock block
                && getBlockState().getValue(FurnitureBlock.SEGMENT)==block.height()-1) {
            var base=worldPosition.below(block.height()-1);
            if(level.getBlockState(base).is(block)) {
                if(!(level.getBlockEntity(base) instanceof TransportBoardEntity)) level.setBlockEntity(new TransportBoardEntity(base,level.getBlockState(base)));
                var target=(TransportBoardEntity)level.getBlockEntity(base);
                for(int i=0;i<4;i++)target.lines[i]=lines[i];
                target.setChanged();
            }
        }
    }
    @Override protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        for (int i = 0; i < lines.length; i++) {
            try { lines[i] = BoardText.validate(input.getStringOr("line_" + i, lines[i])); }
            catch (IllegalArgumentException ex) { lines[i] = ""; }
        }
    }
    @Override protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        for (int i = 0; i < lines.length; i++) output.putString("line_" + i, lines[i]);
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup) { return saveWithoutMetadata(lookup); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
