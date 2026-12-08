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
}
