package com.ndrsbox.rampblocks.block.entity;

import com.ndrsbox.rampblocks.registry.RampRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

public class CombinedBlockEntity extends BlockEntity {

    public record RenderData(Block primaryBlock, Block secondaryBlock, boolean secondaryIsPane) {}

    private Block primaryBlock = Blocks.OAK_PLANKS;
    private Block secondaryBlock = Blocks.STONE_BRICKS;
    private boolean secondaryIsPane = false;

    public CombinedBlockEntity(BlockPos pos, BlockState state) {
        super(RampRegistry.COMBINED_BLOCK_ENTITY, pos, state);
    }

    public void setMaterials(Block primary, Block secondary, boolean secondaryIsPane) {
        this.primaryBlock = primary;
        this.secondaryBlock = secondary;
        this.secondaryIsPane = secondaryIsPane;
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
        }
    }

    public Block getPrimaryBlock() {
        return this.primaryBlock;
    }

    public Block getSecondaryBlock() {
        return this.secondaryBlock;
    }

    public boolean isSecondaryPane() {
        return this.secondaryIsPane;
    }

    @Override
    public Object getRenderData() {
        return new RenderData(this.primaryBlock, this.secondaryBlock, this.secondaryIsPane);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString("primary", BuiltInRegistries.BLOCK.getKey(this.primaryBlock).toString());
        output.putString("secondary", BuiltInRegistries.BLOCK.getKey(this.secondaryBlock).toString());
        output.putBoolean("secondary_is_pane", this.secondaryIsPane);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.primaryBlock = input.getString("primary")
                .map(Identifier::parse)
                .map(BuiltInRegistries.BLOCK::getValue)
                .orElse(Blocks.OAK_PLANKS);
        this.secondaryBlock = input.getString("secondary")
                .map(Identifier::parse)
                .map(BuiltInRegistries.BLOCK::getValue)
                .orElse(Blocks.STONE_BRICKS);
        this.secondaryIsPane = input.getBooleanOr("secondary_is_pane", false);

        if (this.level != null && this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
