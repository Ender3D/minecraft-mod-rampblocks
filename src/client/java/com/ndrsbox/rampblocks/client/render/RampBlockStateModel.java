package com.ndrsbox.rampblocks.client.render;

import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.model.FabricBlockStateModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import com.ndrsbox.rampblocks.block.RampBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import com.ndrsbox.rampblocks.block.GentleRampBlock;
import com.ndrsbox.rampblocks.block.PyramidRampBlock;
import com.ndrsbox.rampblocks.block.VerticalRampBlock;
import com.ndrsbox.rampblocks.block.CombinedRampBlock;
import com.ndrsbox.rampblocks.block.CombinedSlabBlock;
import com.ndrsbox.rampblocks.block.entity.CombinedBlockEntity;
import net.minecraft.world.level.block.state.properties.Half;


public class RampBlockStateModel implements BlockStateModel, FabricBlockStateModel {
    private final Block baseBlock;

    public RampBlockStateModel(Block baseBlock) {
        this.baseBlock = baseBlock;
    }

    @Override
    public void emitQuads(
            QuadEmitter emitter,
            BlockAndTintGetter blockView,
            BlockPos pos,
            BlockState state,
            RandomSource random,
            Predicate<@Nullable Direction> cullTest
    ) {
        if (state.getBlock() instanceof CombinedRampBlock) {
            emitCombinedRamp(emitter, blockView, pos, state, random);
            return;
        }
        if (state.getBlock() instanceof CombinedSlabBlock) {
            emitCombinedSlab(emitter, blockView, pos, random);
            return;
        }
        if (state.getBlock() instanceof com.ndrsbox.rampblocks.block.CombinedVerticalRampBlock) {
            emitCombinedVerticalRamp(emitter, blockView, pos, state, random);
            return;
        }

        BlockState baseState = this.baseBlock.defaultBlockState();
        BlockStateModel baseModel = Minecraft.getInstance()
                .getModelManager()
                .getBlockStateModelSet()
                .get(baseState);

        TextureAtlasSprite topSprite = getSpriteForFace(baseModel, Direction.UP, random);
        TextureAtlasSprite bottomSprite = getSpriteForFace(baseModel, Direction.DOWN, random);
        TextureAtlasSprite sideSprite = getSpriteForFace(baseModel, Direction.NORTH, random);

        int tintIndex = (this.baseBlock == Blocks.GRASS_BLOCK) ? 0 : -1;


        Block block = state.getBlock();
        if (block instanceof RampBlock) {
            RampMeshBuilder.emitRamp(
                    emitter,
                    state.getValue(RampBlock.FACING),
                    state.getValue(RampBlock.HALF),
                    state.getValue(RampBlock.SHAPE),
                    topSprite, bottomSprite, sideSprite, tintIndex
            );
        } else if (block instanceof VerticalRampBlock) {
            RampMeshBuilder.emitVerticalRamp(
                    emitter,
                    state.getValue(VerticalRampBlock.FACING),
                    topSprite, bottomSprite, sideSprite, tintIndex
            );
        } else if (block instanceof PyramidRampBlock) {
            RampMeshBuilder.emitPyramidRamp(
                    emitter,
                    state.getValue(PyramidRampBlock.HALF),
                    topSprite, bottomSprite, sideSprite, tintIndex
            );
        } else if (block instanceof GentleRampBlock) {
            RampMeshBuilder.emitGentleRamp(
                    emitter,
                    state.getValue(GentleRampBlock.FACING),
                    state.getValue(GentleRampBlock.HALF),
                    state.getValue(GentleRampBlock.PART),
                    state.getValue(GentleRampBlock.SHAPE),
                    topSprite, bottomSprite, sideSprite, tintIndex
            );
        }else if (block instanceof com.ndrsbox.rampblocks.block.WallSpikeBlock) {
            RampMeshBuilder.emitWallSpike(
                    emitter,
                    state.getValue(com.ndrsbox.rampblocks.block.WallSpikeBlock.FACING),
                    topSprite, bottomSprite, sideSprite, tintIndex
            );
        }else if (block instanceof com.ndrsbox.rampblocks.block.RidgeRampBlock) {
            RampMeshBuilder.emitRidgeRamp(
                    emitter,
                    state.getValue(com.ndrsbox.rampblocks.block.RidgeRampBlock.FACING),
                    state.getValue(com.ndrsbox.rampblocks.block.RidgeRampBlock.HALF),
                    topSprite, bottomSprite, sideSprite, tintIndex
            );
        }else if (block instanceof com.ndrsbox.rampblocks.block.HalfVerticalRampBlock) {
            RampMeshBuilder.emitHalfVerticalRamp(
                    emitter,
                    state.getValue(com.ndrsbox.rampblocks.block.HalfVerticalRampBlock.FACING),
                    state.getValue(com.ndrsbox.rampblocks.block.HalfVerticalRampBlock.MIRRORED),
                    topSprite, bottomSprite, sideSprite, tintIndex
            );
        }else if (block instanceof com.ndrsbox.rampblocks.block.RampPaneBlock) {
            RampMeshBuilder.emitRampPane(
                    emitter,
                    state.getValue(com.ndrsbox.rampblocks.block.RampPaneBlock.FACING),
                    state.getValue(com.ndrsbox.rampblocks.block.RampPaneBlock.HALF),
                    topSprite, sideSprite, tintIndex
            );
        } else if (block instanceof com.ndrsbox.rampblocks.block.GablePaneBlock) {
            RampMeshBuilder.emitGablePane(
                    emitter,
                    state.getValue(com.ndrsbox.rampblocks.block.GablePaneBlock.FACING),
                    state.getValue(com.ndrsbox.rampblocks.block.GablePaneBlock.HALF),
                    state.getValue(com.ndrsbox.rampblocks.block.GablePaneBlock.MIRRORED),
                    topSprite, sideSprite, tintIndex
            );
        }
    }

    private TextureAtlasSprite getSpriteForFace(BlockStateModel model, Direction dir, RandomSource random) {
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(random, parts);
        for (BlockStateModelPart part : parts) {
            var quads = part.getQuads(dir);
            if (!quads.isEmpty()) {
                return quads.getFirst().materialInfo().sprite();
            }
        }
        return model.particleMaterial().sprite();
    }


    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
        // Handled dynamically via emitQuads
    }

    @Override
    public Material.Baked particleMaterial() {
        return Minecraft.getInstance()
                .getModelManager()
                .getBlockStateModelSet()
                .get(this.baseBlock.defaultBlockState())
                .particleMaterial();
    }

    @Override
    public int materialFlags() {
        return Minecraft.getInstance()
                .getModelManager()
                .getBlockStateModelSet()
                .get(this.baseBlock.defaultBlockState())
                .materialFlags();
    }

    private void emitCombinedRamp(
            QuadEmitter emitter, BlockAndTintGetter blockView, BlockPos pos,
            BlockState state, RandomSource random
    ) {
        Block primaryBase = Blocks.OAK_PLANKS;
        Block secondaryBase = Blocks.STONE_BRICKS;
        boolean secondaryIsPane = false;

        if (blockView.getBlockEntityRenderData(pos) instanceof CombinedBlockEntity.RenderData data) {
            primaryBase = data.primaryBlock();
            secondaryBase = data.secondaryBlock();
            secondaryIsPane = data.secondaryIsPane();
        }

        Direction facing = state.getValue(CombinedRampBlock.FACING);
        Half half = state.getValue(CombinedRampBlock.HALF);

        BlockStateModel primaryModel = Minecraft.getInstance()
                .getModelManager().getBlockStateModelSet().get(primaryBase.defaultBlockState());
        RampMeshBuilder.emitRamp(
                emitter, facing, half,
                net.minecraft.world.level.block.state.properties.StairsShape.STRAIGHT,
                getSpriteForFace(primaryModel, Direction.UP, random),
                getSpriteForFace(primaryModel, Direction.DOWN, random),
                getSpriteForFace(primaryModel, Direction.NORTH, random),
                (primaryBase == Blocks.GRASS_BLOCK) ? 0 : -1
        );

        BlockStateModel secondaryModel = Minecraft.getInstance()
                .getModelManager().getBlockStateModelSet().get(secondaryBase.defaultBlockState());
        TextureAtlasSprite secTop = getSpriteForFace(secondaryModel, Direction.UP, random);
        TextureAtlasSprite secBottom = getSpriteForFace(secondaryModel, Direction.DOWN, random);
        TextureAtlasSprite secSide = getSpriteForFace(secondaryModel, Direction.NORTH, random);
        int secTint = (secondaryBase == Blocks.GRASS_BLOCK) ? 0 : -1;
        //int secTint = (secondaryIsPane || secondaryBase == Blocks.GRASS_BLOCK) ? 0 : -1;

        Half oppHalf = (half == Half.BOTTOM) ? Half.TOP : Half.BOTTOM;

        if (secondaryIsPane) {
            Direction paneFacing = facing.getClockWise();
            Direction canonical = paneFacing.getOpposite();
            Direction unmirroredHigh = switch (canonical) {
                case NORTH -> Direction.EAST;
                case SOUTH -> Direction.WEST;
                case EAST -> Direction.SOUTH;
                case WEST -> Direction.NORTH;
                default -> Direction.EAST;
            };
            boolean mirrored = (facing == unmirroredHigh);
            RampMeshBuilder.emitGablePane(emitter, paneFacing, oppHalf, mirrored, secTop, secSide, secTint);
        } else {
            RampMeshBuilder.emitRamp(
                    emitter, facing.getOpposite(), oppHalf,
                    net.minecraft.world.level.block.state.properties.StairsShape.STRAIGHT,
                    secTop, secBottom, secSide, secTint
            );
        }
    }

    private void emitCombinedSlab(
            QuadEmitter emitter, BlockAndTintGetter blockView, BlockPos pos, RandomSource random
    ) {
        Block bottomBase = Blocks.OAK_SLAB;
        Block topBase = Blocks.STONE_BRICK_SLAB;

        if (blockView.getBlockEntityRenderData(pos) instanceof CombinedBlockEntity.RenderData data) {
            bottomBase = data.primaryBlock();
            topBase = data.secondaryBlock();
        }

        BlockStateModel bottomModel = Minecraft.getInstance()
                .getModelManager().getBlockStateModelSet().get(bottomBase.defaultBlockState());
        RampMeshBuilder.emitHalfSlab(
                emitter, 0.0f, 0.5f,
                getSpriteForFace(bottomModel, Direction.UP, random),
                getSpriteForFace(bottomModel, Direction.DOWN, random),
                getSpriteForFace(bottomModel, Direction.NORTH, random),
                (bottomBase == Blocks.GRASS_BLOCK) ? 0 : -1
        );

        BlockStateModel topModel = Minecraft.getInstance()
                .getModelManager().getBlockStateModelSet().get(topBase.defaultBlockState());
        RampMeshBuilder.emitHalfSlab(
                emitter, 0.5f, 1.0f,
                getSpriteForFace(topModel, Direction.UP, random),
                getSpriteForFace(topModel, Direction.DOWN, random),
                getSpriteForFace(topModel, Direction.NORTH, random),
                (topBase == Blocks.GRASS_BLOCK) ? 0 : -1
        );
    }

    private void emitCombinedVerticalRamp(
            QuadEmitter emitter, BlockAndTintGetter blockView, BlockPos pos,
            BlockState state, RandomSource random
    ) {
        Block primaryBase = Blocks.OAK_PLANKS;
        Block secondaryBase = Blocks.STONE_BRICKS;

        if (blockView.getBlockEntityRenderData(pos) instanceof CombinedBlockEntity.RenderData data) {
            primaryBase = data.primaryBlock();
            secondaryBase = data.secondaryBlock();
        }

        Direction facing = state.getValue(com.ndrsbox.rampblocks.block.CombinedVerticalRampBlock.FACING);

        BlockStateModel primaryModel = Minecraft.getInstance()
                .getModelManager().getBlockStateModelSet().get(primaryBase.defaultBlockState());
        RampMeshBuilder.emitVerticalRamp(
                emitter, facing,
                getSpriteForFace(primaryModel, Direction.UP, random),
                getSpriteForFace(primaryModel, Direction.DOWN, random),
                getSpriteForFace(primaryModel, Direction.NORTH, random),
                (primaryBase == Blocks.GRASS_BLOCK) ? 0 : -1
        );

        BlockStateModel secondaryModel = Minecraft.getInstance()
                .getModelManager().getBlockStateModelSet().get(secondaryBase.defaultBlockState());
        RampMeshBuilder.emitVerticalRamp(
                emitter, facing.getOpposite(),
                getSpriteForFace(secondaryModel, Direction.UP, random),
                getSpriteForFace(secondaryModel, Direction.DOWN, random),
                getSpriteForFace(secondaryModel, Direction.NORTH, random),
                (secondaryBase == Blocks.GRASS_BLOCK) ? 0 : -1
        );
    }

}
