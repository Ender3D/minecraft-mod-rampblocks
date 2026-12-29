package com.ndrsbox.rampblocks.datagen;

import com.google.gson.JsonObject;
import com.ndrsbox.rampblocks.registry.RampRegistry;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Block;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class RampDataGenerator implements DataGeneratorEntrypoint {

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        FabricDataGenerator.Pack pack = generator.createPack();

        pack.addProvider(RampClientItemProvider::new);
        pack.addProvider(RampLangProvider::new);
        pack.addProvider(RampLootProvider::new);
        pack.addProvider(RampBlockTagProvider::new);
        pack.addProvider(RampRecipeProvider::new);
    }

    // 1. Generates assets/rampblocks/items/<name>.json pointing to our 3D RampSpecialItemRenderer
    private static class RampClientItemProvider implements DataProvider {
        private final PackOutput.PathProvider pathProvider;

        public RampClientItemProvider(FabricPackOutput output) {
            this.pathProvider = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "items");
        }

        @Override
        public CompletableFuture<?> run(CachedOutput cache) {
            List<CompletableFuture<?>> futures = new ArrayList<>();
            for (RampRegistry.RampEntry entry : RampRegistry.entries()) {
                JsonObject root = new JsonObject();
                JsonObject model = new JsonObject();
                model.addProperty("type", "minecraft:special");
                model.addProperty("base", "rampblocks:item/ramp_base");

                JsonObject special = new JsonObject();
                special.addProperty("type", "rampblocks:ramp_item");
                special.addProperty("block", entry.baseId().toString());
                special.addProperty("shape", entry.shapeType()); // <-- ADD THIS LINE
                model.add("model", special);

                root.add("model", model);

                Path outPath = this.pathProvider.json(entry.rampId());
                futures.add(DataProvider.saveStable(cache, root, outPath));
            }
            return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
        }

        @Override
        public String getName() {
            return "Ramp Client Items";
        }
    }

    // 2. Generates assets/rampblocks/lang/en_us.json
    private static class RampLangProvider extends FabricLanguageProvider {
        protected RampLangProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(output, "en_us", registriesFuture);
        }

        @Override
        public void generateTranslations(HolderLookup.Provider registries, FabricLanguageProvider.TranslationBuilder builder) {
            for (RampRegistry.RampEntry entry : RampRegistry.entries()) {
                String prettyBase = formatPath(entry.baseId().getPath());
                builder.add(entry.rampBlock(), prettyBase + entry.labelSuffix());
            }
            builder.add(RampRegistry.COMBINED_RAMP_BLOCK, "Combined Ramp");
            builder.add(RampRegistry.COMBINED_GLASS_RAMP_BLOCK, "Combined Glass Ramp");
            builder.add(RampRegistry.COMBINED_SLAB_BLOCK, "Combined Slab");
            builder.add(RampRegistry.COMBINED_VERTICAL_RAMP_BLOCK, "Combined Vertical Ramp");
        }

        private static String formatPath(String path) {
            String[] words = path.split("_");
            StringBuilder sb = new StringBuilder();
            for (String w : words) {
                if (w.isEmpty()) continue;
                if (!sb.isEmpty()) sb.append(' ');
                sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
            }
            return sb.toString();
        }
    }

    // 3. Generates self-dropping loot tables for all ramps
    private static class RampLootProvider extends FabricBlockLootSubProvider {
        protected RampLootProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(output, registriesFuture);
        }

        @Override
        public void generate() {
            for (RampRegistry.RampEntry entry : RampRegistry.entries()) {
                dropSelf(entry.rampBlock());
            }
        }
    }

    // 4. Copies mining tool tags (pickaxe, axe, shovel, hoe, tool tiers) from base blocks
    private static class RampBlockTagProvider extends FabricTagsProvider.BlockTagsProvider {
        public RampBlockTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(output, registriesFuture);
        }

        @Override
        protected void addTags(HolderLookup.Provider registries) {
            List<TagKey<Block>> toolTags = List.of(
                    BlockTags.MINEABLE_WITH_PICKAXE,
                    BlockTags.MINEABLE_WITH_AXE,
                    BlockTags.MINEABLE_WITH_SHOVEL,
                    BlockTags.MINEABLE_WITH_HOE,
                    BlockTags.NEEDS_STONE_TOOL,
                    BlockTags.NEEDS_IRON_TOOL,
                    BlockTags.NEEDS_DIAMOND_TOOL
            );

            var motionBlocking = tag(BlockTags.BLOCKS_MOTION_IN_HEIGHTMAP);
            var motionBlockingNoLeaves = tag(BlockTags.BLOCKS_MOTION_IN_HEIGHTMAP_NO_LEAVES);

            for (RampRegistry.RampEntry entry : RampRegistry.entries()) {
                var rampKey = BuiltInRegistries.BLOCK.getResourceKey(entry.rampBlock()).orElseThrow();
                motionBlocking.add(rampKey);
                motionBlockingNoLeaves.add(rampKey);

                var baseHolder = BuiltInRegistries.BLOCK.wrapAsHolder(entry.baseBlock());
                for (TagKey<Block> tag : toolTags) {
                    if (baseHolder.is(tag)) {
                        tag(tag).add(rampKey);
                    }
                }
            }
            for (Block combined : List.of(
                    RampRegistry.COMBINED_RAMP_BLOCK,
                    RampRegistry.COMBINED_GLASS_RAMP_BLOCK,
                    RampRegistry.COMBINED_SLAB_BLOCK,
                    RampRegistry.COMBINED_VERTICAL_RAMP_BLOCK
            )) {
                var key = BuiltInRegistries.BLOCK.getResourceKey(combined).orElseThrow();
                motionBlocking.add(key);
                motionBlockingNoLeaves.add(key);
                tag(BlockTags.MINEABLE_WITH_AXE).add(key);
                tag(BlockTags.MINEABLE_WITH_PICKAXE).add(key);
            }
        }
    }

    // 5. Generates Crafting Table (3 -> 6) and Stonecutter (1 -> 1) recipes
    private static class RampRecipeProvider extends FabricRecipeProvider {
        public RampRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(output, registriesFuture);
        }

        @Override
        protected RecipeProvider createRecipeProvider(
                HolderLookup.Provider registries,
                BootstrapContext<Recipe<?>> recipes,
                BootstrapContext<Advancement> advancements
        ) {
            return new RecipeProvider(recipes, advancements) {

                @Override
                public void buildRecipes() {
                    for (RampRegistry.RampEntry entry : RampRegistry.entries()) {
                        Block base = entry.baseBlock();
                        Block ramp = entry.rampBlock();

                        switch (entry.shapeType()) {
                            case "vertical_ramp" -> shaped(RecipeCategory.BUILDING_BLOCKS, ramp, 6)
                                    .pattern("###")
                                    .pattern("## ")
                                    .pattern("#  ")
                                    .define('#', base)
                                    .unlockedBy(getHasName(base), has(base))
                                    .save(this.output);
                            case "pyramid_ramp" -> shaped(RecipeCategory.BUILDING_BLOCKS, ramp, 4)
                                    .pattern(" # ")
                                    .pattern("###")
                                    .define('#', base)
                                    .unlockedBy(getHasName(base), has(base))
                                    .save(this.output);
                            case "ridge_ramp" -> shaped(RecipeCategory.BUILDING_BLOCKS, ramp, 6)
                                    .pattern(" # ")
                                    .pattern("# #")
                                    .define('#', base)
                                    .unlockedBy(getHasName(base), has(base))
                                    .save(this.output);
                            case "gentle_ramp" -> shaped(RecipeCategory.BUILDING_BLOCKS, ramp, 6)
                                    .pattern("  #")
                                    .pattern("###")
                                    .define('#', base)
                                    .unlockedBy(getHasName(base), has(base))
                                    .save(this.output);
                            case "wall_spike" -> shaped(RecipeCategory.BUILDING_BLOCKS, ramp, 4)
                                    .pattern("#  ")
                                    .pattern("## ")
                                    .pattern("#  ")
                                    .define('#', base)
                                    .unlockedBy(getHasName(base), has(base))
                                    .save(this.output);
                            case "half_vertical_ramp" -> shaped(RecipeCategory.BUILDING_BLOCKS, ramp, 8)
                                    .pattern("## ")
                                    .pattern("#  ")
                                    .define('#', base)
                                    .unlockedBy(getHasName(base), has(base))
                                    .save(this.output);
                            case "quarter_ramp" -> shaped(RecipeCategory.BUILDING_BLOCKS, ramp, 8)
                                    .pattern("# ")
                                    .pattern("##")
                                    .define('#', base)
                                    .unlockedBy(getHasName(base), has(base))
                                    .save(this.output);
                            case "ramp_pane" -> shaped(RecipeCategory.BUILDING_BLOCKS, ramp, 12)
                                    .pattern("#  ")
                                    .pattern(" # ")
                                    .pattern("  #")
                                    .define('#', base)
                                    .unlockedBy(getHasName(base), has(base))
                                    .save(this.output);
                            case "gable_pane" -> shaped(RecipeCategory.BUILDING_BLOCKS, ramp, 12)
                                    .pattern(" # ")
                                    .pattern("# #")
                                    .define('#', base)
                                    .unlockedBy(getHasName(base), has(base))
                                    .save(this.output);
                            default -> shaped(RecipeCategory.BUILDING_BLOCKS, ramp, 6)
                                    .pattern("#  ")
                                    .pattern("## ")
                                    .pattern("###")
                                    .define('#', base)
                                    .unlockedBy(getHasName(base), has(base))
                                    .save(this.output);
                        }

                        // 1 base block in stonecutter -> 1 ramp
                        stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ramp, base);
                    }
                }

            };
        }

        @Override
        public String getName() {
            return "Ramp Recipes";
        }
    }
}
