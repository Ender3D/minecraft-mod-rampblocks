package com.ndrsbox.rampblocks.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ndrsbox.rampblocks.block.GentleRampBlock;
import com.ndrsbox.rampblocks.block.PyramidRampBlock;
import com.ndrsbox.rampblocks.block.RampBlock;
import com.ndrsbox.rampblocks.block.VerticalRampBlock;
import com.ndrsbox.rampblocks.client.render.RampOutlineRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {

    @Inject(method = "submitHitOutline", at = @At("HEAD"), cancellable = true)
    private void rampblocks$submitSmoothOutline(
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            RenderType renderType,
            BlockOutlineRenderState state,
            int color,
            float width,
            boolean afterTerrain,
            CallbackInfo ci
    ) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;

        BlockState blockState = level.getBlockState(state.pos());
        Block b = blockState.getBlock();
        if (b instanceof RampBlock
                || b instanceof VerticalRampBlock
                || b instanceof PyramidRampBlock
                || b instanceof GentleRampBlock
                || b instanceof com.ndrsbox.rampblocks.block.WallSpikeBlock
                || b instanceof com.ndrsbox.rampblocks.block.RidgeRampBlock
                || b instanceof com.ndrsbox.rampblocks.block.HalfVerticalRampBlock
                || b instanceof com.ndrsbox.rampblocks.block.RampPaneBlock
                || b instanceof com.ndrsbox.rampblocks.block.GablePaneBlock
                ) {
            RampOutlineRenderer.submitRampOutline(
                    poseStack,
                    submitNodeCollector,
                    renderType,
                    blockState,
                    color,
                    width
            );
            ci.cancel();
        }
    }
}
