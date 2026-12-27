package cz.dejvax.citydecoration;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import java.util.UUID;

public final class DecorationPackets {
    public record Open(BlockPos pos, UUID token, boolean board, DecorationConfig config) implements CustomPacketPayload {
        public static final Type<Open> TYPE=new Type<>(CityDecoration.id("decoration_open"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Open> CODEC=StreamCodec.of(
            (b,p)->{b.writeBlockPos(p.pos);b.writeUUID(p.token);b.writeBoolean(p.board);DecorationConfig.STREAM.encode(b,p.config);},
            b->new Open(b.readBlockPos(),b.readUUID(),b.readBoolean(),DecorationConfig.STREAM.decode(b)));
        @Override public Type<Open> type(){return TYPE;}
    }
    /** action 0 save, 1 copy draft, 2 retrieve compatible clipboard. */
    public record Edit(BlockPos pos, UUID token, int action, DecorationConfig config) implements CustomPacketPayload {
        public static final Type<Edit> TYPE=new Type<>(CityDecoration.id("decoration_edit"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Edit> CODEC=StreamCodec.of(
            (b,p)->{b.writeBlockPos(p.pos);b.writeUUID(p.token);b.writeVarInt(p.action);DecorationConfig.STREAM.encode(b,p.config);},
            b->new Edit(b.readBlockPos(),b.readUUID(),b.readVarInt(),DecorationConfig.STREAM.decode(b)));
        @Override public Type<Edit> type(){return TYPE;}
    }
    /** status 0 saved, 1 conflict, 2 denied, 3 pasted draft, 4 copied, 5 incompatible. */
    public record Result(BlockPos pos,int status,DecorationConfig config) implements CustomPacketPayload {
        public static final Type<Result> TYPE=new Type<>(CityDecoration.id("decoration_result"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Result> CODEC=StreamCodec.of(
            (b,p)->{b.writeBlockPos(p.pos);b.writeVarInt(p.status);DecorationConfig.STREAM.encode(b,p.config);},
            b->new Result(b.readBlockPos(),b.readVarInt(),DecorationConfig.STREAM.decode(b)));
        @Override public Type<Result> type(){return TYPE;}
    }
    private DecorationPackets(){}
}
