package com.ndrsbox.rampblocks.client;

import com.ndrsbox.rampblocks.Rampblocks;
import com.ndrsbox.rampblocks.client.render.RampBlockStateModel;
import com.ndrsbox.rampblocks.client.render.RampSpecialItemRenderer;
import com.ndrsbox.rampblocks.registry.RampRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class RampblocksClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {

		SpecialModelRenderers.ID_MAPPER.put(
				Identifier.fromNamespaceAndPath(Rampblocks.MOD_ID, "ramp_item"),
				RampSpecialItemRenderer.Unbaked.MAP_CODEC
		);

		ModelLoadingPlugin.register(pluginContext -> {
			for (RampRegistry.RampEntry entry : RampRegistry.entries()) {
				registerRampModel(pluginContext, entry.rampBlock(), entry.baseBlock());

				if (entry.baseBlock() == Blocks.GRASS_BLOCK) {
					BlockColorRegistry.register(List.of(BlockTintSources.grass()), entry.rampBlock());
				}
			}

			registerRampModel(pluginContext, RampRegistry.COMBINED_RAMP_BLOCK, Blocks.OAK_PLANKS);
			registerRampModel(pluginContext, RampRegistry.COMBINED_SLAB_BLOCK, Blocks.OAK_SLAB);
			registerRampModel(pluginContext, RampRegistry.COMBINED_GLASS_RAMP_BLOCK, Blocks.GLASS);
			registerRampModel(pluginContext, RampRegistry.COMBINED_VERTICAL_RAMP_BLOCK, Blocks.OAK_PLANKS);
		});

		BlockColorRegistry.register(
				List.of(new net.minecraft.client.color.block.BlockTintSource() {
					@Override
					public int color(BlockState state) {
						return -1;
					}

					@Override
					public int colorInWorld(BlockState state, net.minecraft.client.renderer.block.BlockAndTintGetter world, net.minecraft.core.BlockPos pos) {
						if (world != null && pos != null
								&& world.getBlockEntity(pos) instanceof com.ndrsbox.rampblocks.block.entity.CombinedBlockEntity be) {
							int secColor = resolveBlockTint(be.getSecondaryBlock(), state, world, pos);
							if (secColor != -1) return secColor;
							return resolveBlockTint(be.getPrimaryBlock(), state, world, pos);
						}
						return -1;
					}

					private int resolveBlockTint(
							Block block, BlockState state,
							net.minecraft.client.renderer.block.BlockAndTintGetter world,
							net.minecraft.core.BlockPos pos
					) {
						if (block instanceof net.minecraft.world.level.block.StainedGlassBlock glass) {
							return glass.getColor().getTextureDiffuseColor();
						}
						if (block == Blocks.GRASS_BLOCK) {
							return BlockTintSources.grass().colorInWorld(state, world, pos);
						}
						return -1;
					}
				}),
				RampRegistry.COMBINED_RAMP_BLOCK,
				RampRegistry.COMBINED_SLAB_BLOCK,
				RampRegistry.COMBINED_GLASS_RAMP_BLOCK,
				RampRegistry.COMBINED_VERTICAL_RAMP_BLOCK
		);

	}

	private static void registerRampModel(
			ModelLoadingPlugin.Context pluginContext, Block block, Block defaultBase
	) {
		pluginContext.registerBlockStateResolver(block, context -> {
			BlockStateModel.Unbaked unbaked = new BlockStateModel.Unbaked() {
				@Override
				public BlockStateModel bake(ModelBaker baker) {
					return new RampBlockStateModel(defaultBase);
				}

				@Override
				public void resolveDependencies(Resolver resolver) {
				}
			};

			for (BlockState state : block.getStateDefinition().getPossibleStates()) {
				context.setModel(state, unbaked.asRoot());
			}
		});
	}
}
