package com.ndrsbox.rampblocks.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

public class RampBlock extends StairBlock {
    private final Block baseBlock;

    public RampBlock(Block baseBlock, Properties properties) {
        super(baseBlock.defaultBlockState(), properties);
        this.baseBlock = baseBlock;
    }

    public Block getBaseBlock() {
        return this.baseBlock;
    }
}
