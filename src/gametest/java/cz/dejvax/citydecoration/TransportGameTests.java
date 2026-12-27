package cz.dejvax.citydecoration;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;

public class TransportGameTests {
    private static void place(GameTestHelper h, FurnitureBlock block, BlockPos pos) {
        if (!block.suspended()) h.setBlock(pos.below(), Blocks.STONE);
        var result = ((BlockItem)block.asItem()).place(new DirectionalPlaceContext(h.getLevel(), h.absolutePos(pos),
            Direction.NORTH, new ItemStack(block.asItem()), Direction.UP));
        h.assertTrue(result.consumesAction(), "Transport object must place");
    }
    @GameTest public void boardDataPersistsAndTopBreakDropsOneCleanItem(GameTestHelper h) {
        var block = CityDecoration.BLOCKS.get("czech_bus_stop");
        var pos = new BlockPos(2,1,2);
        place(h, block, pos);
        var head = h.absolutePos(pos.above());
        h.assertTrue(h.getLevel().getBlockEntity(h.absolutePos(pos)) == null, "Base must not duplicate data");
        var board = (TransportBoardEntity)h.getLevel().getBlockEntity(head);
        board.setLine(0,"Náměstí Míru"); board.setLine(1,"135 | Centrum");
        var saved = board.saveWithFullMetadata(h.getLevel().registryAccess());
        var restored = (TransportBoardEntity)BlockEntity.loadStatic(head, board.getBlockState(), saved, h.getLevel().registryAccess());
        h.assertTrue(restored != null && restored.lines().equals(board.lines()), "World serialization preserves Czech text");
        h.assertTrue(board.getUpdatePacket() != null && board.getUpdateTag(h.getLevel().registryAccess()).contains("line_0"), "Client sync carries text");
        h.getLevel().destroyBlock(head,true);
        h.runAfterDelay(5, () -> {
            h.assertBlockPresent(Blocks.AIR,pos); h.assertBlockPresent(Blocks.AIR,pos.above());
            h.assertTrue(h.getLevel().getBlockEntity(head) == null, "Removed marker must not leave data");
            h.assertItemEntityCountIs(block.asItem(),pos,3,1);
            h.succeed();
        });
    }
    @GameTest public void suspendedWireAndFlushRailGeometry(GameTestHelper h) {
        var wire = CityDecoration.BLOCKS.get("overhead_wire");
        var pos = new BlockPos(2,4,2);
        place(h, wire,pos);
        var state = h.getBlockState(pos);
        h.assertTrue(state.getCollisionShape(h.getLevel(),h.absolutePos(pos)).isEmpty(), "Decorative overhead wire must not obstruct movement");
        place(h,CityDecoration.BLOCKS.get("tram_road_track"),new BlockPos(4,1,2));
        h.assertTrue(h.getBlockState(new BlockPos(4,1,2)).getShape(h.getLevel(),h.absolutePos(new BlockPos(4,1,2))).bounds().maxY == 1,
            "Tram rails must be flush with a one-metre road surface");
        var rail = FurnitureGeometry.OBJECTS.get("tram_road_track").parts()[0][1];
        double centre = (rail[0]+rail[3])/32;
        h.assertTrue(Math.abs(2-2*centre-1.435) < .000001, "Two adjacent opposing rail strips must give 1435 mm gauge");
        h.runAfterDelay(5, () -> { h.assertBlockPresent(wire,pos); h.succeed(); });
    }
    @GameTest public void commandsEditOnlyNearbyPermittedBoards(GameTestHelper h) {
        var server = h.getLevel().getServer();
        var cookie = CommonListenerCookie.createInitial(new GameProfile(java.util.UUID.randomUUID(),"transport-test"),false);
        var player = new ServerPlayer(server,h.getLevel(),cookie.gameProfile(),cookie.clientInformation());
        var connection = new Connection(PacketFlow.SERVERBOUND); new EmbeddedChannel(connection);
        server.getPlayerList().placeNewPlayer(connection,player,cookie);
        try {
            player.setGameMode(GameType.CREATIVE);
            server.getPlayerList().op(new net.minecraft.server.players.NameAndId(player.getGameProfile()),
                java.util.Optional.of(net.minecraft.server.permissions.LevelBasedPermissionSet.GAMEMASTER), java.util.Optional.of(true));
            var pos = new BlockPos(2,1,2);
            var block = CityDecoration.BLOCKS.get("departure_display"); place(h,block,pos);
            var head = h.absolutePos(pos.above());
            player.setPos(head.getX()+.5,head.getY()+.5,head.getZ()+2);
            String prefix = "transport set "+head.getX()+" "+head.getY()+" "+head.getZ()+" 1 ";
            server.getCommands().performPrefixedCommand(player.createCommandSourceStack(),prefix+"22 | Bílá Hora | 14:32");
            var board = (TransportBoardEntity)h.getLevel().getBlockEntity(head);
            h.assertTrue(board.lines().getFirst().equals("22 | Bílá Hora | 14:32"),"Command must update manual departure text");
            player.setGameMode(GameType.SPECTATOR);
            server.getCommands().performPrefixedCommand(player.createCommandSourceStack(),prefix+"Rejected");
            h.assertTrue(!board.lines().getFirst().equals("Rejected"),"Spectators must not edit");
            player.setGameMode(GameType.CREATIVE); player.setPos(head.getX()+20,head.getY(),head.getZ());
            server.getCommands().performPrefixedCommand(player.createCommandSourceStack(),prefix+"Remote");
            h.assertTrue(!board.lines().getFirst().equals("Remote"),"Remote editing must be rejected");
            player.setPos(head.getX()+.5,head.getY()+.5,head.getZ()+2);
            server.getCommands().performPrefixedCommand(player.createCommandSourceStack(),prefix+"a".repeat(49));
            h.assertTrue(board.lines().getFirst().equals("22 | Bílá Hora | 14:32"),"Invalid length must preserve saved text");
            server.getCommands().performPrefixedCommand(player.createCommandSourceStack(),
                "transport clear "+head.getX()+" "+head.getY()+" "+head.getZ()+" 1");
            h.assertTrue(board.lines().getFirst().isEmpty(),"Clear must remove selected line");
            h.succeed();
        } finally { server.getPlayerList().remove(player); }
    }
}
