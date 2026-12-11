package com.ndrsbox.rampblocks.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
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
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

public class GentleRampBlock extends Block implements SimpleWaterloggedBlock {
    public enum Part implements StringRepresentable {
        LOWER("lower"),
        UPPER("upper");

        private final String name;
        Part(String name) { this.name = name; }

        @Override
        public String getSerializedName() { return this.name; }
    }

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;
    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
    public static final EnumProperty<StairsShape> SHAPE = BlockStateProperties.STAIRS_SHAPE;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final Map<Half, Map<Part, Map<StairsShape, Map<Direction, VoxelShape>>>> SHAPES = buildShapeCache();
    private final Block baseBlock;

    public GentleRampBlock(Block baseBlock, Properties properties) {
        super(properties);
        this.baseBlock = baseBlock;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(HALF, Half.BOTTOM)
                .setValue(PART, Part.LOWER)
                .setValue(SHAPE, StairsShape.STRAIGHT)
                .setValue(WATERLOGGED, false));
    }

    public Block getBaseBlock() {
        return this.baseBlock;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF, PART, SHAPE, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(HALF))
                .get(state.getValue(PART))
                .get(state.getValue(SHAPE))
                .get(state.getValue(FACING));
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
        Direction clickedFace = context.getClickedFace();
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        FluidState fluid = level.getFluidState(pos);

        Half half = (clickedFace == Direction.DOWN || (clickedFace != Direction.UP && context.getClickLocation().y - pos.getY() > 0.5))
                ? Half.TOP : Half.BOTTOM;
        Direction facing = context.getHorizontalDirection();

        Part part = Part.LOWER;
        BlockState behind = level.getBlockState(pos.relative(facing.getOpposite()));
        if (behind.getBlock() instanceof GentleRampBlock
                && behind.getValue(FACING) == facing
                && behind.getValue(HALF) == half
                && behind.getValue(PART) == Part.LOWER) {
            part = Part.UPPER;
        }

        BlockState state = this.defaultBlockState()
                .setValue(FACING, facing)
                .setValue(HALF, half)
                .setValue(PART, part)
                .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);

        return state.setValue(SHAPE, getGentleShape(state, level, pos));
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit
    ) {
        boolean isShovel = stack.is(ItemTags.SHOVELS);
        boolean isGentleRamp = stack.getItem() instanceof BlockItem bi && bi.getBlock() instanceof GentleRampBlock;

        if (isShovel || isGentleRamp) {
            if (!level.isClientSide()) {
                Part next = (state.getValue(PART) == Part.LOWER) ? Part.UPPER : Part.LOWER;
                BlockState updated = state.setValue(PART, next);
                updated = updated.setValue(SHAPE, getGentleShape(updated, level, pos));
                level.setBlock(pos, updated, Block.UPDATE_ALL);

                SoundType sound = updated.getSoundType();
                level.playSound(null, pos, sound.getPlaceSound(), SoundSource.BLOCKS,
                        (sound.getVolume() + 1.0f) / 2.0f, sound.getPitch() * 0.8f);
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
        return direction.getAxis().isHorizontal()
                ? state.setValue(SHAPE, getGentleShape(state, level, pos))
                : super.updateShape(state, level, tickAccess, pos, direction, neighborPos, neighborState, random);
    }

    private static StairsShape getGentleShape(BlockState state, BlockGetter level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        Half half = state.getValue(HALF);
        Part part = state.getValue(PART);

        BlockState frontState = level.getBlockState(pos.relative(facing));
        if (isSameTierGentle(frontState, half, part)) {
            Direction frontFacing = frontState.getValue(FACING);
            if (frontFacing.getAxis() != facing.getAxis() && canTakeShape(state, level, pos, frontFacing.getOpposite())) {
                return frontFacing == facing.getCounterClockWise() ? StairsShape.OUTER_LEFT : StairsShape.OUTER_RIGHT;
            }
        }

        BlockState backState = level.getBlockState(pos.relative(facing.getOpposite()));
        if (isSameTierGentle(backState, half, part)) {
            Direction backFacing = backState.getValue(FACING);
            if (backFacing.getAxis() != facing.getAxis() && canTakeShape(state, level, pos, backFacing)) {
                return backFacing == facing.getCounterClockWise() ? StairsShape.INNER_LEFT : StairsShape.INNER_RIGHT;
            }
        }

        return StairsShape.STRAIGHT;
    }

    private static boolean canTakeShape(BlockState state, BlockGetter level, BlockPos pos, Direction dir) {
        BlockState neighbor = level.getBlockState(pos.relative(dir));
        return !isSameTierGentle(neighbor, state.getValue(HALF), state.getValue(PART))
                || neighbor.getValue(FACING) != state.getValue(FACING);
    }

    private static boolean isSameTierGentle(BlockState state, Half half, Part part) {
        return state.getBlock() instanceof GentleRampBlock
                && state.getValue(HALF) == half
                && state.getValue(PART) == part;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (state.getValue(HALF) == Half.BOTTOM && entity.onGround()) {
            Direction uphill = state.getValue(FACING);
            Vec3 motion = entity.getDeltaMovement();
            double dot = motion.x * uphill.getStepX() + motion.z * uphill.getStepZ();
            if (dot > 0.06) {
                entity.setDeltaMovement(
                        motion.x + uphill.getStepX() * 0.035,
                        motion.y,
                        motion.z + uphill.getStepZ() * 0.035
                );
            }
        }
        super.stepOn(level, pos, state, entity);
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
            StairsShape flipped = switch (shape) {
                case INNER_LEFT -> StairsShape.INNER_RIGHT;
                case INNER_RIGHT -> StairsShape.INNER_LEFT;
                case OUTER_LEFT -> StairsShape.OUTER_RIGHT;
                case OUTER_RIGHT -> StairsShape.OUTER_LEFT;
                default -> shape;
            };
            return state.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, flipped);
        }
        return super.mirror(state, mirror);
    }

    private static Map<Half, Map<Part, Map<StairsShape, Map<Direction, VoxelShape>>>> buildShapeCache() {
        Map<Half, Map<Part, Map<StairsShape, Map<Direction, VoxelShape>>>> cache = new EnumMap<>(Half.class);
        final int steps = 2;

        for (Half half : Half.values()) {
            Map<Part, Map<StairsShape, Map<Direction, VoxelShape>>> partMap = new EnumMap<>(Part.class);
            boolean flipY = (half == Half.TOP);

            for (Part part : Part.values()) {
                Map<StairsShape, Map<Direction, VoxelShape>> shapeMap = new EnumMap<>(StairsShape.class);
                float baseY = (part == Part.UPPER) ? 0.5f : 0.0f;

                for (StairsShape shape : StairsShape.values()) {
                    Map<Direction, VoxelShape> dirMap = new EnumMap<>(Direction.class);
                    boolean mirrorX = (shape == StairsShape.INNER_RIGHT || shape == StairsShape.OUTER_RIGHT);

                    for (Direction dir : Direction.Plane.HORIZONTAL) {
                        VoxelShape combined = Shapes.empty();
                        Direction canonical = dir.getOpposite();

                        if (part == Part.UPPER) {
                            combined = Shapes.or(combined, rotatedBox(0, 0, 0, 1, 0.5f, 1, canonical, flipY, mirrorX));
                        }

                        for (int i = 0; i < steps; i++) {
                            float y0 = baseY + (i * 0.5f) / steps;
                            float y1 = baseY + ((i + 1) * 0.5f) / steps;
                            float minZ = i / (float) steps;

                            VoxelShape slice = switch (shape) {
                                case STRAIGHT -> rotatedBox(0, y0, minZ, 1, y1, 1, canonical, flipY, mirrorX);
                                case OUTER_LEFT, OUTER_RIGHT -> rotatedBox(minZ, y0, minZ, 1, y1, 1, canonical, flipY, mirrorX);
                                case INNER_LEFT, INNER_RIGHT -> Shapes.or(
                                        rotatedBox(0, y0, minZ, 1, y1, 1, canonical, flipY, mirrorX),
                                        rotatedBox(minZ, y0, 0, 1, y1, minZ, canonical, flipY, mirrorX)
                                );
                            };
                            combined = Shapes.or(combined, slice);
                        }
                        dirMap.put(dir, combined.optimize());
                    }
                    shapeMap.put(shape, dirMap);
                }
                partMap.put(part, shapeMap);
            }
            cache.put(half, partMap);
        }
        return cache;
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
        return switch (facing) {
            case EAST -> Shapes.box(1 - z1, y0, x0, 1 - z0, y1, x1);
            case SOUTH -> Shapes.box(1 - x1, y0, 1 - z1, 1 - x0, y1, 1 - z0);
            case WEST -> Shapes.box(z0, y0, 1 - x1, z1, y1, 1 - x0);
            default -> Shapes.box(x0, y0, z0, x1, y1, z1);
        };
    }
}
