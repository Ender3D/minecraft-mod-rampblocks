package com.ndrsbox.rampblocks.client.render;

import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public final class RampMeshBuilder {

    private RampMeshBuilder() {}

    public static void emitRamp(
            QuadEmitter emitter,
            Direction facing,
            Half half,
            StairsShape shape,
            TextureAtlasSprite topSprite,
            TextureAtlasSprite bottomSprite,
            TextureAtlasSprite sideSprite,
            int tintIndex

    ) {
        facing = facing.getOpposite();
        boolean flipY = (half == Half.TOP);
        boolean mirrorX = (shape == StairsShape.INNER_RIGHT || shape == StairsShape.OUTER_RIGHT);

        Direction baseCull = flipY ? Direction.UP : Direction.DOWN;
        emitTransformedQuad(
                emitter, facing, flipY, mirrorX, bottomSprite, baseCull, -1,
                1, 0, 1,
                1, 0, 0,
                0, 0, 0,
                0, 0, 1
        );

        switch (shape) {
            case STRAIGHT -> emitStraight(emitter, facing, flipY, mirrorX, topSprite, sideSprite, tintIndex);
            case OUTER_LEFT, OUTER_RIGHT -> emitOuterCorner(emitter, facing, flipY, mirrorX, topSprite, sideSprite, tintIndex);
            case INNER_LEFT, INNER_RIGHT -> emitInnerCorner(emitter, facing, flipY, mirrorX, topSprite, sideSprite, tintIndex);
        }
    }

    public static void emitVerticalRamp(
            QuadEmitter emitter, Direction facing,
            TextureAtlasSprite topSprite, TextureAtlasSprite bottomSprite, TextureAtlasSprite sideSprite,
            int tintIndex
    ) {
        // Top triangle (Y = 1) - OK
        emitVertTri(emitter, facing, topSprite, Direction.UP, tintIndex,
                1, 1, 1,  1, 1, 0,  0, 1, 1);
        // Bottom triangle (Y = 0) - OK
        emitVertTri(emitter, facing, bottomSprite, Direction.DOWN, tintIndex,
                1, 0, 1,  0, 0, 1,  1, 0, 0);
        // East solid wall (X = 1) - Reversed winding to face +X
        emitVertQuad(emitter, facing, sideSprite, Direction.EAST, tintIndex,
                1, 1, 1,  1, 0, 1,  1, 0, 0,  1, 1, 0);
        // South solid wall (Z = 1) - Reversed winding to face +Z
        emitVertQuad(emitter, facing, sideSprite, Direction.SOUTH, tintIndex,
                0, 1, 1,  0, 0, 1,  1, 0, 1,  1, 1, 1);
        // 45-degree diagonal face - Reversed winding to face (-X, -Z)
        emitVertQuad(emitter, facing, sideSprite, Direction.NORTH, tintIndex,
                1, 1, 0,  1, 0, 0,  0, 0, 1,  0, 1, 1);
    }

    public static void emitPyramidRamp(
            QuadEmitter emitter, Half half,
            TextureAtlasSprite topSprite, TextureAtlasSprite bottomSprite, TextureAtlasSprite sideSprite,
            int tintIndex
    ) {
        boolean flipY = (half == Half.TOP);
        float baseY = flipY ? 1.0f : 0.0f;
        float tipY = flipY ? 0.0f : 1.0f;

        // Base square face
        if (!flipY) {
            emitVertQuad(emitter, Direction.NORTH, bottomSprite, Direction.DOWN, tintIndex,
                    0, baseY, 1,  0, baseY, 0,  1, baseY, 0,  1, baseY, 1);
        } else {
            emitVertQuad(emitter, Direction.NORTH, topSprite, Direction.UP, tintIndex,
                    0, baseY, 0,  0, baseY, 1,  1, baseY, 1,  1, baseY, 0);
        }

        // 4 sloped triangular sides meeting at apex (0.5, tipY, 0.5)
        emitFlippedTri(emitter, flipY, sideSprite, Direction.NORTH, tintIndex, 0, baseY, 0,  0.5f, tipY, 0.5f,  1, baseY, 0);
        emitFlippedTri(emitter, flipY, sideSprite, Direction.EAST,  tintIndex, 1, baseY, 0,  0.5f, tipY, 0.5f,  1, baseY, 1);
        emitFlippedTri(emitter, flipY, sideSprite, Direction.SOUTH, tintIndex, 1, baseY, 1,  0.5f, tipY, 0.5f,  0, baseY, 1);
        emitFlippedTri(emitter, flipY, sideSprite, Direction.WEST,  tintIndex, 0, baseY, 1,  0.5f, tipY, 0.5f,  0, baseY, 0);
    }

    public static void emitGentleRamp(
            QuadEmitter emitter, Direction facing, Half half,
            com.ndrsbox.rampblocks.block.GentleRampBlock.Part part,
            TextureAtlasSprite topSprite, TextureAtlasSprite bottomSprite, TextureAtlasSprite sideSprite,
            int tintIndex
    ) {
        Direction canonical = facing.getOpposite();
        boolean flipY = (half == Half.TOP);
        float yLow = (part == com.ndrsbox.rampblocks.block.GentleRampBlock.Part.UPPER) ? 0.5f : 0.0f;
        float yHigh = yLow + 0.5f;

        // Bottom base (Y = 0) - OK
        emitGentleQuad(emitter, canonical, flipY, bottomSprite, Direction.DOWN, tintIndex,
                0, 0, 1,  0, 0, 0,  1, 0, 0,  1, 0, 1);
        // Back wall (Z = 1) - Reversed winding to face +Z
        emitGentleQuad(emitter, canonical, flipY, sideSprite, Direction.SOUTH, tintIndex,
                0, yHigh, 1,  0, 0, 1,  1, 0, 1,  1, yHigh, 1);
        // Front lip if UPPER (Z = 0) - Reversed winding to face -Z
        if (yLow > 0.0f) {
            emitGentleQuad(emitter, canonical, flipY, sideSprite, Direction.NORTH, tintIndex,
                    1, yLow, 0,  1, 0, 0,  0, 0, 0,  0, yLow, 0);
        }
        // Sloped top surface - OK
        emitGentleQuad(emitter, canonical, flipY, topSprite, Direction.UP, tintIndex,
                0, yLow, 0,  0, yHigh, 1,  1, yHigh, 1,  1, yLow, 0);
        // Left & Right side walls - Reversed winding to face -X and +X
        if (yLow > 0.0f) {
            emitGentleQuad(emitter, canonical, flipY, sideSprite, Direction.WEST, tintIndex,
                    0, yLow, 0,  0, 0, 0,  0, 0, 1,  0, yHigh, 1);
            emitGentleQuad(emitter, canonical, flipY, sideSprite, Direction.EAST, tintIndex,
                    1, yHigh, 1,  1, 0, 1,  1, 0, 0,  1, yLow, 0);
        } else {
            emitGentleTri(emitter, canonical, flipY, sideSprite, Direction.WEST, tintIndex,
                    0, 0, 0,  0, 0, 1,  0, yHigh, 1);
            emitGentleTri(emitter, canonical, flipY, sideSprite, Direction.EAST, tintIndex,
                    1, yHigh, 1,  1, 0, 1,  1, 0, 0);
        }
    }

    private static void emitStraight(
            QuadEmitter emitter, Direction facing, boolean flipY, boolean mirrorX,
            TextureAtlasSprite topSprite, TextureAtlasSprite sideSprite, int tintIndex
    ) {
        Direction backCull = rotateHorizontal(Direction.SOUTH, facing, mirrorX);
        emitTransformedQuad(
                emitter, facing, flipY, mirrorX, sideSprite, backCull, -1,
                1, 1, 1,
                1, 0, 1,
                0, 0, 1,
                0, 1, 1
        );

        emitTransformedQuad(
                emitter, facing, flipY, mirrorX, topSprite, null, tintIndex,
                0, 1, 1,
                0, 0, 0,
                1, 0, 0,
                1, 1, 1
        );

        Direction westCull = rotateHorizontal(Direction.WEST, facing, mirrorX);
        emitTransformedTri(
                emitter, facing, flipY, mirrorX, sideSprite, westCull, -1,
                0, 1, 1,
                0, 0, 1,
                0, 0, 0
        );

        Direction eastCull = rotateHorizontal(Direction.EAST, facing, mirrorX);
        emitTransformedTri(
                emitter, facing, flipY, mirrorX, sideSprite, eastCull, -1,
                1, 1, 1,
                1, 0, 0,
                1, 0, 1
        );
    }

    public static void emitWallSpike(
            QuadEmitter emitter, Direction facing,
            TextureAtlasSprite topSprite, TextureAtlasSprite bottomSprite, TextureAtlasSprite sideSprite,
            int tintIndex
    ) {
        // Back square base (Z = 1) - OK
        emitVertQuad(emitter, facing, sideSprite, Direction.SOUTH, tintIndex,
                0, 1, 1,  0, 0, 1,  1, 0, 1,  1, 1, 1);

        // Top sloped triangle - Reversed winding to face outward
        emitVertTri(emitter, facing, topSprite, Direction.UP, tintIndex,
                1, 1, 1,  0.5f, 0.5f, 0.0f,  0, 1, 1);

        // Bottom sloped triangle - Reversed winding to face outward
        emitVertTri(emitter, facing, bottomSprite, Direction.DOWN, tintIndex,
                0, 0, 1,  0.5f, 0.5f, 0.0f,  1, 0, 1);

        // Left (West, X = 0) sloped triangle - Reversed winding to face outward
        emitVertTri(emitter, facing, sideSprite, Direction.WEST, tintIndex,
                0, 1, 1,  0.5f, 0.5f, 0.0f,  0, 0, 1);

        // Right (East, X = 1) sloped triangle - Reversed winding to face outward
        emitVertTri(emitter, facing, sideSprite, Direction.EAST, tintIndex,
                1, 0, 1,  0.5f, 0.5f, 0.0f,  1, 1, 1);
    }

    private static void emitOuterCorner(
            QuadEmitter emitter, Direction facing, boolean flipY, boolean mirrorX,
            TextureAtlasSprite topSprite, TextureAtlasSprite sideSprite, int tintIndex
    ) {
        Direction southCull = rotateHorizontal(Direction.SOUTH, facing, mirrorX);
        Direction eastCull = rotateHorizontal(Direction.EAST, facing, mirrorX);

        emitTransformedTri(
                emitter, facing, flipY, mirrorX, sideSprite, southCull, -1,
                1, 1, 1,
                1, 0, 1,
                0, 0, 1
        );

        emitTransformedTri(
                emitter, facing, flipY, mirrorX, sideSprite, eastCull, -1,
                1, 1, 1,
                1, 0, 0,
                1, 0, 1
        );

        emitTransformedTri(
                emitter, facing, flipY, mirrorX, topSprite, null, tintIndex,
                1, 1, 1,
                0, 0, 0,
                1, 0, 0
        );

        emitTransformedTri(
                emitter, facing, flipY, mirrorX, topSprite, null, tintIndex,
                1, 1, 1,
                0, 0, 1,
                0, 0, 0
        );
    }

    private static void emitInnerCorner(
            QuadEmitter emitter, Direction facing, boolean flipY, boolean mirrorX,
            TextureAtlasSprite topSprite, TextureAtlasSprite sideSprite, int tintIndex
    ) {
        Direction southCull = rotateHorizontal(Direction.SOUTH, facing, mirrorX);
        Direction eastCull = rotateHorizontal(Direction.EAST, facing, mirrorX);

        emitTransformedQuad(
                emitter, facing, flipY, mirrorX, sideSprite, southCull, -1,
                1, 1, 1,
                1, 0, 1,
                0, 0, 1,
                0, 1, 1
        );

        emitTransformedQuad(
                emitter, facing, flipY, mirrorX, sideSprite, eastCull, -1,
                1, 1, 0,
                1, 0, 0,
                1, 0, 1,
                1, 1, 1
        );
        // Valley triangle 1 (swapped v1 <-> v2 so it faces UP/into the valley)
        emitTransformedTri(
                emitter, facing, flipY, mirrorX, topSprite, null, tintIndex,
                1, 1, 1,
                0, 0, 0,
                1, 1, 0
        );
        // Valley triangle 2 (unchanged - already visible in SS2!)
        emitTransformedTri(
                emitter, facing, flipY, mirrorX, topSprite, null, tintIndex,
                0, 1, 1,
                0, 0, 0,
                1, 1, 1
        );
        // West triangular side wall (X = 0) - closes the side where a straight ramp connects!
        emitTransformedTri(
                emitter, facing, flipY, mirrorX, sideSprite, null, -1,
                0, 1, 1,
                0, 0, 1,
                0, 0, 0
        );

        // North triangular side wall (Z = 0) - closes the other side where a straight ramp connects!
        emitTransformedTri(
                emitter, facing, flipY, mirrorX, sideSprite, null, -1,
                1, 1, 0,
                0, 0, 0,
                1, 0, 0
        );
    }
    private static void emitTransformedTri(
            QuadEmitter emitter, Direction facing, boolean flipY, boolean mirrorX,
            TextureAtlasSprite sprite, @Nullable Direction cullFace, int tintIndex,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2
    ) {
        emitTransformedQuad(
                emitter, facing, flipY, mirrorX, sprite, cullFace, tintIndex,
                x0, y0, z0,
                x1, y1, z1,
                x2, y2, z2,
                x2, y2, z2
        );
    }

    private static void emitTransformedQuad(
            QuadEmitter emitter, Direction facing, boolean flipY, boolean mirrorX,
            TextureAtlasSprite sprite, @Nullable Direction cullFace, int tintIndex,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3
    ) {
        Vector3f[] v = new Vector3f[] {
                transform(x0, y0, z0, facing, flipY, mirrorX),
                transform(x1, y1, z1, facing, flipY, mirrorX),
                transform(x2, y2, z2, facing, flipY, mirrorX),
                transform(x3, y3, z3, facing, flipY, mirrorX)
        };

        boolean reverseWinding = !(flipY ^ mirrorX);
        if (reverseWinding) {
            emitter.pos(0, v[3]).pos(1, v[2]).pos(2, v[1]).pos(3, v[0]);
        } else {
            emitter.pos(0, v[0]).pos(1, v[1]).pos(2, v[2]).pos(3, v[3]);
        }

        emitter.cullFace(cullFace);
        emitter.tintIndex(tintIndex);
        // Map normalized (x, y, z) positions directly to [0..1] sprite UVs
        for (int i = 0; i < 4; i++) {
            Vector3f vert = reverseWinding ? v[3 - i] : v[i];
            // Use X/Z for horizontal/sloped faces, or X/Y for vertical walls
            float uNorm = (cullFace == Direction.EAST || cullFace == Direction.WEST) ? vert.z : vert.x;
            float vNorm = (cullFace == null || cullFace == Direction.UP || cullFace == Direction.DOWN) ? vert.z : (1.0f - vert.y);
            emitter.uv(i, sprite.getU(uNorm), sprite.getV(vNorm));
        }
        emitter.color(-1, -1, -1, -1);
        emitter.emit();
    }

    private static Vector3f transform(float x, float y, float z, Direction facing, boolean flipY, boolean mirrorX) {
        if (mirrorX) {
            x = 1.0f - x;
        }
        if (flipY) {
            y = 1.0f - y;
        }

        float rx = x;
        float rz = z;
        switch (facing) {
            case EAST -> {
                rx = 1.0f - z;
                rz = x;
            }
            case SOUTH -> {
                rx = 1.0f - x;
                rz = 1.0f - z;
            }
            case WEST -> {
                rx = z;
                rz = 1.0f - x;
            }
            default -> {}
        }
        return new Vector3f(rx, y, rz);
    }

    private static Direction rotateHorizontal(Direction dir, Direction facing, boolean mirrorX) {
        Direction d = dir;
        if (mirrorX && (d == Direction.EAST || d == Direction.WEST)) {
            d = d.getOpposite();
        }
        return switch (facing) {
            case EAST -> d.getClockWise();
            case SOUTH -> d.getOpposite();
            case WEST -> d.getCounterClockWise();
            default -> d;
        };
    }

    private static void emitVertQuad(
            QuadEmitter e, Direction dir, TextureAtlasSprite sprite, Direction cull, int tint,
            float x0, float y0, float z0, float x1, float y1, float z1,
            float x2, float y2, float z2, float x3, float y3, float z3
    ) {
        emitGentleQuad(e, dir, false, sprite, cull, tint, x0, y0, z0, x1, y1, z1, x2, y2, z2, x3, y3, z3);
    }

    private static void emitVertTri(
            QuadEmitter e, Direction dir, TextureAtlasSprite sprite, Direction cull, int tint,
            float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2
    ) {
        emitGentleTri(e, dir, false, sprite, cull, tint, x0, y0, z0, x1, y1, z1, x2, y2, z2);
    }

    private static void emitFlippedTri(
            QuadEmitter e, boolean flipY, TextureAtlasSprite sprite, Direction cull, int tint,
            float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2
    ) {
        if (flipY) {
            emitGentleTri(e, Direction.NORTH, false, sprite, cull, tint, x2, y2, z2, x1, y1, z1, x0, y0, z0);
        } else {
            emitGentleTri(e, Direction.NORTH, false, sprite, cull, tint, x0, y0, z0, x1, y1, z1, x2, y2, z2);
        }
    }

    private static void emitGentleQuad(
            QuadEmitter e, Direction dir, boolean flipY, TextureAtlasSprite sprite, Direction cull, int tint,
            float x0, float y0, float z0, float x1, float y1, float z1,
            float x2, float y2, float z2, float x3, float y3, float z3
    ) {
        float[] p0 = rotPt(x0, y0, z0, dir, flipY);
        float[] p1 = rotPt(x1, y1, z1, dir, flipY);
        float[] p2 = rotPt(x2, y2, z2, dir, flipY);
        float[] p3 = rotPt(x3, y3, z3, dir, flipY);
        if (flipY) {
            float[] t0 = p0; p0 = p3; p3 = t0;
            float[] t1 = p1; p1 = p2; p2 = t1;
        }
        float[] n = computeNormal(p0, p1, p2);
        Direction shadedFace = Direction.getApproximateNearest(n[0], n[1], n[2]);

        e.pos(0, p0[0], p0[1], p0[2]).uv(0, sprite.getU0(), sprite.getV0()).normal(0, n[0], n[1], n[2]);
        e.pos(1, p1[0], p1[1], p1[2]).uv(1, sprite.getU0(), sprite.getV1()).normal(1, n[0], n[1], n[2]);
        e.pos(2, p2[0], p2[1], p2[2]).uv(2, sprite.getU1(), sprite.getV1()).normal(2, n[0], n[1], n[2]);
        e.pos(3, p3[0], p3[1], p3[2]).uv(3, sprite.getU1(), sprite.getV0()).normal(3, n[0], n[1], n[2]);
        e.nominalFace(shadedFace).color(-1, -1, -1, -1).tintIndex(tint).emit();
    }

    private static void emitGentleTri(
            QuadEmitter e, Direction dir, boolean flipY, TextureAtlasSprite sprite, Direction cull, int tint,
            float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2
    ) {
        float[] p0 = rotPt(x0, y0, z0, dir, flipY);
        float[] p1 = rotPt(x1, y1, z1, dir, flipY);
        float[] p2 = rotPt(x2, y2, z2, dir, flipY);
        if (flipY) {
            float[] t = p0; p0 = p2; p2 = t;
        }
        float[] n = computeNormal(p0, p1, p2);
        Direction shadedFace = Direction.getApproximateNearest(n[0], n[1], n[2]);

        e.pos(0, p0[0], p0[1], p0[2]).uv(0, sprite.getU0(), sprite.getV0()).normal(0, n[0], n[1], n[2]);
        e.pos(1, p1[0], p1[1], p1[2]).uv(1, sprite.getU0(), sprite.getV1()).normal(1, n[0], n[1], n[2]);
        e.pos(2, p2[0], p2[1], p2[2]).uv(2, sprite.getU1(), sprite.getV1()).normal(2, n[0], n[1], n[2]);
        e.pos(3, p2[0], p2[1], p2[2]).uv(3, sprite.getU1(), sprite.getV1()).normal(3, n[0], n[1], n[2]);
        e.nominalFace(shadedFace).color(-1, -1, -1, -1).tintIndex(tint).emit();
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

    private static float[] rotPt(float x, float y, float z, Direction dir, boolean flipY) {
        if (flipY) y = 1.0f - y;
        return switch (dir) {
            case EAST -> new float[]{1.0f - z, y, x};
            case SOUTH -> new float[]{1.0f - x, y, 1.0f - z};
            case WEST -> new float[]{z, y, 1.0f - x};
            default -> new float[]{x, y, z};
        };
    }

}
