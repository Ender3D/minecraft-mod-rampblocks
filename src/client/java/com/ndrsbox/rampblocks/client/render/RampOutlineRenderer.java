package com.ndrsbox.rampblocks.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.ndrsbox.rampblocks.block.GentleRampBlock;
import com.ndrsbox.rampblocks.block.PyramidRampBlock;
import com.ndrsbox.rampblocks.block.RampBlock;
import com.ndrsbox.rampblocks.block.VerticalRampBlock;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import org.joml.Matrix4f;

public final class RampOutlineRenderer {

    private RampOutlineRenderer() {}

    public static void submitRampOutline(
            PoseStack poseStack, SubmitNodeCollector collector,
            RenderType renderType, BlockState state, int color, float width
    ) {
        Block block = state.getBlock();
        collector.submitCustomGeometry(poseStack, renderType, (pose, consumer) -> {
            if (block instanceof RampBlock) {
                Direction facing = state.getValue(RampBlock.FACING).getOpposite();
                boolean flipY = state.getValue(RampBlock.HALF) == Half.TOP;
                StairsShape shape = state.getValue(RampBlock.SHAPE);
                boolean mirrorX = (shape == StairsShape.INNER_RIGHT || shape == StairsShape.OUTER_RIGHT);
                drawRampEdges(pose, consumer, facing, flipY, mirrorX, shape, color, width);
            } else if (block instanceof VerticalRampBlock) {
                drawVerticalEdges(pose, consumer, state.getValue(VerticalRampBlock.FACING), color, width);
            } else if (block instanceof PyramidRampBlock) {
                drawPyramidEdges(pose, consumer, state.getValue(PyramidRampBlock.HALF) == Half.TOP, color, width);
            } else if (block instanceof GentleRampBlock) {
                Direction facing = state.getValue(GentleRampBlock.FACING).getOpposite();
                boolean flipY = state.getValue(GentleRampBlock.HALF) == Half.TOP;
                boolean upper = state.getValue(GentleRampBlock.PART) == GentleRampBlock.Part.UPPER;
                StairsShape shape = state.getValue(GentleRampBlock.SHAPE);
                boolean mirrorX = (shape == StairsShape.INNER_RIGHT || shape == StairsShape.OUTER_RIGHT);
                drawGentleEdges(pose, consumer, facing, flipY, mirrorX, upper, shape, color, width);
            }else if (block instanceof com.ndrsbox.rampblocks.block.WallSpikeBlock) {
                drawWallSpikeEdges(pose, consumer, state.getValue(com.ndrsbox.rampblocks.block.WallSpikeBlock.FACING), color, width);
            }else if (block instanceof com.ndrsbox.rampblocks.block.RidgeRampBlock) {
                Direction dir = (state.getValue(com.ndrsbox.rampblocks.block.RidgeRampBlock.FACING).getAxis() == Direction.Axis.X)
                        ? Direction.EAST : Direction.NORTH;
                boolean flipY = state.getValue(com.ndrsbox.rampblocks.block.RidgeRampBlock.HALF) == Half.TOP;
                drawRidgeEdges(pose, consumer, dir, flipY, color, width);
            }else if (block instanceof com.ndrsbox.rampblocks.block.HalfVerticalRampBlock) {
                drawHalfVerticalEdges(
                        pose, consumer,
                        state.getValue(com.ndrsbox.rampblocks.block.HalfVerticalRampBlock.FACING),
                        state.getValue(com.ndrsbox.rampblocks.block.HalfVerticalRampBlock.MIRRORED),
                        color, width
                );
            }else if (block instanceof com.ndrsbox.rampblocks.block.RampPaneBlock) {
                Direction facing = state.getValue(com.ndrsbox.rampblocks.block.RampPaneBlock.FACING).getOpposite();
                boolean flipY = state.getValue(com.ndrsbox.rampblocks.block.RampPaneBlock.HALF) == Half.TOP;
                drawRampPaneEdges(pose, consumer, facing, flipY, color, width);
            } else if (block instanceof com.ndrsbox.rampblocks.block.GablePaneBlock) {
                Direction facing = state.getValue(com.ndrsbox.rampblocks.block.GablePaneBlock.FACING).getOpposite();
                boolean flipY = state.getValue(com.ndrsbox.rampblocks.block.GablePaneBlock.HALF) == Half.TOP;
                boolean mirrored = state.getValue(com.ndrsbox.rampblocks.block.GablePaneBlock.MIRRORED);
                drawGablePaneEdges(pose, consumer, facing, flipY, mirrored, color, width);
            }
        });
    }

    private static void drawRampEdges(
            PoseStack.Pose pose, VertexConsumer consumer,
            Direction facing, boolean flipY, boolean mirrorX, StairsShape shape, int color, float width
    ) {
        line(pose, consumer, facing, flipY, mirrorX, color, width, 0, 0, 0, 1, 0, 0);
        line(pose, consumer, facing, flipY, mirrorX, color, width, 1, 0, 0, 1, 0, 1);
        line(pose, consumer, facing, flipY, mirrorX, color, width, 1, 0, 1, 0, 0, 1);
        line(pose, consumer, facing, flipY, mirrorX, color, width, 0, 0, 1, 0, 0, 0);

        switch (shape) {
            case STRAIGHT -> {
                line(pose, consumer, facing, flipY, mirrorX, color, width, 0, 0, 1, 0, 1, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 1, 0, 1, 1, 1, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 0, 1, 1, 1, 1, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 0, 0, 0, 0, 1, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 1, 0, 0, 1, 1, 1);
            }
            case OUTER_LEFT, OUTER_RIGHT -> {
                line(pose, consumer, facing, flipY, mirrorX, color, width, 1, 0, 1, 1, 1, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 0, 0, 1, 1, 1, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 1, 0, 0, 1, 1, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 0, 0, 0, 1, 1, 1);
            }
            case INNER_LEFT, INNER_RIGHT -> {
                line(pose, consumer, facing, flipY, mirrorX, color, width, 0, 0, 1, 0, 1, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 1, 0, 1, 1, 1, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 1, 0, 0, 1, 1, 0);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 0, 1, 1, 1, 1, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 1, 1, 0, 1, 1, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 0, 0, 0, 0, 1, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 0, 0, 0, 1, 1, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 0, 0, 0, 1, 1, 0);
            }
        }
    }

    private static void drawVerticalEdges(
            PoseStack.Pose pose, VertexConsumer consumer, Direction facing, int color, float width
    ) {
        // Bottom triangle (Y = 0)
        line(pose, consumer, facing, false, false, color, width, 1, 0, 1,  1, 0, 0);
        line(pose, consumer, facing, false, false, color, width, 1, 0, 0,  0, 0, 1);
        line(pose, consumer, facing, false, false, color, width, 0, 0, 1,  1, 0, 1);
        // Top triangle (Y = 1)
        line(pose, consumer, facing, false, false, color, width, 1, 1, 1,  1, 1, 0);
        line(pose, consumer, facing, false, false, color, width, 1, 1, 0,  0, 1, 1);
        line(pose, consumer, facing, false, false, color, width, 0, 1, 1,  1, 1, 1);
        // 3 vertical posts
        line(pose, consumer, facing, false, false, color, width, 1, 0, 1,  1, 1, 1);
        line(pose, consumer, facing, false, false, color, width, 1, 0, 0,  1, 1, 0);
        line(pose, consumer, facing, false, false, color, width, 0, 0, 1,  0, 1, 1);
    }

    private static void drawPyramidEdges(
            PoseStack.Pose pose, VertexConsumer consumer, boolean flipY, int color, float width
    ) {
        // Base square (Y = 0 before flipY)
        line(pose, consumer, Direction.NORTH, flipY, false, color, width, 0, 0, 0,  1, 0, 0);
        line(pose, consumer, Direction.NORTH, flipY, false, color, width, 1, 0, 0,  1, 0, 1);
        line(pose, consumer, Direction.NORTH, flipY, false, color, width, 1, 0, 1,  0, 0, 1);
        line(pose, consumer, Direction.NORTH, flipY, false, color, width, 0, 0, 1,  0, 0, 0);
        // 4 diagonal ridges meeting at apex (0.5, 1.0, 0.5)
        line(pose, consumer, Direction.NORTH, flipY, false, color, width, 0, 0, 0,  0.5f, 1, 0.5f);
        line(pose, consumer, Direction.NORTH, flipY, false, color, width, 1, 0, 0,  0.5f, 1, 0.5f);
        line(pose, consumer, Direction.NORTH, flipY, false, color, width, 1, 0, 1,  0.5f, 1, 0.5f);
        line(pose, consumer, Direction.NORTH, flipY, false, color, width, 0, 0, 1,  0.5f, 1, 0.5f);
    }

    private static void drawRidgeEdges(
            PoseStack.Pose pose, VertexConsumer consumer, Direction dir, boolean flipY, int color, float width
    ) {
        // Base square (Y = 0 before flipY)
        line(pose, consumer, dir, flipY, false, color, width, 0, 0, 0,  1, 0, 0);
        line(pose, consumer, dir, flipY, false, color, width, 1, 0, 0,  1, 0, 1);
        line(pose, consumer, dir, flipY, false, color, width, 1, 0, 1,  0, 0, 1);
        line(pose, consumer, dir, flipY, false, color, width, 0, 0, 1,  0, 0, 0);
        // Front (Z = 0) and Back (Z = 1) triangular gable edges
        line(pose, consumer, dir, flipY, false, color, width, 0, 0, 0,  0.5f, 1, 0);
        line(pose, consumer, dir, flipY, false, color, width, 1, 0, 0,  0.5f, 1, 0);
        line(pose, consumer, dir, flipY, false, color, width, 0, 0, 1,  0.5f, 1, 1);
        line(pose, consumer, dir, flipY, false, color, width, 1, 0, 1,  0.5f, 1, 1);
        // Top center ridge line (from Z = 0 to Z = 1)
        line(pose, consumer, dir, flipY, false, color, width, 0.5f, 1, 0,  0.5f, 1, 1);
    }

    private static void drawWallSpikeEdges(
            PoseStack.Pose pose, VertexConsumer consumer, Direction facing, int color, float width
    ) {
        // Back square base (Z = 1)
        line(pose, consumer, facing, false, false, color, width, 0, 0, 1,  1, 0, 1);
        line(pose, consumer, facing, false, false, color, width, 1, 0, 1,  1, 1, 1);
        line(pose, consumer, facing, false, false, color, width, 1, 1, 1,  0, 1, 1);
        line(pose, consumer, facing, false, false, color, width, 0, 1, 1,  0, 0, 1);
        // 4 diagonal edges meeting at tip (0.5, 0.5, 0.0)
        line(pose, consumer, facing, false, false, color, width, 0, 0, 1,  0.5f, 0.5f, 0.0f);
        line(pose, consumer, facing, false, false, color, width, 1, 0, 1,  0.5f, 0.5f, 0.0f);
        line(pose, consumer, facing, false, false, color, width, 1, 1, 1,  0.5f, 0.5f, 0.0f);
        line(pose, consumer, facing, false, false, color, width, 0, 1, 1,  0.5f, 0.5f, 0.0f);
    }

    private static void drawHalfVerticalEdges(
            PoseStack.Pose pose, VertexConsumer consumer, Direction facing, boolean mirrored, int color, float width
    ) {
        float px = mirrored ? 0.0f : 1.0f;
        float pz = mirrored ? 1.0f : 0.0f;

        for (float y : new float[]{0.0f, 1.0f}) {
            line(pose, consumer, facing, false, false, color, width, 1, y, 1,     px, y, pz);
            line(pose, consumer, facing, false, false, color, width, px, y, pz,   0.5f, y, 0.5f);
            line(pose, consumer, facing, false, false, color, width, 0.5f, y, 0.5f, 1, y, 1);
        }
        line(pose, consumer, facing, false, false, color, width, 1, 0, 1,       1, 1, 1);
        line(pose, consumer, facing, false, false, color, width, px, 0, pz,     px, 1, pz);
        line(pose, consumer, facing, false, false, color, width, 0.5f, 0, 0.5f, 0.5f, 1, 0.5f);
    }

    private static void drawGentleEdges(
            PoseStack.Pose pose, VertexConsumer consumer,
            Direction facing, boolean flipY, boolean mirrorX,
            boolean upper, StairsShape shape, int color, float width
    ) {
        float yLow = upper ? 0.5f : 0.0f;
        float yHigh = yLow + 0.5f;

        // Bottom square base (Y = 0)
        line(pose, consumer, facing, flipY, mirrorX, color, width, 0, 0, 0,  1, 0, 0);
        line(pose, consumer, facing, flipY, mirrorX, color, width, 1, 0, 0,  1, 0, 1);
        line(pose, consumer, facing, flipY, mirrorX, color, width, 1, 0, 1,  0, 0, 1);
        line(pose, consumer, facing, flipY, mirrorX, color, width, 0, 0, 1,  0, 0, 0);

        switch (shape) {
            case STRAIGHT -> {
                line(pose, consumer, facing, flipY, mirrorX, color, width, 0, 0, 1,  0, yHigh, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 1, 0, 1,  1, yHigh, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 0, yHigh, 1,  1, yHigh, 1);
                if (upper) {
                    line(pose, consumer, facing, flipY, mirrorX, color, width, 0, 0, 0,  0, yLow, 0);
                    line(pose, consumer, facing, flipY, mirrorX, color, width, 1, 0, 0,  1, yLow, 0);
                    line(pose, consumer, facing, flipY, mirrorX, color, width, 0, yLow, 0,  1, yLow, 0);
                }
                line(pose, consumer, facing, flipY, mirrorX, color, width, 0, yLow, 0,  0, yHigh, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 1, yLow, 0,  1, yHigh, 1);
            }
            case OUTER_LEFT, OUTER_RIGHT -> {
                // Peak post at (1, yHigh, 1)
                line(pose, consumer, facing, flipY, mirrorX, color, width, 1, 0, 1,  1, yHigh, 1);
                if (upper) {
                    // 3 lower posts & 2 front lip edges at yLow
                    line(pose, consumer, facing, flipY, mirrorX, color, width, 0, 0, 0,  0, yLow, 0);
                    line(pose, consumer, facing, flipY, mirrorX, color, width, 1, 0, 0,  1, yLow, 0);
                    line(pose, consumer, facing, flipY, mirrorX, color, width, 0, 0, 1,  0, yLow, 1);
                    line(pose, consumer, facing, flipY, mirrorX, color, width, 0, yLow, 0,  1, yLow, 0);
                    line(pose, consumer, facing, flipY, mirrorX, color, width, 0, yLow, 0,  0, yLow, 1);
                }
                // 3 sloped edges meeting at peak (1, yHigh, 1)
                line(pose, consumer, facing, flipY, mirrorX, color, width, 0, yLow, 1,  1, yHigh, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 1, yLow, 0,  1, yHigh, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 0, yLow, 0,  1, yHigh, 1);
            }
            case INNER_LEFT, INNER_RIGHT -> {
                // 3 high posts & 2 top ridges at yHigh
                line(pose, consumer, facing, flipY, mirrorX, color, width, 0, 0, 1,  0, yHigh, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 1, 0, 1,  1, yHigh, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 1, 0, 0,  1, yHigh, 0);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 0, yHigh, 1,  1, yHigh, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 1, yHigh, 0,  1, yHigh, 1);
                if (upper) {
                    line(pose, consumer, facing, flipY, mirrorX, color, width, 0, 0, 0,  0, yLow, 0);
                }
                // 3 sloped edges meeting at valley corner (0, yLow, 0)
                line(pose, consumer, facing, flipY, mirrorX, color, width, 0, yLow, 0,  0, yHigh, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 0, yLow, 0,  1, yHigh, 1);
                line(pose, consumer, facing, flipY, mirrorX, color, width, 0, yLow, 0,  1, yHigh, 0);
            }
        }
    }

    private static void drawRampPaneEdges(
            PoseStack.Pose pose, VertexConsumer consumer,
            Direction facing, boolean flipY, int color, float width
    ) {
        float t = 0.125f;
        // Outer sloped perimeter (0,0,0) -> (0,1,1)
        line(pose, consumer, facing, flipY, false, color, width, 0, 0, 0, 1, 0, 0);
        line(pose, consumer, facing, flipY, false, color, width, 1, 0, 0, 1, 1, 1);
        line(pose, consumer, facing, flipY, false, color, width, 1, 1, 1, 0, 1, 1);
        line(pose, consumer, facing, flipY, false, color, width, 0, 1, 1, 0, 0, 0);
        // Inner underside sloped perimeter
        line(pose, consumer, facing, flipY, false, color, width, 0, 0, t,     1, 0, t);
        line(pose, consumer, facing, flipY, false, color, width, 1, 0, t,     1, 1 - t, 1);
        line(pose, consumer, facing, flipY, false, color, width, 1, 1 - t, 1, 0, 1 - t, 1);
        line(pose, consumer, facing, flipY, false, color, width, 0, 1 - t, 1, 0, 0, t);
        // Flush bottom & top end-cap edges
        line(pose, consumer, facing, flipY, false, color, width, 0, 0, 0, 0, 0, t);
        line(pose, consumer, facing, flipY, false, color, width, 1, 0, 0, 1, 0, t);
        line(pose, consumer, facing, flipY, false, color, width, 0, 1, 1, 0, 1 - t, 1);
        line(pose, consumer, facing, flipY, false, color, width, 1, 1, 1, 1, 1 - t, 1);
    }


    private static void drawGablePaneEdges(
            PoseStack.Pose pose, VertexConsumer consumer,
            Direction facing, boolean flipY, boolean mirrored, int color, float width
    ) {
        float z0 = 0.4375f, z1 = 0.5625f;
        // Front triangle (z0)
        line(pose, consumer, facing, flipY, mirrored, color, width, 0, 0, z0, 1, 0, z0);
        line(pose, consumer, facing, flipY, mirrored, color, width, 1, 0, z0, 1, 1, z0);
        line(pose, consumer, facing, flipY, mirrored, color, width, 1, 1, z0, 0, 0, z0);
        // Back triangle (z1)
        line(pose, consumer, facing, flipY, mirrored, color, width, 0, 0, z1, 1, 0, z1);
        line(pose, consumer, facing, flipY, mirrored, color, width, 1, 0, z1, 1, 1, z1);
        line(pose, consumer, facing, flipY, mirrored, color, width, 1, 1, z1, 0, 0, z1);
        // 3 corner thickness edges
        line(pose, consumer, facing, flipY, mirrored, color, width, 0, 0, z0, 0, 0, z1);
        line(pose, consumer, facing, flipY, mirrored, color, width, 1, 0, z0, 1, 0, z1);
        line(pose, consumer, facing, flipY, mirrored, color, width, 1, 1, z0, 1, 1, z1);
    }

    private static void line(
            PoseStack.Pose pose, VertexConsumer consumer,
            Direction facing, boolean flipY, boolean mirrorX, int color, float width,
            float x0, float y0, float z0, float x1, float y1, float z1
    ) {
        float[] a = transform(x0, y0, z0, facing, flipY, mirrorX);
        float[] b = transform(x1, y1, z1, facing, flipY, mirrorX);

        float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        float nx = len > 0 ? dx / len : 0;
        float ny = len > 0 ? dy / len : 1;
        float nz = len > 0 ? dz / len : 0;

        Matrix4f mat = pose.pose();
        consumer.addVertex(mat, a[0], a[1], a[2]).setColor(color).setNormal(pose, nx, ny, nz).setLineWidth(width);
        consumer.addVertex(mat, b[0], b[1], b[2]).setColor(color).setNormal(pose, nx, ny, nz).setLineWidth(width);
    }


    private static float[] transform(float x, float y, float z, Direction facing, boolean flipY, boolean mirrorX) {
        if (mirrorX) x = 1.0f - x;
        if (flipY) y = 1.0f - y;
        float rx = x, rz = z;
        switch (facing) {
            case EAST -> { rx = 1.0f - z; rz = x; }
            case SOUTH -> { rx = 1.0f - x; rz = 1.0f - z; }
            case WEST -> { rx = z; rz = 1.0f - x; }
            default -> {}
        }
        return new float[]{rx, y, rz};
    }
}

