package cz.dejvax.citydecoration;

import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;

/** Vertical parts occupy real cells. All geometry is in metres / 16 model units. */
public class FurnitureBlock extends Block {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty SEGMENT = IntegerProperty.create("segment", 0, 2);
    public static final IntegerProperty VARIANT = IntegerProperty.create("variant", 0, 3);
    private final FurnitureGeometry.ObjectShape geometry;
    private final VoxelShape[][] shapes = new VoxelShape[3][4];

    public FurnitureBlock(Properties properties, FurnitureGeometry.ObjectShape geometry) {
        super(properties);
        this.geometry = geometry;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SEGMENT, 0).setValue(VARIANT,0));
        for (int part = 0; part < 3; part++) for (int turn = 0; turn < 4; turn++) {
            VoxelShape shape = Shapes.empty();
            if (part < geometry.height()) for (double[] box : geometry.parts()[part]) {
                double x1 = box[0], z1 = box[2], x2 = box[3], z2 = box[5];
                for (int t = 0; t < turn; t++) {
                    double nextX1 = 16 - z2, nextX2 = 16 - z1;
                    z1 = x1; z2 = x2; x1 = nextX1; x2 = nextX2;
                }
                shape = Shapes.or(shape, Block.box(x1, box[1], z1, x2, box[4], z2));
            }
            shapes[part][turn] = shape.optimize();
        }
    }

    public int height() { return geometry.height(); }
    public boolean suspended() { return geometry.suspended(); }
    public boolean isBoard() { return geometry.board(); }
    private static int turn(Direction facing) {
        return switch (facing) { case EAST -> 1; case SOUTH -> 2; case WEST -> 3; default -> 0; };
    }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes[state.getValue(SEGMENT)][turn(state.getValue(FACING))];
    }
    @Override protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return suspended() ? Shapes.empty() : getShape(state, level, pos, context);
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SEGMENT, VARIANT);
    }
    @Override protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }
    @Override protected BlockState mirror(BlockState state, Mirror mirror) {
        return rotate(state, mirror.getRotation(state.getValue(FACING)));
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        var level = context.getLevel();
        var pos = context.getClickedPos();
        if (pos.getY() + height() > level.getMaxY() + 1 || (!suspended() && !canSupportCenter(level, pos.below(), Direction.UP))) return null;
        for (int i = 0; i < height(); i++) {
            var target = pos.above(i);
            if (!level.getWorldBorder().isWithinBounds(target)) return null;
            if (context.getPlayer() != null && (!level.mayInteract(context.getPlayer(), target)
                    || !context.getPlayer().mayUseItemAt(target, context.getClickedFace(), context.getItemInHand()))) return null;
            if (!level.getBlockState(target).canBeReplaced(context) || !level.getFluidState(target).isEmpty()) return null;
            var part = defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(SEGMENT, i);
            if (!level.isUnobstructed(part, target, CollisionContext.empty())) return null;
        }
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }
    @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        for (int i = 1; i < height(); i++) level.setBlock(pos.above(i), state.setValue(SEGMENT, i), UPDATE_ALL);
        var config = stack.get(CityDecoration.CONFIG);
        if (config != null && !level.isClientSide()) applyConfiguration(level,pos,config);
    }
    public DecorationConfig configuration(Level level, BlockPos base) {
        var state=level.getBlockState(base);
        var lines=java.util.List.of("","","","");
        if (isBoard() && level.getBlockEntity(base.above(height()-1)) instanceof TransportBoardEntity board) lines=board.lines();
        return new DecorationConfig(lines,state.getValue(VARIANT),switch(state.getValue(FACING)) {
            case EAST->1;case SOUTH->2;case WEST->3;default->0;
        });
    }
    public void applyConfiguration(Level level, BlockPos base, DecorationConfig config) {
        var direction=new Direction[]{Direction.NORTH,Direction.EAST,Direction.SOUTH,Direction.WEST}[config.rotation()];
        for(int i=0;i<height();i++) {
            var pos=base.above(i); var old=level.getBlockState(pos);
            if(!old.is(this)) throw new IllegalArgumentException("Incomplete decoration");
            level.setBlock(pos,old.setValue(FACING,direction).setValue(VARIANT,config.variant()),UPDATE_ALL);
        }
        if (isBoard() && level.getBlockEntity(base.above(height()-1)) instanceof TransportBoardEntity board)
            for(int i=0;i<4;i++) board.setLine(i,config.lines().get(i));
    }
    @Override protected java.util.List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        var drops=super.getDrops(state,params);
        var origin=params.getOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN);
        if(state.getValue(SEGMENT)!=0) {
            if(origin!=null && params.getLevel().getBlockEntity(BlockPos.containing(origin)) instanceof TransportBoardEntity head)head.backup();
            return drops;
        }
        if(origin!=null) {
            var pos=BlockPos.containing(origin);
            var lines=java.util.List.of("","","","");
            if(isBoard()) {
                if(params.getLevel().getBlockEntity(pos.above(height()-1)) instanceof TransportBoardEntity board) lines=board.lines();
                else if(params.getLevel().getBlockEntity(pos) instanceof TransportBoardEntity backup) lines=backup.lines();
                else if(params.getOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY) instanceof TransportBoardEntity backup) lines=backup.lines();
            }
            var config=new DecorationConfig(lines,state.getValue(VARIANT),turn(state.getValue(FACING)));
            for(var stack:drops) if(stack.is(asItem())) stack.set(CityDecoration.CONFIG,config);
        }
        return drops;
    }
    @Override protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        var stack=new ItemStack(asItem());
        if(level instanceof Level actual) stack.set(CityDecoration.CONFIG,configuration(actual,pos.below(state.getValue(SEGMENT))));
        return stack;
    }
    @Override protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        int segment = state.getValue(SEGMENT);
        if (segment == 0) return suspended() || canSupportCenter(level, pos.below(), Direction.UP);
        var below = level.getBlockState(pos.below());
        return segment < height() && below.is(this) && below.getValue(SEGMENT) == segment - 1
            && below.getValue(FACING) == state.getValue(FACING);
    }
    private boolean completeColumn(BlockState state, LevelReader level, BlockPos pos) {
        int segment = state.getValue(SEGMENT);
        if (segment >= height()) return false;
        var base = pos.below(segment);
        if (!suspended() && !canSupportCenter(level, base.below(), Direction.UP)) return false;
        for (int i = 0; i < height(); i++) {
            var other = level.getBlockState(base.above(i));
            if (!other.is(this) || other.getValue(SEGMENT) != i || other.getValue(FACING) != state.getValue(FACING)) return false;
        }
        return true;
    }
    @Override protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks,
            BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighbor, RandomSource random) {
        // Delay validation until the entire column has been placed.
        ticks.scheduleTick(pos, this, 1);
        return state;
    }
    @Override protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (completeColumn(state, level, pos)) return;
        var base = pos.below(state.getValue(SEGMENT));
        for (int i = 0; i < height(); i++) {
            var target = base.above(i);
            var other = level.getBlockState(target);
            if (other.is(this) && other.getValue(SEGMENT) == i && other.getValue(FACING) == state.getValue(FACING))
                level.destroyBlock(target, i == 0);
        }
    }
    @Override public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if(!level.isClientSide() && !player.isCreative() && state.getValue(SEGMENT)>0) {
            // Drop the base while its head still owns the original persisted text.
            var base=pos.below(state.getValue(SEGMENT));
            if(level.getBlockState(base).is(this)) level.destroyBlock(base,true,player);
        }
        if (!level.isClientSide() && player.isCreative()) {
            var base = pos.below(state.getValue(SEGMENT));
            for (int i = 0; i < height(); i++) {
                var target = base.above(i);
                if (!target.equals(pos) && level.getBlockState(target).is(this)) level.destroyBlock(target, false);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}
