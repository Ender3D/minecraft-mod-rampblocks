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
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

public class VerticalRampBlock extends Block implements SimpleWaterloggedBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    // Canonical NORTH: solid corner at (+X, +Z) [SE], diagonal face open toward (-X, -Z) [NW]
    private static final Map<Direction, VoxelShape> SHAPES = buildShapeCache();
    private final Block baseBlock;

    public VerticalRampBlock(Block baseBlock, Properties properties) {
        super(properties);
        this.baseBlock = baseBlock;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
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
        if (stack.getItem() instanceof net.minecraft.world.item.BlockItem bi
                && bi.getBlock() instanceof VerticalRampBlock otherVertical
                && otherVertical.getBaseBlock() != this.baseBlock) {
            if (!level.isClientSide()) {
                BlockState combinedState = com.ndrsbox.rampblocks.registry.RampRegistry.COMBINED_VERTICAL_RAMP_BLOCK
                        .defaultBlockState()
                        .setValue(CombinedVerticalRampBlock.FACING, state.getValue(FACING));

                level.setBlock(pos, combinedState, Block.UPDATE_ALL);
                if (level.getBlockEntity(pos) instanceof com.ndrsbox.rampblocks.block.entity.CombinedBlockEntity be) {
                    be.setMaterials(this.baseBlock, otherVertical.getBaseBlock(), false);
                }
                if (!player.isCreative()) {
                    stack.shrink(1);
                }
            }
            return net.minecraft.world.InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }


    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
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
        if (!context.isSecondaryUseActive() && context.getItemInHand().is(this.asItem())) {
            if (context.replacingClickedOnBlock()) {
                Direction clicked = context.getClickedFace();
                Direction facing = state.getValue(FACING);
                // Canonical NORTH has solid SE (+X, +Z), so its two diagonal faces point NORTH (-Z) and WEST (-X)
                Direction diag1 = facing;
                Direction diag2 = facing.getCounterClockWise();
                return clicked == diag1 || clicked == diag2;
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

        Vec3 hit = context.getClickLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
        FluidState fluid = context.getLevel().getFluidState(pos);

        Direction facing;
        if (hit.x >= 0.5 && hit.z >= 0.5) facing = Direction.NORTH;
        else if (hit.x < 0.5 && hit.z >= 0.5) facing = Direction.EAST;
        else if (hit.x < 0.5 && hit.z < 0.5) facing = Direction.SOUTH;
        else facing = Direction.WEST;

        return this.defaultBlockState()
                .setValue(FACING, facing)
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

    private static Map<Direction, VoxelShape> buildShapeCache() {
        Map<Direction, VoxelShape> map = new EnumMap<>(Direction.class);
        final int steps = 8;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            VoxelShape combined = Shapes.empty();
            for (int i = 0; i < steps; i++) {
                float minX = i / (float) steps;
                float minZ = (steps - 1 - i) / (float) steps;
                float maxZ = (steps - i) / (float) steps;
                combined = Shapes.or(combined, rotateBox(minX, 0, minZ, 1, 1, maxZ, dir));
            }
            map.put(dir, combined.optimize());
        }
        return map;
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
