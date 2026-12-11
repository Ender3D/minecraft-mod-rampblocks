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
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

public class HalfVerticalRampBlock extends Block implements SimpleWaterloggedBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty MIRRORED = BooleanProperty.create("mirrored");
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final Map<Boolean, Map<Direction, VoxelShape>> SHAPES = buildShapeCache();
    private final Block baseBlock;

    public HalfVerticalRampBlock(Block baseBlock, Properties properties) {
        super(properties);
        this.baseBlock = baseBlock;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(MIRRORED, false)
                .setValue(WATERLOGGED, false));
    }

    public Block getBaseBlock() {
        return this.baseBlock;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, MIRRORED, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(MIRRORED)).get(state.getValue(FACING));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getShape(state, level, pos, context);
    }

    @Override
    public boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Vec3 hit = context.getClickLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
        Direction facing = context.getHorizontalDirection();
        FluidState fluid = context.getLevel().getFluidState(pos);

        // Canonical NORTH has solid wall on EAST (X=1) or SOUTH (Z=1) depending on mirrored
        boolean mirrored = switch (facing) {
            case NORTH -> hit.x < 0.5;
            case SOUTH -> hit.x >= 0.5;
            case EAST -> hit.z < 0.5;
            case WEST -> hit.z >= 0.5;
            default -> false;
        };

        return this.defaultBlockState()
                .setValue(FACING, facing)
                .setValue(MIRRORED, mirrored)
                .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit
    ) {
        if (stack.getItem() instanceof BlockItem bi && bi.getBlock() instanceof HalfVerticalRampBlock) {
            if (!level.isClientSide()) {
                level.setBlock(pos, state.cycle(MIRRORED), Block.UPDATE_ALL);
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
        Direction f = state.getValue(FACING);
        Direction mirrored = switch (mirror) {
            case LEFT_RIGHT -> switch (f) {
                case NORTH -> Direction.EAST;
                case EAST -> Direction.NORTH;
                case SOUTH -> Direction.WEST;
                case WEST -> Direction.SOUTH;
                default -> f;
            };
            case FRONT_BACK -> switch (f) {
                case NORTH -> Direction.WEST;
                case WEST -> Direction.NORTH;
                case SOUTH -> Direction.EAST;
                case EAST -> Direction.SOUTH;
                default -> f;
            };
            default -> f;
        };
        return state.setValue(FACING, mirrored);
    }

    private static Map<Boolean, Map<Direction, VoxelShape>> buildShapeCache() {
        Map<Boolean, Map<Direction, VoxelShape>> cache = Map.of(
                false, new EnumMap<>(Direction.class),
                true, new EnumMap<>(Direction.class)
        );
        final int steps = 4;
        for (boolean mirrored : new boolean[]{false, true}) {
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                VoxelShape combined = Shapes.empty();
                // Unmirrored: East wall (X=1, Z: 0..1) tapering to center (0.5, 0.5)
                // Mirrored: South wall (Z=1, X: 0..1) tapering to center (0.5, 0.5)
                for (int i = 0; i < steps; i++) {
                    float t0 = i / (float) steps;
                    float t1 = (i + 1) / (float) steps;
                    float inset = 0.5f * (1.0f - t0);
                    if (!mirrored) {
                        // Two symmetric halves along Z (0..0.5 and 0.5..1.0)
                        float zA0 = t0 * 0.5f, zA1 = t1 * 0.5f;
                        float zB0 = 1.0f - t1 * 0.5f, zB1 = 1.0f - t0 * 0.5f;
                        combined = Shapes.or(combined, rotateBox(0.5f + inset, 0, zA0, 1.0f, 1, zA1, dir));
                        combined = Shapes.or(combined, rotateBox(0.5f + inset, 0, zB0, 1.0f, 1, zB1, dir));
                    } else {
                        float xA0 = t0 * 0.5f, xA1 = t1 * 0.5f;
                        float xB0 = 1.0f - t1 * 0.5f, xB1 = 1.0f - t0 * 0.5f;
                        combined = Shapes.or(combined, rotateBox(xA0, 0, 0.5f + inset, xA1, 1, 1.0f, dir));
                        combined = Shapes.or(combined, rotateBox(xB0, 0, 0.5f + inset, xB1, 1, 1.0f, dir));
                    }
                }
                cache.get(mirrored).put(dir, combined.optimize());
            }
        }
        return cache;
    }

    private static VoxelShape rotateBox(float x0, float y0, float z0, float x1, float y1, float z1, Direction dir) {
        return switch (dir) {
            case EAST -> Shapes.box(1 - z1, y0, x0, 1 - z0, y1, x1);
            case SOUTH -> Shapes.box(1 - x1, y0, 1 - z1, 1 - x0, y1, 1 - z0);
            case WEST -> Shapes.box(z0, y0, 1 - x1, z1, y1, 1 - x0);
            default -> Shapes.box(x0, y0, z0, x1, y1, z1);
        };
    }
}
