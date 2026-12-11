package com.ndrsbox.rampblocks.client;

import com.ndrsbox.rampblocks.Rampblocks;
import com.ndrsbox.rampblocks.client.render.RampBlockStateModel;
import com.ndrsbox.rampblocks.client.render.RampSpecialItemRenderer;
import com.ndrsbox.rampblocks.registry.RampRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.color.block.BlockTintSources;
import java.util.List;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import com.ndrsbox.rampblocks.client.render.RampOutlineRenderer;

public class RampblocksClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {

		SpecialModelRenderers.ID_MAPPER.put(
				Identifier.fromNamespaceAndPath(Rampblocks.MOD_ID, "ramp_item"),
				RampSpecialItemRenderer.Unbaked.MAP_CODEC
		);

		ModelLoadingPlugin.register(pluginContext -> {
			for (RampRegistry.RampEntry entry : RampRegistry.entries()) {
				pluginContext.registerBlockStateResolver(entry.rampBlock(), context -> {
					BlockStateModel.Unbaked unbaked = new BlockStateModel.Unbaked() {
						@Override
						public BlockStateModel bake(ModelBaker baker) {
							return new RampBlockStateModel(entry.baseBlock());
						}

						@Override
						public void resolveDependencies(Resolver resolver) {
						}
					};

					for (BlockState state : entry.rampBlock().getStateDefinition().getPossibleStates()) {
						context.setModel(state, unbaked.asRoot());
					}
				});

				// Apply biome grass tint to grass_block_ramp
				if (entry.baseBlock() == Blocks.GRASS_BLOCK) {
					BlockColorRegistry.register(List.of(BlockTintSources.grass()), entry.rampBlock());
				}
			}
		});
	}
}
