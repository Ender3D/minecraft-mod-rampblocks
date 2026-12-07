package com.ndrsbox.rampblocks;

import com.ndrsbox.rampblocks.block.RampBlock;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class Rampblocks implements ModInitializer {
	public static final String MOD_ID = "rampblocks";
	public static Block OAK_PLANKS_RAMP;

	@Override
	public void onInitialize() {
		OAK_PLANKS_RAMP = registerRamp("oak_planks_ramp", Blocks.OAK_PLANKS);
	}

	public static Block registerRamp(String name, Block baseBlock) {
		Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, name);
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);

		Block ramp = new RampBlock(
				baseBlock,
				BlockBehaviour.Properties.ofFullCopy(baseBlock).setId(blockKey)
						.noOcclusion()
						.setId(blockKey)
		);
		Registry.register(BuiltInRegistries.BLOCK, blockKey, ramp);

		BlockItem item = new BlockItem(
				ramp,
				new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()
		);
		Registry.register(BuiltInRegistries.ITEM, itemKey, item);

		return ramp;
	}
}
