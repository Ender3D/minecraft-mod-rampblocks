package com.ndrsbox.rampblocks.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;

public class RampSpecialItemRenderer implements NoDataSpecialModelRenderer {

    @Override
    public void getExtents(java.util.function.Consumer<org.joml.Vector3fc> output) {
        output.accept(new org.joml.Vector3f(0, 0, 0));
        output.accept(new org.joml.Vector3f(1, 1, 1));
    }

    private final Block baseBlock;
    private final String shape;

    public RampSpecialItemRenderer(Block baseBlock) {
        this(baseBlock, "ramp");
    }

    public RampSpecialItemRenderer(Block baseBlock, String shape) {
        this.baseBlock = baseBlock;
        this.shape = shape;
    }

    @Override
    public void submit(
            PoseStack poseStack, SubmitNodeCollector collector,
            int light, int overlay, boolean hasFoil, int outlineColor
    ) {
        RandomSource random = RandomSource.create(42L);
        BlockState baseState = this.baseBlock.defaultBlockState();
        BlockStateModel baseModel = Minecraft.getInstance()
                .getModelManager().getBlockStateModelSet().get(baseState);

        TextureAtlasSprite top = getSprite(baseModel, Direction.UP, random);
        TextureAtlasSprite bottom = getSprite(baseModel, Direction.DOWN, random);
        TextureAtlasSprite side = getSprite(baseModel, Direction.NORTH, random);

        int topColor = (this.baseBlock == net.minecraft.world.level.block.Blocks.GRASS_BLOCK)
                ? (0xFF000000 | net.minecraft.world.level.GrassColor.getDefaultColor())
                : -1;

        var renderType = this.shape.endsWith("_pane")
                ? RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)
                : RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS);

        collector.submitCustomGeometry(poseStack, renderType, (pose, consumer) -> {
            Matrix4f mat = pose.pose();
            switch (this.shape) {
                case "ramp_pane" -> emitRampPaneItem(consumer, mat, top, side, topColor, light, overlay);
                case "gable_pane" -> emitGablePaneItem(consumer, mat, top, side, topColor, light, overlay);
                case "pyramid_ramp" -> emitPyramidItem(consumer, mat, bottom, side, topColor, light, overlay);
                case "gentle_ramp" -> emitGentleItem(consumer, mat, top, bottom, side, topColor, light, overlay);
                case "half_vertical_ramp" -> emitHalfVerticalItem(consumer, mat, top, bottom, side, topColor, light, overlay);
                case "vertical_ramp" -> {
                    Matrix4f verticalMat = new Matrix4f(mat)
                            .translate(0.5f, 0.5f, 0.5f)
                            .rotateY((float) Math.toRadians(-30.0f))
                            .rotateX((float) Math.toRadians(0.0f))
                            .translate(-0.5f, -0.5f, -0.5f);
                    emitVerticalItem(consumer, verticalMat, top, bottom, side, topColor, light, overlay);
                }
                case "ridge_ramp" -> {
                    Matrix4f ridgeMat = new Matrix4f(mat)
                            .translate(0.5f, 0.5f, 0.5f)
                            .rotateY((float) Math.toRadians(-15.0f))
                            .rotateX((float) Math.toRadians(0.0f))
                            .translate(-0.5f, -0.5f, -0.5f);
                    emitRidgeItem(consumer, ridgeMat, top, bottom, side, topColor, light, overlay);
                }
                case "wall_spike" -> {
                    Matrix4f spikeMat = new Matrix4f(mat)
                            .translate(0.2f, 0.2f, 0.5f)
                            .rotateY((float) Math.toRadians(-6.0f))
                            .rotateX((float) Math.toRadians(10.0f))
                            .translate(-0.5f, -0.5f, -0.5f);
                    emitWallSpikeItem(consumer, spikeMat, top, bottom, side, topColor, light, overlay);
                }
                default -> emitStandardItem(consumer, mat, top, bottom, side, topColor, light, overlay);
            }
        });
    }

    private static void emitStandardItem(
            VertexConsumer c, Matrix4f mat, TextureAtlasSprite top, TextureAtlasSprite bottom, TextureAtlasSprite side,
            int topColor, int light, int overlay
    ) {
        quad(c, mat, top, topColor, light, overlay, 0,1,1, 1,1, 0,0,0, 1,0, 1,0,0, 0,0, 1,1,1, 0,1, 0,1,0);
        quad(c, mat, bottom, -1, light, overlay, 0,0,1, 0,1, 1,0,1, 1,1, 1,0,0, 1,0, 0,0,0, 0,0, 0,-1,0);
        quad(c, mat, side, -1, light, overlay, 1,1,1, 0,0, 1,0,1, 0,1, 0,0,1, 1,1, 0,1,1, 1,0, 0,0,1);
        quad(c, mat, side, -1, light, overlay, 0,1,1, 1,0, 0,0,1, 1,1, 0,0,0, 0,1, 0,0,0, 0,1, -1,0,0);
        quad(c, mat, side, -1, light, overlay, 1,1,1, 0,0, 1,0,0, 1,1, 1,0,1, 0,1, 1,0,1, 0,1, 1,0,0);
    }

    private static void emitVerticalItem(
            VertexConsumer c, Matrix4f mat, TextureAtlasSprite top, TextureAtlasSprite bottom, TextureAtlasSprite side,
            int topColor, int light, int overlay
    ) {
        quad(c, mat, top, topColor, light, overlay, 1,1,1, 1,1, 1,1,0, 1,0, 0,1,1, 0,1, 0,1,1, 0,1, 0,1,0);
        quad(c, mat, bottom, -1, light, overlay, 1,0,1, 1,1, 0,0,1, 0,1, 1,0,0, 1,0, 1,0,0, 1,0, 0,-1,0);
        quad(c, mat, side, -1, light, overlay, 1,1,0, 0,0, 1,0,0, 0,1, 1,0,1, 1,1, 1,1,1, 1,0, 1,0,0);
        quad(c, mat, side, -1, light, overlay, 1,1,1, 0,0, 1,0,1, 0,1, 0,0,1, 1,1, 0,1,1, 1,0, 0,0,1);
        quad(c, mat, side, -1, light, overlay, 0,1,1, 0,0, 0,0,1, 0,1, 1,0,0, 1,1, 1,1,0, 1,0, -0.7f,0,-0.7f);
    }

    private static void emitPyramidItem(
            VertexConsumer c, Matrix4f mat, TextureAtlasSprite bottom, TextureAtlasSprite side,
            int topColor, int light, int overlay
    ) {
        quad(c, mat, bottom, -1, light, overlay, 0,0,1, 0,1, 1,0,1, 1,1, 1,0,0, 1,0, 0,0,0, 0,0, 0,-1,0);
        quad(c, mat, side, topColor, light, overlay, 0,0,0, 0,1, 0.5f,1,0.5f, 0.5f,0, 0.5f,1,0.5f, 0.5f,0, 1,0,0, 1,1, 0,0.7f,-0.7f);
        quad(c, mat, side, topColor, light, overlay, 1,0,0, 0,1, 0.5f,1,0.5f, 0.5f,0, 0.5f,1,0.5f, 0.5f,0, 1,0,1, 1,1, 0.7f,0.7f,0);
        quad(c, mat, side, topColor, light, overlay, 1,0,1, 0,1, 0.5f,1,0.5f, 0.5f,0, 0.5f,1,0.5f, 0.5f,0, 0,0,1, 1,1, 0,0.7f,0.7f);
        quad(c, mat, side, topColor, light, overlay, 0,0,1, 0,1, 0.5f,1,0.5f, 0.5f,0, 0.5f,1,0.5f, 0.5f,0, 0,0,0, 1,1, -0.7f,0.7f,0);
    }

    private static void emitRidgeItem(
            VertexConsumer c, Matrix4f mat, TextureAtlasSprite top, TextureAtlasSprite bottom, TextureAtlasSprite side,
            int topColor, int light, int overlay
    ) {
        // Bottom square base
        quad(c, mat, bottom, -1, light, overlay, 0,0,1, 0,1, 1,0,1, 1,1, 1,0,0, 1,0, 0,0,0, 0,0, 0,-1,0);
        // Front (Z = 0) and Back (Z = 1) flat triangular gable ends
        quad(c, mat, side, -1, light, overlay, 1,0,0, 0,1, 0.5f,1,0, 0.5f,0, 0.5f,1,0, 0.5f,0, 0,0,0, 1,1, 0,0,-1);
        quad(c, mat, side, -1, light, overlay, 0,0,1, 0,1, 0.5f,1,1, 0.5f,0, 0.5f,1,1, 0.5f,0, 1,0,1, 1,1, 0,0,1);
        // Left (West) and Right (East) sloped roof faces (uses topColor for grass tint!)
        quad(c, mat, top, topColor, light, overlay, 0,0,1, 0,1, 0.5f,1,1, 0,0, 0.5f,1,0, 1,0, 0,0,0, 1,1, -0.7f,0.7f,0);
        quad(c, mat, top, topColor, light, overlay, 1,0,0, 0,1, 0.5f,1,0, 0,0, 0.5f,1,1, 1,0, 1,0,1, 1,1, 0.7f,0.7f,0);
    }

    private static void emitWallSpikeItem(
            VertexConsumer c, Matrix4f mat, TextureAtlasSprite top, TextureAtlasSprite bottom, TextureAtlasSprite side,
            int topColor, int light, int overlay
    ) {
        // Back square base (Z = 1)
        quad(c, mat, side, -1, light, overlay, 1,1,1, 0,0, 1,0,1, 0,1, 0,0,1, 1,1, 0,1,1, 1,0, 0,0,1);
        // Top slope (uses topColor for grass tint!)
        quad(c, mat, top, topColor, light, overlay, 0,1,1, 0,1, 0.5f,0.5f,0, 0.5f,0, 0.5f,0.5f,0, 0.5f,0, 1,1,1, 1,1, 0,0.7f,-0.7f);
        // Bottom slope
        quad(c, mat, bottom, -1, light, overlay, 1,0,1, 0,1, 0.5f,0.5f,0, 0.5f,0, 0.5f,0.5f,0, 0.5f,0, 0,0,1, 1,1, 0,-0.7f,-0.7f);
        // Left slope (X = 0)
        quad(c, mat, side, -1, light, overlay, 0,0,1, 0,1, 0.5f,0.5f,0, 0.5f,0, 0.5f,0.5f,0, 0.5f,0, 0,1,1, 1,1, -0.7f,0,-0.7f);
        // Right slope (X = 1)
        quad(c, mat, side, -1, light, overlay, 1,1,1, 0,1, 0.5f,0.5f,0, 0.5f,0, 0.5f,0.5f,0, 0.5f,0, 1,0,1, 1,1, 0.7f,0,-0.7f);
    }

    private static void emitHalfVerticalItem(
            VertexConsumer c, Matrix4f mat, TextureAtlasSprite top, TextureAtlasSprite bottom, TextureAtlasSprite side,
            int topColor, int light, int overlay
    ) {
        quad(c, mat, top, topColor, light, overlay, 1,1,1, 1,1, 1,1,0.5f, 1,0.5f, 0.5f,1,1, 0.5f,1, 0.5f,1,1, 0.5f,1, 0,1,0);
        quad(c, mat, bottom, -1, light, overlay, 1,0,1, 1,1, 0.5f,0,1, 0.5f,1, 1,0,0.5f, 1,0.5f, 1,0,0.5f, 1,0.5f, 0,-1,0);
        quad(c, mat, side, -1, light, overlay, 1,1,1, 0.5f,0, 1,0,1, 0.5f,1, 1,0,0.5f, 1,1, 1,1,0.5f, 1,0, 1,0,0);
        quad(c, mat, side, -1, light, overlay, 0.5f,1,1, 0.5f,0, 0.5f,0,1, 0.5f,1, 1,0,1, 1,1, 1,1,1, 1,0, 0,0,1);
        quad(c, mat, side, -1, light, overlay, 1,1,0.5f, 0,0, 1,0,0.5f, 0,1, 0.5f,0,1, 0.7f,1, 0.5f,1,1, 0.7f,0, -0.7f,0,-0.7f);
    }

    private static void emitGentleItem(
            VertexConsumer c, Matrix4f mat, TextureAtlasSprite top, TextureAtlasSprite bottom, TextureAtlasSprite side,
            int topColor, int light, int overlay
    ) {
        quad(c, mat, top, topColor, light, overlay, 0,0.5f,1, 1,1, 0,0,0, 1,0, 1,0,0, 0,0, 1,0.5f,1, 0,1, 0,1,0);
        quad(c, mat, bottom, -1, light, overlay, 0,0,1, 0,1, 1,0,1, 1,1, 1,0,0, 1,0, 0,0,0, 0,0, 0,-1,0);
        quad(c, mat, side, -1, light, overlay, 1,0.5f,1, 0,0.5f, 1,0,1, 0,1, 0,0,1, 1,1, 0,0.5f,1, 1,0.5f, 0,0,1);
        quad(c, mat, side, -1, light, overlay, 0,0.5f,1, 1,0.5f, 0,0,1, 1,1, 0,0,0, 0,1, 0,0,0, 0,1, -1,0,0);
        quad(c, mat, side, -1, light, overlay, 1,0.5f,1, 0,0.5f, 1,0,0, 1,1, 1,0,1, 0,1, 1,0,1, 0,1, 1,0,0);
    }

    private static void emitRampPaneItem(
            VertexConsumer c, Matrix4f mat, TextureAtlasSprite top, TextureAtlasSprite side,
            int topColor, int light, int overlay
    ) {
        float t = 0.125f;
        // Top & bottom sloped glass faces
        quad(c, mat, top, topColor, light, overlay, 0,1,1-t, 1,1, 0,t,0, 1,0, 1,t,0, 0,0, 1,1,1-t, 0,1, 0,0.7f,-0.7f);
        quad(c, mat, top, topColor, light, overlay, 0,0,t, 0,1, 1,0,t, 1,1, 1,1-t,1, 1,0, 0,1-t,1, 0,0, 0,-0.7f,0.7f);
        // Front, back, left & right 2px rims
        quad(c, mat, side, -1, light, overlay, 1,t,0, 0,0, 1,0,t, 0,1, 0,0,t, 1,1, 0,t,0, 1,0, 0,-0.7f,-0.7f);
        quad(c, mat, side, -1, light, overlay, 0,1,1-t, 0,0, 0,1-t,1, 0,1, 1,1-t,1, 1,1, 1,1,1-t, 1,0, 0,0.7f,0.7f);
        quad(c, mat, side, -1, light, overlay, 0,t,0, 1,0, 0,0,t, 1,1, 0,1-t,1, 0,1, 0,1,1-t, 0,1, -1,0,0);
        quad(c, mat, side, -1, light, overlay, 1,1,1-t, 0,0, 1,1-t,1, 0,1, 1,0,t, 1,1, 1,t,0, 1,0, 1,0,0);
    }

    private static void emitGablePaneItem(
            VertexConsumer c, Matrix4f mat, TextureAtlasSprite top, TextureAtlasSprite side,
            int topColor, int light, int overlay
    ) {
        float z0 = 0.4375f, z1 = 0.5625f;
        // Front (z0) & back (z1) triangular glass faces
        quad(c, mat, top, topColor, light, overlay, 1,1,z0, 0,0, 1,0,z0, 0,1, 0,0,z0, 1,1, 0,0,z0, 1,1, 0,0,-1);
        quad(c, mat, top, topColor, light, overlay, 0,0,z1, 0,1, 1,0,z1, 1,1, 1,1,z1, 1,0, 1,1,z1, 1,0, 0,0,1);
        // Bottom, vertical back, and 45-degree sloped glass edges
        quad(c, mat, side, -1, light, overlay, 0,0,z1, 0,1, 1,0,z1, 1,1, 1,0,z0, 1,0, 0,0,z0, 0,0, 0,-1,0);
        quad(c, mat, side, -1, light, overlay, 1,1,z1, 0,0, 1,0,z1, 0,1, 1,0,z0, 1,1, 1,1,z0, 1,0, 1,0,0);
        quad(c, mat, side, -1, light, overlay, 0,0,z0, 1,0, 0,0,z1, 1,1, 1,1,z1, 0,1, 1,1,z0, 0,0, -0.7f,0.7f,0);
    }

    public record Unbaked(Identifier blockId, String shape) implements SpecialModelRenderer.Unbaked<Void> {
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Identifier.CODEC.fieldOf("block").forGetter(Unbaked::blockId),
                Codec.STRING.optionalFieldOf("shape", "ramp").forGetter(Unbaked::shape)
        ).apply(instance, Unbaked::new));

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public SpecialModelRenderer<Void> bake(BakingContext context) {
            return new RampSpecialItemRenderer(BuiltInRegistries.BLOCK.getValue(this.blockId), this.shape);
        }
    }
    private static void quad(
            VertexConsumer c, Matrix4f mat, TextureAtlasSprite sprite, int color, int light, int overlay,
            float x0, float y0, float z0, float u0, float v0,
            float x1, float y1, float z1, float u1, float v1,
            float x2, float y2, float z2, float u2, float v2,
            float x3, float y3, float z3, float u3, float v3,
            float nx, float ny, float nz
    ) {
        c.addVertex(mat, x0, y0, z0).setColor(color).setUv(sprite.getU(u0), sprite.getV(v0)).setOverlay(overlay).setLight(light).setNormal(nx, ny, nz);
        c.addVertex(mat, x1, y1, z1).setColor(color).setUv(sprite.getU(u1), sprite.getV(v1)).setOverlay(overlay).setLight(light).setNormal(nx, ny, nz);
        c.addVertex(mat, x2, y2, z2).setColor(color).setUv(sprite.getU(u2), sprite.getV(v2)).setOverlay(overlay).setLight(light).setNormal(nx, ny, nz);
        c.addVertex(mat, x3, y3, z3).setColor(color).setUv(sprite.getU(u3), sprite.getV(v3)).setOverlay(overlay).setLight(light).setNormal(nx, ny, nz);
    }

    private static TextureAtlasSprite getSprite(BlockStateModel model, Direction dir, RandomSource random) {
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(random, parts);

        for (BlockStateModelPart part : parts) {
            var quads = part.getQuads(dir);
            if (!quads.isEmpty()) {
                return quads.getFirst().materialInfo().sprite();
            }
        }

        for (BlockStateModelPart part : parts) {
            var unculled = part.getQuads(null);
            if (!unculled.isEmpty()) {
                for (var quad : unculled) {
                    if (quad.direction() == dir) {
                        return quad.materialInfo().sprite();
                    }
                }
                return unculled.getFirst().materialInfo().sprite();
            }
        }

        return model.particleMaterial().sprite();
    }
}
