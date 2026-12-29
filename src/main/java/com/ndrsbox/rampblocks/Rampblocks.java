package com.ndrsbox.rampblocks;

import com.ndrsbox.rampblocks.registry.RampRegistry;
import net.fabricmc.api.ModInitializer;

public class Rampblocks implements ModInitializer {
	public static final String MOD_ID = "rampblocks";

	@Override
	public void onInitialize() {

		RampRegistry.registerAll();

		net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			if (player.isSpectator()) return net.minecraft.world.InteractionResult.PASS;
			net.minecraft.world.item.ItemStack stack = player.getItemInHand(hand);
			if (!(stack.getItem() instanceof net.minecraft.world.item.BlockItem bi)
					|| !(bi.getBlock() instanceof net.minecraft.world.level.block.SlabBlock heldSlab)) {
				return net.minecraft.world.InteractionResult.PASS;
			}

			net.minecraft.core.BlockPos pos = hitResult.getBlockPos();
			net.minecraft.world.level.block.state.BlockState targetState = level.getBlockState(pos);
			if (!(targetState.getBlock() instanceof net.minecraft.world.level.block.SlabBlock targetSlab)
					|| targetSlab == heldSlab) {
				return net.minecraft.world.InteractionResult.PASS;
			}

			net.minecraft.world.level.block.state.properties.SlabType type =
					targetState.getValue(net.minecraft.world.level.block.SlabBlock.TYPE);
			net.minecraft.core.Direction face = hitResult.getDirection();

			// Only combine if clicking the inner flat face of a single top or bottom slab
			if ((type == net.minecraft.world.level.block.state.properties.SlabType.BOTTOM && face == net.minecraft.core.Direction.UP)
					|| (type == net.minecraft.world.level.block.state.properties.SlabType.TOP && face == net.minecraft.core.Direction.DOWN)) {
				if (!level.isClientSide()) {
					net.minecraft.world.level.block.Block bottom =
							(type == net.minecraft.world.level.block.state.properties.SlabType.BOTTOM) ? targetSlab : heldSlab;
					net.minecraft.world.level.block.Block top =
							(type == net.minecraft.world.level.block.state.properties.SlabType.BOTTOM) ? heldSlab : targetSlab;

					level.setBlock(pos, com.ndrsbox.rampblocks.registry.RampRegistry.COMBINED_SLAB_BLOCK.defaultBlockState(), 3);
					if (level.getBlockEntity(pos) instanceof com.ndrsbox.rampblocks.block.entity.CombinedBlockEntity be) {
						be.setMaterials(bottom, top, false);
					}
					if (!player.isCreative()) {
						stack.shrink(1);
					}
				}
				return net.minecraft.world.InteractionResult.SUCCESS;
			}
			return net.minecraft.world.InteractionResult.PASS;
		});

	}
}
