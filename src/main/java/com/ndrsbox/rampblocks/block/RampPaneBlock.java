package com.ndrsbox.rampblocks.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

public class RampPaneBlock extends Block implements SimpleWaterloggedBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final Map<Half, Map<Direction, VoxelShape>> SHAPES = buildShapeCache();
    private final Block baseBlock;

    public RampPaneBlock(Block baseBlock, Properties properties) {
        super(properties);
        this.baseBlock = baseBlock;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(HALF, Half.BOTTOM)
                .setValue(WATERLOGGED, false));
    }

    public Block getBaseBlock() {
        return this.baseBlock;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(HALF)).get(state.getValue(FACING));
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
        Direction clickedFace = context.getClickedFace();
        BlockPos pos = context.getClickedPos();
        FluidState fluid = context.getLevel().getFluidState(pos);

        Half half = (clickedFace == Direction.DOWN || (clickedFace != Direction.UP && context.getClickLocation().y - pos.getY() > 0.5))
                ? Half.TOP : Half.BOTTOM;

        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection())
                .setValue(HALF, half)
                .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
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
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    private static Map<Half, Map<Direction, VoxelShape>> buildShapeCache() {
        Map<Half, Map<Direction, VoxelShape>> cache = new EnumMap<>(Half.class);
        final int steps = 8;
        final float thickness = 0.125f;

        for (Half half : Half.values()) {
            Map<Direction, VoxelShape> dirMap = new EnumMap<>(Direction.class);
            boolean flipY = (half == Half.TOP);

            for (Direction dir : Direction.Plane.HORIZONTAL) {
                VoxelShape combined = Shapes.empty();
                Direction canonical = dir.getOpposite();
                for (int i = 0; i < steps; i++) {
                    float t0 = i / (float) steps;
                    float t1 = (i + 1) / (float) steps;
                    float y0 = Math.max(0.0f, t0 - thickness * 0.5f);
                    float y1 = Math.min(1.0f, t1 + thickness * 0.5f);
                    combined = Shapes.or(combined, rotatedBox(0, y0, t0, 1, y1, t1, canonical, flipY));
                }
                dirMap.put(dir, combined.optimize());
            }
            cache.put(half, dirMap);
        }
        return cache;
    }

    private static VoxelShape rotatedBox(
            float x0, float y0, float z0, float x1, float y1, float z1,
            Direction facing, boolean flipY
    ) {
        if (flipY) {
            float tmp = y0; y0 = 1.0f - y1; y1 = 1.0f - tmp;
        }
        return switch (facing) {
            case EAST -> Shapes.box(1.0f - z1, y0, x0, 1.0f - z0, y1, x1);
            case SOUTH -> Shapes.box(1.0f - x1, y0, 1.0f - z1, 1.0f - x0, y1, 1.0f - z0);
            case WEST -> Shapes.box(z0, y0, 1.0f - x1, z1, y1, 1.0f - x0);
            default -> Shapes.box(x0, y0, z0, x1, y1, z1);
        };
    }
}
