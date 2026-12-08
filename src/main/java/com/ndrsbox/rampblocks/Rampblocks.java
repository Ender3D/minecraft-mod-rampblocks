package com.ndrsbox.rampblocks;

import com.ndrsbox.rampblocks.registry.RampRegistry;
import net.fabricmc.api.ModInitializer;

public class Rampblocks implements ModInitializer {
	public static final String MOD_ID = "rampblocks";

	@Override
	public void onInitialize() {
		RampRegistry.registerAll();
	}
}
