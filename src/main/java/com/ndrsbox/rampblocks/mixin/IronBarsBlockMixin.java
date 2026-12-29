package com.ndrsbox.rampblocks.mixin;

import com.ndrsbox.rampblocks.block.GablePaneBlock;
import com.ndrsbox.rampblocks.registry.RampRegistry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IronBarsBlock.class)
public abstract class IronBarsBlockMixin {

    @Inject(method = "attachsTo", at = @At("HEAD"), cancellable = true)
    private void rampblocks$attachToGablePanes(
            BlockState state, boolean sideSolid, CallbackInfoReturnable<Boolean> cir
    ) {
        Block block = state.getBlock();
        if (block instanceof GablePaneBlock || block == RampRegistry.COMBINED_GLASS_RAMP_BLOCK) {
            cir.setReturnValue(true);
        }
    }
}
