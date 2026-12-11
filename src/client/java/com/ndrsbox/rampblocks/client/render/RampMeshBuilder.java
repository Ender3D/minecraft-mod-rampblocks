package com.ndrsbox.rampblocks.client.render;

import com.ndrsbox.rampblocks.block.GentleRampBlock;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;

public final class RampMeshBuilder {

    private RampMeshBuilder() {}

    public static void emitRamp(
            QuadEmitter emitter, Direction facing, Half half, StairsShape shape,
            TextureAtlasSprite topSprite, TextureAtlasSprite bottomSprite, TextureAtlasSprite sideSprite,
            int tintIndex
    ) {
        Direction canonical = facing.getOpposite();
        boolean flipY = (half == Half.TOP);
        boolean mirrorX = (shape == StairsShape.INNER_RIGHT || shape == StairsShape.OUTER_RIGHT);

        // Full bottom base (Y = 0 before flipY)
        emitQuad(emitter, canonical, flipY, mirrorX, bottomSprite, Direction.DOWN, tintIndex, false,
                0, 0, 1,  0, 0, 0,  1, 0, 0,  1, 0, 1);

        switch (shape) {
            case STRAIGHT -> {
                // Back wall (Z = 1)
                emitQuad(emitter, canonical, flipY, mirrorX, sideSprite, Direction.SOUTH, tintIndex, true,
                        0, 1, 1,  0, 0, 1,  1, 0, 1,  1, 1, 1);
                // Sloped top surface
                emitQuad(emitter, canonical, flipY, mirrorX, topSprite, Direction.UP, tintIndex, false,
                        0, 0, 0,  0, 1, 1,  1, 1, 1,  1, 0, 0);
                // West & East triangular side walls
                emitTri(emitter, canonical, flipY, mirrorX, sideSprite, Direction.WEST, tintIndex, true,
                        0, 0, 0,  0, 0, 1,  0, 1, 1);
                emitTri(emitter, canonical, flipY, mirrorX, sideSprite, Direction.EAST, tintIndex, true,
                        1, 1, 1,  1, 0, 1,  1, 0, 0);
            }
            case OUTER_LEFT, OUTER_RIGHT -> {
                // Back wall (Z = 1) & East wall (X = 1)
                emitTri(emitter, canonical, flipY, mirrorX, sideSprite, Direction.SOUTH, tintIndex, true,
                        0, 0, 1,  1, 0, 1,  1, 1, 1);
                emitTri(emitter, canonical, flipY, mirrorX, sideSprite, Direction.EAST, tintIndex, true,
                        1, 1, 1,  1, 0, 1,  1, 0, 0);
                // Two sloped outer-corner triangles
                emitTri(emitter, canonical, flipY, mirrorX, topSprite, Direction.UP, tintIndex, false,
                        0, 0, 0,  0, 0, 1,  1, 1, 1);
                emitTri(emitter, canonical, flipY, mirrorX, topSprite, Direction.UP, tintIndex, false,
                        0, 0, 0,  1, 1, 1,  1, 0, 0);
            }
            case INNER_LEFT, INNER_RIGHT -> {
                // Full Back wall (Z = 1) & full East wall (X = 1)
                emitQuad(emitter, canonical, flipY, mirrorX, sideSprite, Direction.SOUTH, tintIndex, true,
                        0, 1, 1,  0, 0, 1,  1, 0, 1,  1, 1, 1);
                emitQuad(emitter, canonical, flipY, mirrorX, sideSprite, Direction.EAST, tintIndex, true,
                        1, 1, 1,  1, 0, 1,  1, 0, 0,  1, 1, 0);
                // West & North side triangles
                emitTri(emitter, canonical, flipY, mirrorX, sideSprite, Direction.WEST, tintIndex, true,
                        0, 0, 0,  0, 0, 1,  0, 1, 1);
                emitTri(emitter, canonical, flipY, mirrorX, sideSprite, Direction.NORTH, tintIndex, true,
                        1, 1, 0,  1, 0, 0,  0, 0, 0);
                // Two sloped inner-valley triangles
                emitTri(emitter, canonical, flipY, mirrorX, topSprite, Direction.UP, tintIndex, false,
                        0, 0, 0,  0, 1, 1,  1, 1, 1);
                emitTri(emitter, canonical, flipY, mirrorX, topSprite, Direction.UP, tintIndex, false,
                        0, 0, 0,  1, 1, 1,  1, 1, 0);
            }
        }
    }

    public static void emitVerticalRamp(
            QuadEmitter emitter, Direction facing,
            TextureAtlasSprite topSprite, TextureAtlasSprite bottomSprite, TextureAtlasSprite sideSprite,
            int tintIndex
    ) {
        emitTri(emitter, facing, false, false, topSprite, Direction.UP, tintIndex, false,
                1, 1, 1,  1, 1, 0,  0, 1, 1);
        emitTri(emitter, facing, false, false, bottomSprite, Direction.DOWN, tintIndex, false,
                1, 0, 1,  0, 0, 1,  1, 0, 0);
        emitQuad(emitter, facing, false, false, sideSprite, Direction.EAST, tintIndex, true,
                1, 1, 1,  1, 0, 1,  1, 0, 0,  1, 1, 0);
        emitQuad(emitter, facing, false, false, sideSprite, Direction.SOUTH, tintIndex, true,
                0, 1, 1,  0, 0, 1,  1, 0, 1,  1, 1, 1);
        emitQuad(emitter, facing, false, false, sideSprite, Direction.NORTH, tintIndex, false,
                1, 1, 0,  1, 0, 0,  0, 0, 1,  0, 1, 1);
    }

    public static void emitPyramidRamp(
            QuadEmitter emitter, Half half,
            TextureAtlasSprite topSprite, TextureAtlasSprite bottomSprite, TextureAtlasSprite sideSprite,
            int tintIndex
    ) {
        boolean flipY = (half == Half.TOP);
        if (!flipY) {
            emitQuad(emitter, Direction.NORTH, false, false, bottomSprite, Direction.DOWN, tintIndex, false,
                    0, 0, 1,  0, 0, 0,  1, 0, 0,  1, 0, 1);
        } else {
            emitQuad(emitter, Direction.NORTH, false, false, topSprite, Direction.UP, tintIndex, false,
                    0, 1, 0,  0, 1, 1,  1, 1, 1,  1, 1, 0);
        }

        emitTri(emitter, Direction.NORTH, flipY, false, sideSprite, Direction.NORTH, tintIndex, true, 0, 0, 0,  0.5f, 1, 0.5f,  1, 0, 0);
        emitTri(emitter, Direction.NORTH, flipY, false, sideSprite, Direction.EAST,  tintIndex, true, 1, 0, 0,  0.5f, 1, 0.5f,  1, 0, 1);
        emitTri(emitter, Direction.NORTH, flipY, false, sideSprite, Direction.SOUTH, tintIndex, true, 1, 0, 1,  0.5f, 1, 0.5f,  0, 0, 1);
        emitTri(emitter, Direction.NORTH, flipY, false, sideSprite, Direction.WEST,  tintIndex, true, 0, 0, 1,  0.5f, 1, 0.5f,  0, 0, 0);
    }

    public static void emitRidgeRamp(
            QuadEmitter emitter, Direction facing, Half half,
            TextureAtlasSprite topSprite, TextureAtlasSprite bottomSprite, TextureAtlasSprite sideSprite,
            int tintIndex
    ) {
        boolean flipY = (half == Half.TOP);
        // Canonical Z-axis ridge: flat ends at Z = 0 (North) and Z = 1 (South), sloped sides facing West and East
        Direction dir = (facing.getAxis() == Direction.Axis.X) ? Direction.EAST : Direction.NORTH;

        // Full base (bottom when BOTTOM, top when TOP)
        emitQuad(emitter, dir, flipY, false, flipY ? topSprite : bottomSprite, Direction.DOWN, tintIndex, false,
                0, 0, 1,  0, 0, 0,  1, 0, 0,  1, 0, 1);

        // Front (Z = 0) and Back (Z = 1) flat triangular gable ends with planar UVs
        emitTri(emitter, dir, flipY, false, sideSprite, Direction.NORTH, tintIndex, true,
                0, 0, 0,  0.5f, 1, 0,  1, 0, 0);
        emitTri(emitter, dir, flipY, false, sideSprite, Direction.SOUTH, tintIndex, true,
                1, 0, 1,  0.5f, 1, 1,  0, 0, 1);

        // Left (West, X = 0 -> 0.5) and Right (East, X = 1 -> 0.5) sloped roof faces
        emitQuad(emitter, dir, flipY, false, topSprite, Direction.UP, tintIndex, false,
                0, 0, 1,  0.5f, 1, 1,  0.5f, 1, 0,  0, 0, 0);
        emitQuad(emitter, dir, flipY, false, topSprite, Direction.UP, tintIndex, false,
                1, 0, 0,  0.5f, 1, 0,  0.5f, 1, 1,  1, 0, 1);
    }

    public static void emitGentleRamp(
            QuadEmitter emitter, Direction facing, Half half, GentleRampBlock.Part part, StairsShape shape,
            TextureAtlasSprite topSprite, TextureAtlasSprite bottomSprite, TextureAtlasSprite sideSprite,
            int tintIndex
    ) {
        Direction canonical = facing.getOpposite();
        boolean flipY = (half == Half.TOP);
        boolean mirrorX = (shape == StairsShape.INNER_RIGHT || shape == StairsShape.OUTER_RIGHT);
        float yLow = (part == GentleRampBlock.Part.UPPER) ? 0.5f : 0.0f;
        float yHigh = yLow + 0.5f;

        // Bottom base (Y = 0)
        emitQuad(emitter, canonical, flipY, mirrorX, bottomSprite, Direction.DOWN, tintIndex, false,
                0, 0, 1,  0, 0, 0,  1, 0, 0,  1, 0, 1);

        switch (shape) {
            case STRAIGHT -> {
                emitQuad(emitter, canonical, flipY, mirrorX, sideSprite, Direction.SOUTH, tintIndex, true,
                        0, yHigh, 1,  0, 0, 1,  1, 0, 1,  1, yHigh, 1);
                if (yLow > 0.0f) {
                    emitQuad(emitter, canonical, flipY, mirrorX, sideSprite, Direction.NORTH, tintIndex, true,
                            1, yLow, 0,  1, 0, 0,  0, 0, 0,  0, yLow, 0);
                }
                emitQuad(emitter, canonical, flipY, mirrorX, topSprite, Direction.UP, tintIndex, false,
                        0, yLow, 0,  0, yHigh, 1,  1, yHigh, 1,  1, yLow, 0);

                if (yLow > 0.0f) {
                    emitQuad(emitter, canonical, flipY, mirrorX, sideSprite, Direction.WEST, tintIndex, true,
                            0, yLow, 0,  0, 0, 0,  0, 0, 1,  0, yHigh, 1);
                    emitQuad(emitter, canonical, flipY, mirrorX, sideSprite, Direction.EAST, tintIndex, true,
                            1, yHigh, 1,  1, 0, 1,  1, 0, 0,  1, yLow, 0);
                } else {
                    emitTri(emitter, canonical, flipY, mirrorX, sideSprite, Direction.WEST, tintIndex, true,
                            0, 0, 0,  0, 0, 1,  0, yHigh, 1);
                    emitTri(emitter, canonical, flipY, mirrorX, sideSprite, Direction.EAST, tintIndex, true,
                            1, yHigh, 1,  1, 0, 1,  1, 0, 0);
                }
            }
            case OUTER_LEFT, OUTER_RIGHT -> {
                // Exposed front walls if UPPER (Z = 0 and X = 0)
                if (yLow > 0.0f) {
                    emitQuad(emitter, canonical, flipY, mirrorX, sideSprite, Direction.NORTH, tintIndex, true,
                            1, yLow, 0,  1, 0, 0,  0, 0, 0,  0, yLow, 0);
                    emitQuad(emitter, canonical, flipY, mirrorX, sideSprite, Direction.WEST, tintIndex, true,
                            0, yLow, 0,  0, 0, 0,  0, 0, 1,  0, yLow, 1);
                    // Back (Z = 1) and East (X = 1) trapezoids
                    emitQuad(emitter, canonical, flipY, mirrorX, sideSprite, Direction.SOUTH, tintIndex, true,
                            0, yLow, 1,  0, 0, 1,  1, 0, 1,  1, yHigh, 1);
                    emitQuad(emitter, canonical, flipY, mirrorX, sideSprite, Direction.EAST, tintIndex, true,
                            1, yHigh, 1,  1, 0, 1,  1, 0, 0,  1, yLow, 0);
                } else {
                    // Back (Z = 1) and East (X = 1) triangles
                    emitTri(emitter, canonical, flipY, mirrorX, sideSprite, Direction.SOUTH, tintIndex, true,
                            0, 0, 1,  1, 0, 1,  1, yHigh, 1);
                    emitTri(emitter, canonical, flipY, mirrorX, sideSprite, Direction.EAST, tintIndex, true,
                            1, yHigh, 1,  1, 0, 1,  1, 0, 0);
                }
                // Two sloped outer-corner triangles meeting at peak (1, yHigh, 1)
                emitTri(emitter, canonical, flipY, mirrorX, topSprite, Direction.UP, tintIndex, false,
                        0, yLow, 0,  0, yLow, 1,  1, yHigh, 1);
                emitTri(emitter, canonical, flipY, mirrorX, topSprite, Direction.UP, tintIndex, false,
                        0, yLow, 0,  1, yHigh, 1,  1, yLow, 0);
            }
            case INNER_LEFT, INNER_RIGHT -> {
                // Full back wall (Z = 1) and full east wall (X = 1) up to yHigh
                emitQuad(emitter, canonical, flipY, mirrorX, sideSprite, Direction.SOUTH, tintIndex, true,
                        0, yHigh, 1,  0, 0, 1,  1, 0, 1,  1, yHigh, 1);
                emitQuad(emitter, canonical, flipY, mirrorX, sideSprite, Direction.EAST, tintIndex, true,
                        1, yHigh, 1,  1, 0, 1,  1, 0, 0,  1, yHigh, 0);
                // West (X = 0) and North (Z = 0) side walls
                if (yLow > 0.0f) {
                    emitQuad(emitter, canonical, flipY, mirrorX, sideSprite, Direction.WEST, tintIndex, true,
                            0, yLow, 0,  0, 0, 0,  0, 0, 1,  0, yHigh, 1);
                    emitQuad(emitter, canonical, flipY, mirrorX, sideSprite, Direction.NORTH, tintIndex, true,
                            1, yHigh, 0,  1, 0, 0,  0, 0, 0,  0, yLow, 0);
                } else {
                    emitTri(emitter, canonical, flipY, mirrorX, sideSprite, Direction.WEST, tintIndex, true,
                            0, 0, 0,  0, 0, 1,  0, yHigh, 1);
                    emitTri(emitter, canonical, flipY, mirrorX, sideSprite, Direction.NORTH, tintIndex, true,
                            1, yHigh, 0,  1, 0, 0,  0, 0, 0);
                }
                // Two sloped inner-valley triangles meeting at low point (0, yLow, 0)
                emitTri(emitter, canonical, flipY, mirrorX, topSprite, Direction.UP, tintIndex, false,
                        0, yLow, 0,  0, yHigh, 1,  1, yHigh, 1);
                emitTri(emitter, canonical, flipY, mirrorX, topSprite, Direction.UP, tintIndex, false,
                        0, yLow, 0,  1, yHigh, 1,  1, yHigh, 0);
            }
        }
    }

    public static void emitWallSpike(
            QuadEmitter emitter, Direction facing,
            TextureAtlasSprite topSprite, TextureAtlasSprite bottomSprite, TextureAtlasSprite sideSprite,
            int tintIndex
    ) {
        emitQuad(emitter, facing, false, false, sideSprite, Direction.SOUTH, tintIndex, true,
                0, 1, 1,  0, 0, 1,  1, 0, 1,  1, 1, 1);
        emitTri(emitter, facing, false, false, topSprite, Direction.UP, tintIndex, false,
                1, 1, 1,  0.5f, 0.5f, 0.0f,  0, 1, 1);
        emitTri(emitter, facing, false, false, bottomSprite, Direction.DOWN, tintIndex, false,
                0, 0, 1,  0.5f, 0.5f, 0.0f,  1, 0, 1);
        emitTri(emitter, facing, false, false, sideSprite, Direction.WEST, tintIndex, true,
                0, 1, 1,  0.5f, 0.5f, 0.0f,  0, 0, 1);
        emitTri(emitter, facing, false, false, sideSprite, Direction.EAST, tintIndex, true,
                1, 0, 1,  0.5f, 0.5f, 0.0f,  1, 1, 1);
    }

    public static void emitHalfVerticalRamp(
            QuadEmitter emitter, Direction facing, boolean mirrored,
            TextureAtlasSprite topSprite, TextureAtlasSprite bottomSprite, TextureAtlasSprite sideSprite,
            int tintIndex
    ) {
        if (!mirrored) {
            // Triangle: (1, 1), (1, 0), (0.5, 0.5)
            emitTri(emitter, facing, false, false, topSprite, Direction.UP, tintIndex, false,
                    1, 1, 1,  1, 1, 0,  0.5f, 1, 0.5f);
            emitTri(emitter, facing, false, false, bottomSprite, Direction.DOWN, tintIndex, false,
                    1, 0, 1,  0.5f, 0, 0.5f,  1, 0, 0);
            // Full East wall (X = 1, Z: 0..1)
            emitQuad(emitter, facing, false, false, sideSprite, Direction.EAST, tintIndex, true,
                    1, 1, 1,  1, 0, 1,  1, 0, 0,  1, 1, 0);
            // Perpendicular cut from (0.5, y, 0.5) to (1, y, 1)
            emitQuad(emitter, facing, false, false, sideSprite, Direction.SOUTH, tintIndex, false,
                    0.5f, 1, 0.5f,  0.5f, 0, 0.5f,  1, 0, 1,  1, 1, 1);
            // 45-degree diagonal from (1, y, 0) to (0.5, y, 0.5)
            emitQuad(emitter, facing, false, false, sideSprite, Direction.NORTH, tintIndex, false,
                    1, 1, 0,  1, 0, 0,  0.5f, 0, 0.5f,  0.5f, 1, 0.5f);
        } else {
            // Triangle: (1, 1), (0.5, 0.5), (0, 1)
            emitTri(emitter, facing, false, false, topSprite, Direction.UP, tintIndex, false,
                    1, 1, 1,  0.5f, 1, 0.5f,  0, 1, 1);
            emitTri(emitter, facing, false, false, bottomSprite, Direction.DOWN, tintIndex, false,
                    1, 0, 1,  0, 0, 1,  0.5f, 0, 0.5f);
            // Full South wall (Z = 1, X: 0..1)
            emitQuad(emitter, facing, false, false, sideSprite, Direction.SOUTH, tintIndex, true,
                    0, 1, 1,  0, 0, 1,  1, 0, 1,  1, 1, 1);
            // Perpendicular cut from (1, y, 1) to (0.5, y, 0.5)
            emitQuad(emitter, facing, false, false, sideSprite, Direction.EAST, tintIndex, false,
                    1, 1, 1,  1, 0, 1,  0.5f, 0, 0.5f,  0.5f, 1, 0.5f);
            // 45-degree diagonal from (0.5, y, 0.5) to (0, y, 1)
            emitQuad(emitter, facing, false, false, sideSprite, Direction.WEST, tintIndex, false,
                    0.5f, 1, 0.5f,  0.5f, 0, 0.5f,  0, 0, 1,  0, 1, 1);
        }
    }

    public static void emitQuarterRamp(
            QuadEmitter emitter, Direction facing, Half half, boolean mirrored,
            TextureAtlasSprite topSprite, TextureAtlasSprite bottomSprite, TextureAtlasSprite sideSprite,
            int tintIndex
    ) {
        Direction canonical = facing.getOpposite();
        boolean flipY = (half == Half.TOP);
        float z0 = mirrored ? 0.0f : 0.5f;
        float z1 = mirrored ? 0.5f : 1.0f;

        // 0.5-deep bottom base
        emitQuad(emitter, canonical, flipY, false, bottomSprite, Direction.DOWN, tintIndex, false,
                0, 0, z1,  0, 0, z0,  1, 0, z0,  1, 0, z1);
        // 0.5-tall back wall (at z1)
        emitQuad(emitter, canonical, flipY, false, sideSprite, Direction.SOUTH, tintIndex, true,
                0, 0.5f, z1,  0, 0, z1,  1, 0, z1,  1, 0.5f, z1);
        // 45-degree sloped face (from z0, y=0 to z1, y=0.5)
        emitQuad(emitter, canonical, flipY, false, topSprite, Direction.UP, tintIndex, false,
                0, 0, z0,  0, 0.5f, z1,  1, 0.5f, z1,  1, 0, z0);
        // West & East 0.5 x 0.5 side triangles
        emitTri(emitter, canonical, flipY, false, sideSprite, Direction.WEST, tintIndex, true,
                0, 0, z0,  0, 0, z1,  0, 0.5f, z1);
        emitTri(emitter, canonical, flipY, false, sideSprite, Direction.EAST, tintIndex, true,
                1, 0.5f, z1,  1, 0, z1,  1, 0, z0);
    }

    private static void emitQuad(
            QuadEmitter e, Direction dir, boolean flipY, boolean mirrorX,
            TextureAtlasSprite sprite, Direction cull, int tint, boolean planarSideUV,
            float x0, float y0, float z0, float x1, float y1, float z1,
            float x2, float y2, float z2, float x3, float y3, float z3
    ) {
        float[][] raw = {{x0, y0, z0}, {x1, y1, z1}, {x2, y2, z2}, {x3, y3, z3}};
        float[][] pts = {
                transform(x0, y0, z0, dir, flipY, mirrorX),
                transform(x1, y1, z1, dir, flipY, mirrorX),
                transform(x2, y2, z2, dir, flipY, mirrorX),
                transform(x3, y3, z3, dir, flipY, mirrorX)
        };
        if (flipY ^ mirrorX) {
            float[] tp = pts[0]; pts[0] = pts[3]; pts[3] = tp;
            tp = pts[1]; pts[1] = pts[2]; pts[2] = tp;
            float[] tr = raw[0]; raw[0] = raw[3]; raw[3] = tr;
            tr = raw[1]; raw[1] = raw[2]; raw[2] = tr;
        }
        float[] n = computeNormal(pts[0], pts[1], pts[2]);
        Direction shadedFace = Direction.getApproximateNearest(n[0], n[1], n[2]);

        float[] defU = {0, 0, 1, 1};
        float[] defV = {0, 1, 1, 0};
        for (int i = 0; i < 4; i++) {
            putVertex(e, i, pts[i], raw[i], cull, flipY, planarSideUV, defU[i], defV[i], sprite, n);
        }
        e.nominalFace(shadedFace).color(-1, -1, -1, -1).tintIndex(tint).emit();
        Direction worldCull = isFullSquare(pts) ? transformDirection(cull, dir, flipY, mirrorX) : null;
        e.cullFace(worldCull).nominalFace(shadedFace).color(-1, -1, -1, -1).tintIndex(tint).emit();

    }

    private static void emitTri(
            QuadEmitter e, Direction dir, boolean flipY, boolean mirrorX,
            TextureAtlasSprite sprite, Direction cull, int tint, boolean planarSideUV,
            float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2
    ) {
        float[][] raw = {{x0, y0, z0}, {x1, y1, z1}, {x2, y2, z2}};
        float[][] pts = {
                transform(x0, y0, z0, dir, flipY, mirrorX),
                transform(x1, y1, z1, dir, flipY, mirrorX),
                transform(x2, y2, z2, dir, flipY, mirrorX)
        };
        if (flipY ^ mirrorX) {
            float[] tp = pts[0]; pts[0] = pts[2]; pts[2] = tp;
            float[] tr = raw[0]; raw[0] = raw[2]; raw[2] = tr;
        }
        float[] n = computeNormal(pts[0], pts[1], pts[2]);
        Direction shadedFace = Direction.getApproximateNearest(n[0], n[1], n[2]);

        float[] defU = {0, 0, 1};
        float[] defV = {0, 1, 1};
        for (int i = 0; i < 3; i++) {
            putVertex(e, i, pts[i], raw[i], cull, flipY, planarSideUV, defU[i], defV[i], sprite, n);
        }
        putVertex(e, 3, pts[2], raw[2], cull, flipY, planarSideUV, defU[2], defV[2], sprite, n);
        e.nominalFace(shadedFace).color(-1, -1, -1, -1).tintIndex(tint).emit();
    }

    private static void putVertex(
            QuadEmitter e, int idx, float[] pos, float[] raw, Direction cull,
            boolean flipY, boolean planarSideUV, float defU, float defV,
            TextureAtlasSprite sprite, float[] n
    ) {
        float uFrac = defU;
        float vFrac = defV;
        if (planarSideUV) {
            uFrac = switch (cull) {
                case WEST -> raw[2];
                case EAST -> 1.0f - raw[2];
                case NORTH -> 1.0f - raw[0];
                default -> raw[0];
            };
            vFrac = flipY ? raw[1] : (1.0f - raw[1]);
        }
        e.pos(idx, pos[0], pos[1], pos[2])
                .uv(idx, sprite.getU(uFrac), sprite.getV(vFrac))
                .normal(idx, n[0], n[1], n[2]);
    }

    private static float[] transform(float x, float y, float z, Direction dir, boolean flipY, boolean mirrorX) {
        if (mirrorX) x = 1.0f - x;
        if (flipY) y = 1.0f - y;
        return switch (dir) {
            case EAST -> new float[]{1.0f - z, y, x};
            case SOUTH -> new float[]{1.0f - x, y, 1.0f - z};
            case WEST -> new float[]{z, y, 1.0f - x};
            default -> new float[]{x, y, z};
        };
    }

    private static Direction transformDirection(Direction cull, Direction dir, boolean flipY, boolean mirrorX) {
        if (cull == null) return null;
        if (flipY && cull.getAxis() == Direction.Axis.Y) {
            cull = cull.getOpposite();
        }
        if (mirrorX && cull.getAxis() == Direction.Axis.X) {
            cull = cull.getOpposite();
        }
        return switch (dir) {
            case EAST -> cull.getAxis().isHorizontal() ? cull.getClockWise() : cull;
            case SOUTH -> cull.getAxis().isHorizontal() ? cull.getOpposite() : cull;
            case WEST -> cull.getAxis().isHorizontal() ? cull.getCounterClockWise() : cull;
            default -> cull;
        };
    }

    private static float[] computeNormal(float[] p0, float[] p1, float[] p2) {
        float ux = p1[0] - p0[0], uy = p1[1] - p0[1], uz = p1[2] - p0[2];
        float vx = p2[0] - p0[0], vy = p2[1] - p0[1], vz = p2[2] - p0[2];
        float nx = uy * vz - uz * vy;
        float ny = uz * vx - ux * vz;
        float nz = ux * vy - uy * vx;
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        return len > 0.0001f ? new float[]{nx / len, ny / len, nz / len} : new float[]{0f, 1f, 0f};
    }

    private static boolean isFullSquare(float[][] pts) {
        float minX = 1, maxX = 0, minY = 1, maxY = 0, minZ = 1, maxZ = 0;
        for (float[] p : pts) {
            if (p[0] < minX) minX = p[0];
            if (p[0] > maxX) maxX = p[0];
            if (p[1] < minY) minY = p[1];
            if (p[1] > maxY) maxY = p[1];
            if (p[2] < minZ) minZ = p[2];
            if (p[2] > maxZ) maxZ = p[2];
        }
        boolean fullX = (maxX - minX) > 0.999f;
        boolean fullY = (maxY - minY) > 0.999f;
        boolean fullZ = (maxZ - minZ) > 0.999f;
        // True only when two axes span 0.0 -> 1.0 and the third axis is flat on the block boundary (0.0 or 1.0)
        return (fullX && fullY && (minZ < 0.001f || maxZ > 0.999f))
                || (fullX && fullZ && (minY < 0.001f || maxY > 0.999f))
                || (fullY && fullZ && (minX < 0.001f || maxX > 0.999f));
    }

}
