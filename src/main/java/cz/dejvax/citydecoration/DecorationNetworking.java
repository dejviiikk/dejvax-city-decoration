package cz.dejvax.citydecoration;

import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import java.util.*;

public final class DecorationNetworking {
    private record Session(Object dimension,BlockPos pos,FurnitureBlock block,Object entity,UUID token,long expires,
                           List<BlockState> states,DecorationConfig original){}
    private record Clipboard(String family,DecorationConfig config){}
    private static final Map<UUID,Session> SESSIONS=new HashMap<>();
    private static final Map<UUID,Clipboard> CLIPBOARD=new HashMap<>();
    public static void initialize(){
        PayloadTypeRegistry.clientboundPlay().register(DecorationPackets.Open.TYPE,DecorationPackets.Open.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(DecorationPackets.Result.TYPE,DecorationPackets.Result.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(DecorationPackets.Edit.TYPE,DecorationPackets.Edit.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(DecorationPackets.Edit.TYPE,(payload,context)->{
            ServerPlayNetworking.send(context.player(),apply(context.player(),payload));
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler,server)->{
            SESSIONS.remove(handler.player.getUUID());CLIPBOARD.remove(handler.player.getUUID());
        });
    }
    public static BlockPos base(ServerPlayer player,BlockPos pos){
        var level=player.level();
        if(!player.isAlive() || player.isSpectator() || !player.mayBuild() || !level.hasChunkAt(pos)
            || player.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)>64) throw new IllegalArgumentException("Out of reach");
        var state=level.getBlockState(pos);
        if(!(state.getBlock() instanceof FurnitureBlock block)) throw new IllegalArgumentException("Not a decoration");
        var base=pos.below(state.getValue(FurnitureBlock.SEGMENT));
        for(int i=0;i<block.height();i++){
            var part=base.above(i); var other=level.getBlockState(part);
            if(!other.is(block) || other.getValue(FurnitureBlock.SEGMENT)!=i
                || !level.getWorldBorder().isWithinBounds(part) || !level.mayInteract(player,part)
                || !player.mayUseItemAt(part,Direction.UP,ItemStack.EMPTY)) throw new IllegalArgumentException("Protected or incomplete decoration");
        }
        return base;
    }
    public static DecorationPackets.Open begin(ServerPlayer player,BlockPos pos){
        try{
            var base=base(player,pos);var level=player.level();var block=(FurnitureBlock)level.getBlockState(base).getBlock();
            var token=UUID.randomUUID();var config=block.configuration(level,base);var states=new ArrayList<BlockState>();
            for(int i=0;i<block.height();i++) states.add(level.getBlockState(base.above(i)));
            SESSIONS.put(player.getUUID(),new Session(level.dimension(),base,block,level.getBlockEntity(base.above(block.height()-1)),token,
                level.getGameTime()+12000,List.copyOf(states),config));
            return new DecorationPackets.Open(base,token,block.isBoard(),config);
        }catch(IllegalArgumentException ex){return null;}
    }
    public static void open(ServerPlayer player,BlockPos pos){
        var packet=begin(player,pos);if(packet!=null)ServerPlayNetworking.send(player,packet);
    }
    private static String family(FurnitureBlock block){
        return block.isBoard()?"boards":DecorationInventory.group(BuiltInRegistries.BLOCK.getKey(block).getPath());
    }
    public static DecorationPackets.Result apply(ServerPlayer player,DecorationPackets.Edit packet){
        var session=SESSIONS.get(player.getUUID());
        var empty=new DecorationConfig(List.of("","","",""),0,0);
        try{
            if(session==null || !session.token.equals(packet.token()) || !session.pos.equals(packet.pos())
                || !session.dimension.equals(player.level().dimension()) || session.expires<player.level().getGameTime()
                || !base(player,packet.pos()).equals(session.pos) || packet.action()<0 || packet.action()>2
                || player.level().getBlockState(session.pos).getBlock()!=session.block
                || player.level().getBlockEntity(session.pos.above(session.block.height()-1))!=session.entity)
                throw new IllegalArgumentException("Expired editor session");
            var current=session.block.configuration(player.level(),session.pos);
            boolean changed=!current.equals(session.original);
            for(int i=0;i<session.block.height();i++) changed|=!player.level().getBlockState(session.pos.above(i)).equals(session.states.get(i));
            if(changed)return new DecorationPackets.Result(packet.pos(),1,current);
            if(packet.action()==1){CLIPBOARD.put(player.getUUID(),new Clipboard(family(session.block),packet.config()));return new DecorationPackets.Result(packet.pos(),4,packet.config());}
            if(packet.action()==2){
                var clip=CLIPBOARD.get(player.getUUID());
                return new DecorationPackets.Result(packet.pos(),clip!=null&&clip.family.equals(family(session.block))?3:5,
                    clip!=null&&clip.family.equals(family(session.block))?clip.config:current);
            }
            var draft=packet.config();
            // Validate new collision before mutating any part; rotation cannot trap nearby entities.
            var direction=new Direction[]{Direction.NORTH,Direction.EAST,Direction.SOUTH,Direction.WEST}[draft.rotation()];
            for(int i=0;i<session.block.height();i++){
                var pos=session.pos.above(i);var state=player.level().getBlockState(pos).setValue(FurnitureBlock.FACING,direction);
                if(!player.level().isUnobstructed(state,pos,net.minecraft.world.phys.shapes.CollisionContext.empty()))
                    throw new IllegalArgumentException("Rotation obstructed");
            }
            session.block.applyConfiguration(player.level(),session.pos,draft);SESSIONS.remove(player.getUUID());
            return new DecorationPackets.Result(packet.pos(),0,draft);
        }catch(IllegalArgumentException ex){SESSIONS.remove(player.getUUID());return new DecorationPackets.Result(packet.pos(),2,empty);}
    }
    private DecorationNetworking(){}
}
