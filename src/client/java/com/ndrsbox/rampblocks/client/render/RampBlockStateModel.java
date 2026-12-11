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

}
