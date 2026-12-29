package com.ndrsbox.rampblocks.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

public class RampBlock extends Block implements SimpleWaterloggedBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;
    public static final EnumProperty<StairsShape> SHAPE = BlockStateProperties.STAIRS_SHAPE;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final Map<Half, Map<StairsShape, Map<Direction, VoxelShape>>> SHAPES = buildShapeCache();
    private final Block baseBlock;

    public RampBlock(Block baseBlock, Properties properties) {
        super(properties);
        this.baseBlock = baseBlock;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(HALF, Half.BOTTOM)
                .setValue(SHAPE, StairsShape.STRAIGHT)
                .setValue(WATERLOGGED, false));
    }

    public Block getBaseBlock() {
        return this.baseBlock;
    }

    @Override
    protected net.minecraft.world.InteractionResult useItemOn(
            ItemStack stack, BlockState state, net.minecraft.world.level.Level level, BlockPos pos,
            net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand,
            net.minecraft.world.phys.BlockHitResult hit
    ) {
        if (stack.getItem() instanceof net.minecraft.world.item.BlockItem bi) {
            Block heldBlock = bi.getBlock();
            Block secondaryBase = null;
            boolean secondaryIsPane = false;

            if (heldBlock instanceof RampBlock otherRamp && otherRamp.getBaseBlock() != this.baseBlock) {
                secondaryBase = otherRamp.getBaseBlock();
            } else if (heldBlock instanceof GablePaneBlock gablePane) {
                secondaryBase = gablePane.getBaseBlock();
                secondaryIsPane = true;
            }

            if (secondaryBase != null) {
                if (!level.isClientSide()) {
                    Block targetCombined = secondaryIsPane
                            ? com.ndrsbox.rampblocks.registry.RampRegistry.COMBINED_GLASS_RAMP_BLOCK
                            : com.ndrsbox.rampblocks.registry.RampRegistry.COMBINED_RAMP_BLOCK;

                    BlockState combinedState = targetCombined.defaultBlockState()
                            .setValue(CombinedRampBlock.FACING, state.getValue(FACING))
                            .setValue(CombinedRampBlock.HALF, state.getValue(HALF));

                    level.setBlock(pos, combinedState, Block.UPDATE_ALL);
                    if (level.getBlockEntity(pos) instanceof com.ndrsbox.rampblocks.block.entity.CombinedBlockEntity be) {
                        be.setMaterials(this.baseBlock, secondaryBase, secondaryIsPane);
                    }
                    if (!player.isCreative()) {
                        stack.shrink(1);
                    }
                }
                return net.minecraft.world.InteractionResult.SUCCESS;
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF, SHAPE, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(HALF)).get(state.getValue(SHAPE)).get(state.getValue(FACING));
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
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        if (!context.isSecondaryUseActive()
                && state.getValue(SHAPE) == StairsShape.STRAIGHT
                && context.getItemInHand().is(this.asItem())) {
            if (context.replacingClickedOnBlock()) {
                Direction clicked = context.getClickedFace();
                Direction slopeFace = state.getValue(FACING).getOpposite();
                Direction verticalFace = (state.getValue(HALF) == Half.BOTTOM) ? Direction.UP : Direction.DOWN;
                return clicked == slopeFace || clicked == verticalFace;
            }
            return true;
        }
        return super.canBeReplaced(state, context);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        BlockState existing = context.getLevel().getBlockState(pos);
        if (existing.is(this)) {
            return this.baseBlock.defaultBlockState();
        }

        Direction clickedFace = context.getClickedFace();
        FluidState fluid = context.getLevel().getFluidState(pos);

        Half half = (clickedFace == Direction.DOWN || (clickedFace != Direction.UP && context.getClickLocation().y - pos.getY() > 0.5))
                ? Half.TOP : Half.BOTTOM;

        BlockState state = this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection())
                .setValue(HALF, half)
                .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);

        return state.setValue(SHAPE, getRampShape(state, context.getLevel(), pos));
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
        return direction.getAxis().isHorizontal()
                ? state.setValue(SHAPE, getRampShape(state, level, pos))
                : super.updateShape(state, level, tickAccess, pos, direction, neighborPos, neighborState, random);
    }

    private static StairsShape getRampShape(BlockState state, BlockGetter level, BlockPos pos) {
        Direction facing = state.getValue(FACING);

        BlockState frontState = level.getBlockState(pos.relative(facing));
        if (isRamp(frontState) && state.getValue(HALF) == frontState.getValue(HALF)) {
            Direction frontFacing = frontState.getValue(FACING);
            if (frontFacing.getAxis() != facing.getAxis() && canTakeShape(state, level, pos, frontFacing.getOpposite())) {
                return frontFacing == facing.getCounterClockWise() ? StairsShape.OUTER_LEFT : StairsShape.OUTER_RIGHT;
            }
        }

        BlockState backState = level.getBlockState(pos.relative(facing.getOpposite()));
        if (isRamp(backState) && state.getValue(HALF) == backState.getValue(HALF)) {
            Direction backFacing = backState.getValue(FACING);
            if (backFacing.getAxis() != facing.getAxis() && canTakeShape(state, level, pos, backFacing)) {
                return backFacing == facing.getCounterClockWise() ? StairsShape.INNER_LEFT : StairsShape.INNER_RIGHT;
            }
        }

        return StairsShape.STRAIGHT;
    }

    private static boolean canTakeShape(BlockState state, BlockGetter level, BlockPos pos, Direction dir) {
        BlockState neighbor = level.getBlockState(pos.relative(dir));
        return !isRamp(neighbor) || neighbor.getValue(FACING) != state.getValue(FACING) || neighbor.getValue(HALF) != state.getValue(HALF);
    }

    public static boolean isRamp(BlockState state) {
        return state.getBlock() instanceof RampBlock;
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
        Direction facing = state.getValue(FACING);
        StairsShape shape = state.getValue(SHAPE);
        boolean shouldFlip = (mirror == Mirror.LEFT_RIGHT && facing.getAxis() == Direction.Axis.Z)
                || (mirror == Mirror.FRONT_BACK && facing.getAxis() == Direction.Axis.X);

        if (shouldFlip) {
            StairsShape flippedShape = switch (shape) {
                case INNER_LEFT -> StairsShape.INNER_RIGHT;
                case INNER_RIGHT -> StairsShape.INNER_LEFT;
                case OUTER_LEFT -> StairsShape.OUTER_RIGHT;
                case OUTER_RIGHT -> StairsShape.OUTER_LEFT;
                default -> shape;
            };
            return state.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, flippedShape);
        }
        return super.mirror(state, mirror);
    }
    private static Map<Half, Map<StairsShape, Map<Direction, VoxelShape>>> buildShapeCache() {
        Map<Half, Map<StairsShape, Map<Direction, VoxelShape>>> cache = new EnumMap<>(Half.class);
        for (Half half : Half.values()) {
            Map<StairsShape, Map<Direction, VoxelShape>> shapeMap = new EnumMap<>(StairsShape.class);
            for (StairsShape shape : StairsShape.values()) {
                Map<Direction, VoxelShape> dirMap = new EnumMap<>(Direction.class);
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    dirMap.put(dir, createRampShape(dir, half, shape));
                }
                shapeMap.put(shape, dirMap);
            }
            cache.put(half, shapeMap);
        }
        return cache;
    }
    //
    //Slope walk speed
    //
    @Override
    public void stepOn(net.minecraft.world.level.Level level, BlockPos pos, BlockState state, net.minecraft.world.entity.Entity entity) {
        if (state.getValue(HALF) == Half.BOTTOM && entity.onGround()) {
            Direction uphill = state.getValue(FACING);
            net.minecraft.world.phys.Vec3 motion = entity.getDeltaMovement();
            double dot = motion.x * uphill.getStepX() + motion.z * uphill.getStepZ();

            // Gently counteract the micro-step friction only when moving uphill
            if (dot > 0.01) {
                entity.setDeltaMovement(
                        motion.x + uphill.getStepX() * 0.14,
                        motion.y,
                        motion.z + uphill.getStepZ() * 0.14
                );
            }
        }
        super.stepOn(level, pos, state, entity);
    }

    private static VoxelShape createRampShape(Direction facing, Half half, StairsShape shape) {
        //
        //number of "stair" slices
        //
        final int steps = 8;
        VoxelShape combined = Shapes.empty();
        boolean flipY = (half == Half.TOP);
        boolean mirrorX = (shape == StairsShape.INNER_RIGHT || shape == StairsShape.OUTER_RIGHT);
        Direction canonicalFacing = facing.getOpposite();

        for (int i = 0; i < steps; i++) {
            float y0 = i / (float) steps;
            float y1 = (i + 1) / (float) steps;
            float minZ = i / (float) steps;

            VoxelShape slice = switch (shape) {
                case STRAIGHT -> rotatedBox(0, y0, minZ, 1, y1, 1, canonicalFacing, flipY, mirrorX);
                case OUTER_LEFT, OUTER_RIGHT -> rotatedBox(minZ, y0, minZ, 1, y1, 1, canonicalFacing, flipY, mirrorX);
                case INNER_LEFT, INNER_RIGHT -> Shapes.or(
                        rotatedBox(0, y0, minZ, 1, y1, 1, canonicalFacing, flipY, mirrorX),
                        rotatedBox(minZ, y0, 0, 1, y1, minZ, canonicalFacing, flipY, mirrorX)
                );
            };
            combined = Shapes.or(combined, slice);
        }
        return combined.optimize();
    }

    private static VoxelShape rotatedBox(
            float x0, float y0, float z0, float x1, float y1, float z1,
            Direction facing, boolean flipY, boolean mirrorX
    ) {
        if (mirrorX) {
            float tmp = x0; x0 = 1.0f - x1; x1 = 1.0f - tmp;
        }
        if (flipY) {
            float tmp = y0; y0 = 1.0f - y1; y1 = 1.0f - tmp;
        }

        float rx0 = x0, rz0 = z0, rx1 = x1, rz1 = z1;
        switch (facing) {
            case EAST -> { rx0 = 1.0f - z1; rz0 = x0; rx1 = 1.0f - z0; rz1 = x1; }
            case SOUTH -> { rx0 = 1.0f - x1; rz0 = 1.0f - z1; rx1 = 1.0f - x0; rz1 = 1.0f - z0; }
            case WEST -> { rx0 = z0; rz0 = 1.0f - x1; rx1 = z1; rz1 = 1.0f - x0; }
            default -> {}
        }
        return Shapes.box(rx0, y0, rz0, rx1, y1, rz1);
    }
}
