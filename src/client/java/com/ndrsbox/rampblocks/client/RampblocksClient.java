package com.ndrsbox.rampblocks.client;

import com.ndrsbox.rampblocks.Rampblocks;
import com.ndrsbox.rampblocks.client.render.RampBlockStateModel;
import com.ndrsbox.rampblocks.client.render.RampSpecialItemRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;


public class RampblocksClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		ModelLoadingPlugin.register(pluginContext -> {
			pluginContext.registerBlockStateResolver(Rampblocks.OAK_PLANKS_RAMP, context -> {
				BlockStateModel.Unbaked unbaked = new BlockStateModel.Unbaked() {
					@Override
					public BlockStateModel bake(ModelBaker baker) {
						return new RampBlockStateModel(Blocks.OAK_PLANKS);
					}

					@Override
					public void resolveDependencies(Resolver resolver) {
					}
				};

				for (BlockState state : Rampblocks.OAK_PLANKS_RAMP.getStateDefinition().getPossibleStates()) {
					context.setModel(state, unbaked.asRoot());
				}
			});
		});

		net.minecraft.client.renderer.special.SpecialModelRenderers.ID_MAPPER.put(
				Identifier.fromNamespaceAndPath(Rampblocks.MOD_ID, "ramp_item"),
				RampSpecialItemRenderer.Unbaked.MAP_CODEC
		);

	}
}
