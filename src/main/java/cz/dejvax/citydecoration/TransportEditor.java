package cz.dejvax.citydecoration;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.*;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.*;
import net.minecraft.network.chat.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import static net.minecraft.commands.Commands.*;
import static com.mojang.brigadier.arguments.IntegerArgumentType.*;
import static com.mojang.brigadier.arguments.StringArgumentType.*;

public final class TransportEditor {
    /** Rechecked for each command; no retained selection can bypass range/protection. */
    public static TransportBoardEntity editable(ServerPlayer player, BlockPos pos) {
        var level = player.level();
        if (!player.mayBuild() || player.isSpectator()) throw new IllegalArgumentException("Nemáš oprávnění upravovat tabuli.");
        if (player.position().distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) > 64 || !level.hasChunkAt(pos))
            throw new IllegalArgumentException("Přibliž se k tabuli na nejvýše 8 bloků.");
        var state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof TransportBoardBlock block)) throw new IllegalArgumentException("Tady není dopravní tabule.");
        var head = block.head(state, pos);
        if (!level.hasChunkAt(head)) throw new IllegalArgumentException("Tabule není načtená.");
        var base = head.below(block.height() - 1);
        for (int i=0; i<block.height(); i++) {
            var part = base.above(i);
            var partState = level.getBlockState(part);
            if (!partState.is(block) || partState.getValue(FurnitureBlock.SEGMENT) != i
                    || partState.getValue(FurnitureBlock.FACING) != state.getValue(FurnitureBlock.FACING))
                throw new IllegalArgumentException("Tabule je neúplná.");
            if (!level.getWorldBorder().isWithinBounds(part) || !level.mayInteract(player, part)
                    || !player.mayUseItemAt(part, Direction.UP, ItemStack.EMPTY))
                throw new IllegalArgumentException("Tabule je v chráněné oblasti.");
        }
        if (!(level.getBlockEntity(head) instanceof TransportBoardEntity board)) throw new IllegalArgumentException("Chybí data tabule.");
        return board;
    }
    public static void open(ServerPlayer player, BlockPos pos) {
        try {
            var board = editable(player, pos);
            var head = board.getBlockPos();
            String prefix = "/transport set " + head.getX() + " " + head.getY() + " " + head.getZ() + " ";
            player.sendSystemMessage(Component.literal("Dopravní tabule: klikni na řádek, uprav příkaz a potvrď Enter. Max. 48 znaků. Odjezdy se zadávají ručně."));
            for (int i=0;i<BoardText.LINE_COUNT;i++) {
                String value = board.lines().get(i);
                final String command = prefix + (i+1) + " " + value;
                player.sendSystemMessage(Component.literal("[" + (i+1) + "] " + (value.isEmpty() ? "(prázdný)" : value))
                    .withStyle(style -> style.withColor(net.minecraft.ChatFormatting.AQUA)
                        .withClickEvent(new ClickEvent.SuggestCommand(command))));
            }
            player.sendSystemMessage(Component.literal("Pro smazání: /transport clear " + head.getX()+" "+head.getY()+" "+head.getZ()+" <řádek>"));
        } catch (IllegalArgumentException ex) { player.sendSystemMessage(Component.literal(ex.getMessage())); }
    }
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(literal("transport").executes(c -> {
            c.getSource().sendSuccess(() -> Component.literal("Prázdnou rukou klikni na označník nebo informační tabuli. /transport set <x y z> <1–4> <text>; /transport clear <x y z> <1–4>"), false);
            return 1;
        }).then(literal("set").then(argument("pos", BlockPosArgument.blockPos()).then(argument("line", integer(1,4))
            .then(argument("text", greedyString()).executes(c -> edit(c, getString(c,"text")))))))
          .then(literal("clear").then(argument("pos", BlockPosArgument.blockPos()).then(argument("line", integer(1,4))
            .executes(c -> edit(c, ""))))));
    }
    private static int edit(CommandContext<CommandSourceStack> context, String value) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var player = context.getSource().getPlayerOrException();
        try {
            var pos = BlockPosArgument.getLoadedBlockPos(context,"pos");
            editable(player,pos).setLine(getInteger(context,"line") - 1, value);
            context.getSource().sendSuccess(() -> Component.literal("Řádek tabule uložen."), false);
            return 1;
        } catch (IllegalArgumentException ex) { context.getSource().sendFailure(Component.literal(ex.getMessage())); return 0; }
    }
    private TransportEditor() {}
}
