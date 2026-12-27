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
    public void setLine(int index, String value) {
        if (index < 0 || index >= lines.length) throw new IllegalArgumentException("Řádek musí být 1 až 4.");
        lines[index] = BoardText.validate(value);
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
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
