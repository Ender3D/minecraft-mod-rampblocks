package com.ndrsbox.rampblocks.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GablePaneBlock extends Block implements SimpleWaterloggedBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;
    public static final BooleanProperty MIRRORED = BooleanProperty.create("mirrored");
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final Map<Half, Map<Boolean, Map<Direction, VoxelShape>>> SHAPES = buildShapeCache();
    private final Block baseBlock;

    public GablePaneBlock(Block baseBlock, Properties properties) {
        super(properties);
        this.baseBlock = baseBlock;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(HALF, Half.BOTTOM)
                .setValue(MIRRORED, false)
                .setValue(WATERLOGGED, false));
    }

    public Block getBaseBlock() {
        return this.baseBlock;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF, MIRRORED, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(HALF)).get(state.getValue(MIRRORED)).get(state.getValue(FACING));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getShape(state, level, pos, context);
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState adjacentState, Direction direction) {
        return adjacentState.is(this) || super.skipRendering(state, adjacentState, direction);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction clickedFace = context.getClickedFace();
        Vec3 hit = context.getClickLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
        Direction facing = context.getHorizontalDirection();
        FluidState fluid = level.getFluidState(pos);

        // 1. Placed directly against a RampBlock (clicking its sloped face or top/bottom)
        BlockPos clickedBlockPos = pos.relative(clickedFace.getOpposite());
        BlockState clickedState = level.getBlockState(clickedBlockPos);
        if (clickedState.getBlock() instanceof RampBlock) {
            Direction rampFacing = clickedState.getValue(RampBlock.FACING);
            Half rampHalf = clickedState.getValue(RampBlock.HALF);
            if (clickedFace == Direction.UP || clickedFace == Direction.DOWN || clickedFace == rampFacing.getOpposite()) {
                Half paneHalf = (rampHalf == Half.BOTTOM) ? Half.TOP : Half.BOTTOM;
                Direction paneFacing = rampFacing.getClockWise();
                boolean mirrored = computeMirrorForSlope(paneFacing, rampFacing);
                return this.defaultBlockState()
                        .setValue(FACING, paneFacing)
                        .setValue(HALF, paneHalf)
                        .setValue(MIRRORED, mirrored)
                        .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
            }
        }

        // 2. Placed next to an adjacent RampBlock in the same gable wall plane
        Direction leftDir = facing.getCounterClockWise();
        Direction rightDir = facing.getClockWise();
        BlockState leftState = level.getBlockState(pos.relative(leftDir));
        BlockState rightState = level.getBlockState(pos.relative(rightDir));

        if (leftState.getBlock() instanceof RampBlock && leftState.getValue(RampBlock.FACING) == rightDir) {
            Half rampHalf = leftState.getValue(RampBlock.HALF);
            Half paneHalf = (rampHalf == Half.BOTTOM) ? Half.TOP : Half.BOTTOM;
            return this.defaultBlockState()
                    .setValue(FACING, facing)
                    .setValue(HALF, paneHalf)
                    .setValue(MIRRORED, computeMirrorForSlope(facing, rightDir))
                    .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
        }
        if (rightState.getBlock() instanceof RampBlock && rightState.getValue(RampBlock.FACING) == leftDir) {
            Half rampHalf = rightState.getValue(RampBlock.HALF);
            Half paneHalf = (rampHalf == Half.BOTTOM) ? Half.TOP : Half.BOTTOM;
            return this.defaultBlockState()
                    .setValue(FACING, facing)
                    .setValue(HALF, paneHalf)
                    .setValue(MIRRORED, computeMirrorForSlope(facing, leftDir))
                    .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
        }

        // 3. Fallback: standard quadrant-based manual placement
        Half half = (clickedFace == Direction.DOWN || (clickedFace != Direction.UP && hit.y > 0.5))
                ? Half.TOP : Half.BOTTOM;
        boolean mirrored = switch (facing) {
            case NORTH -> hit.x < 0.5;
            case SOUTH -> hit.x >= 0.5;
            case EAST -> hit.z < 0.5;
            case WEST -> hit.z >= 0.5;
            default -> false;
        };

        return this.defaultBlockState()
                .setValue(FACING, facing)
                .setValue(HALF, half)
                .setValue(MIRRORED, mirrored)
                .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
    }
    private static boolean computeMirrorForSlope(Direction paneFacing, Direction rampHighSide) {
        Direction canonical = paneFacing.getOpposite();
        Direction unmirroredHigh = switch (canonical) {
            case NORTH -> Direction.EAST;
            case SOUTH -> Direction.WEST;
            case EAST -> Direction.SOUTH;
            case WEST -> Direction.NORTH;
            default -> Direction.EAST;
        };
        return rampHighSide != unmirroredHigh;
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit
    ) {
        if (stack.getItem() instanceof BlockItem bi && bi.getBlock() instanceof GablePaneBlock) {
            if (!level.isClientSide()) {
                if (player.isShiftKeyDown()) {
                    level.setBlock(pos, state.cycle(HALF), Block.UPDATE_ALL);
                } else {
                    level.setBlock(pos, state.cycle(MIRRORED), Block.UPDATE_ALL);
                }
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    protected BlockState updateShape(
            BlockState state, LevelReader level, ScheduledTickAccess tickAccess,
            BlockPos pos, Direction direction, BlockPos neighborPos,
            BlockState neighborState, RandomSource random
    ) {
        if (state.getValue(WATERLOGGED)) {
            tickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, tickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING))).cycle(MIRRORED);
    }

    private static Map<Half, Map<Boolean, Map<Direction, VoxelShape>>> buildShapeCache() {
        Map<Half, Map<Boolean, Map<Direction, VoxelShape>>> cache = new EnumMap<>(Half.class);
        final int steps = 8;

        for (Half half : Half.values()) {
            Map<Boolean, Map<Direction, VoxelShape>> mirrorMap = new HashMap<>();
            boolean flipY = (half == Half.TOP);

            for (boolean mirrored : List.of(false, true)) {
                Map<Direction, VoxelShape> dirMap = new EnumMap<>(Direction.class);
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    VoxelShape combined = Shapes.empty();
                    Direction canonical = dir.getOpposite();
                    for (int i = 0; i < steps; i++) {
                        float y0 = i / (float) steps;
                        float y1 = (i + 1) / (float) steps;
                        float minX = i / (float) steps;
                        combined = Shapes.or(combined, rotatedBox(minX, y0, 0.4375f, 1.0f, y1, 0.5625f, canonical, flipY, mirrored));
                    }
                    dirMap.put(dir, combined.optimize());
                }
                mirrorMap.put(mirrored, dirMap);
            }
            cache.put(half, mirrorMap);
        }
        return cache;
    }

    private static VoxelShape rotatedBox(
            float x0, float y0, float z0, float x1, float y1, float z1,
            Direction facing, boolean flipY, boolean mirrorX
    ) {
        if (mirrorX) {
            float tmp = x0;
            x0 = 1.0f - x1;
            x1 = 1.0f - tmp;
        }
        if (flipY) {
            float tmp = y0;
            y0 = 1.0f - y1;
            y1 = 1.0f - tmp;
        }
        return switch (facing) {
            case EAST -> Shapes.box(1.0f - z1, y0, x0, 1.0f - z0, y1, x1);
            case SOUTH -> Shapes.box(1.0f - x1, y0, 1.0f - z1, 1.0f - x0, y1, 1.0f - z0);
            case WEST -> Shapes.box(z0, y0, 1.0f - x1, z1, y1, 1.0f - x0);
            default -> Shapes.box(x0, y0, z0, x1, y1, z1);
        };
    }
}
