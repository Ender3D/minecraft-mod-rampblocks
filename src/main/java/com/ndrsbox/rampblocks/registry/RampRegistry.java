package com.ndrsbox.rampblocks.registry;

import com.ndrsbox.rampblocks.Rampblocks;
import com.ndrsbox.rampblocks.block.RampBlock;
//import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SlimeBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.ndrsbox.rampblocks.block.GentleRampBlock;
import com.ndrsbox.rampblocks.block.PyramidRampBlock;
import com.ndrsbox.rampblocks.block.VerticalRampBlock;

public final class RampRegistry {
    public record RampEntry(Identifier rampId, Identifier baseId, Block rampBlock, Block baseBlock, String shapeType, String labelSuffix) {}

    private static final List<RampEntry> ENTRIES = new ArrayList<>();
    private static final Map<Block, RampEntry> BY_RAMP_BLOCK = new LinkedHashMap<>();

    public static Block COMBINED_RAMP_BLOCK;
    public static Block COMBINED_VERTICAL_RAMP_BLOCK;
    public static Block COMBINED_GLASS_RAMP_BLOCK;
    public static Block COMBINED_SLAB_BLOCK;
    public static net.minecraft.world.level.block.entity.BlockEntityType COMBINED_BLOCK_ENTITY;

    public static final ResourceKey<CreativeModeTab> RAMP_TAB_KEY = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(Rampblocks.MOD_ID, "ramp_blocks")
    );

    // Add any vanilla blocks here that you do NOT want to generate ramps for
    private static final Set<Block> EXCLUDED_BLOCKS = Set.of(
            Blocks.CRAFTING_TABLE,
            Blocks.LOOM,
            Blocks.BOOKSHELF,
            Blocks.CARTOGRAPHY_TABLE,
            Blocks.FLETCHING_TABLE,
            Blocks.SMITHING_TABLE,
            Blocks.CARVED_PUMPKIN,
            Blocks.JACK_O_LANTERN,
            Blocks.PISTON,
            Blocks.STICKY_PISTON,
            Blocks.MOVING_PISTON,
            Blocks.PISTON_HEAD,
            Blocks.NOTE_BLOCK,
            Blocks.JUKEBOX,
            Blocks.DRIED_GHAST
    );

    private static boolean isGlassBlock(Block block) {
        return block == Blocks.GLASS
                || block == Blocks.TINTED_GLASS
                || block instanceof net.minecraft.world.level.block.StainedGlassBlock;
    }

    private RampRegistry() {}

    public static void registerAll() {
        // Snapshot vanilla blocks first to avoid ConcurrentModificationException while registering new ones
        List<Block> vanillaBlocks = new ArrayList<>();
        List<Block> glassBlocks = new ArrayList<>();
        /*
        for (Block block : BuiltInRegistries.BLOCK) {
            Identifier id = BuiltInRegistries.BLOCK.getKey(block);
            if ("minecraft".equals(id.getNamespace()) && isEligibleCubeBlock(block)) {
                vanillaBlocks.add(block);
            }
        }*/
        for (Block block : BuiltInRegistries.BLOCK) {
            Identifier id = BuiltInRegistries.BLOCK.getKey(block);
            if ("minecraft".equals(id.getNamespace())) {
                if (isEligibleCubeBlock(block)) {
                    vanillaBlocks.add(block);
                } else if (isGlassBlock(block)) {
                    glassBlocks.add(block);
                }
            }
        }

        for (Block baseBlock : vanillaBlocks) {
            Identifier baseId = BuiltInRegistries.BLOCK.getKey(baseBlock);
            String path = baseId.getPath();

            registerVariant(baseBlock, baseId, path + "_ramp", "ramp", " Ramp",
                    props -> new RampBlock(baseBlock, props));
            registerVariant(baseBlock, baseId, path + "_vertical_ramp", "vertical_ramp", " Vertical Ramp",
                    props -> new VerticalRampBlock(baseBlock, props));
            registerVariant(baseBlock, baseId, path + "_pyramid_ramp", "pyramid_ramp", " Pyramid Cap",
                    props -> new PyramidRampBlock(baseBlock, props));
            registerVariant(baseBlock, baseId, path + "_gentle_ramp", "gentle_ramp", " Gentle Ramp",
                    props -> new GentleRampBlock(baseBlock, props));
            registerVariant(baseBlock, baseId, path + "_wall_spike", "wall_spike", " Wall Spike",
                    props -> new com.ndrsbox.rampblocks.block.WallSpikeBlock(baseBlock, props));
            registerVariant(baseBlock, baseId, path + "_ridge_ramp", "ridge_ramp", " Ridge Cap",
                    props -> new com.ndrsbox.rampblocks.block.RidgeRampBlock(baseBlock, props));
            registerVariant(baseBlock, baseId, path + "_half_vertical_ramp", "half_vertical_ramp", " Half Vertical Ramp",
                    props -> new com.ndrsbox.rampblocks.block.HalfVerticalRampBlock(baseBlock, props));
        }

        for (Block glassBlock : glassBlocks) {
            Identifier baseId = BuiltInRegistries.BLOCK.getKey(glassBlock);
            String path = baseId.getPath();

            registerVariant(glassBlock, baseId, path + "_ramp_pane", "ramp_pane", " Ramp Pane",
                    props -> new com.ndrsbox.rampblocks.block.RampPaneBlock(glassBlock, props));
            registerVariant(glassBlock, baseId, path + "_gable_pane", "gable_pane", " Gable Pane",
                    props -> new com.ndrsbox.rampblocks.block.GablePaneBlock(glassBlock, props));
        }

        // Register dedicated Creative Mode Tab (grouped by material)
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, RAMP_TAB_KEY, FabricCreativeModeTab.builder()
                .title(Component.literal("Ramp Blocks"))
                .icon(() -> {
                    RampEntry iconEntry = BY_RAMP_BLOCK.values().stream()
                            .filter(e -> e.baseBlock() == Blocks.OAK_PLANKS && e.shapeType().equals("ramp"))
                            .findFirst()
                            .orElse(ENTRIES.getFirst());
                    return new ItemStack(iconEntry.rampBlock());
                })
                .displayItems((params, output) -> {
                    for (RampEntry entry : ENTRIES) {
                        output.accept(entry.rampBlock());
                    }
                })
                .build()
        );

        Identifier combinedRampId = Identifier.fromNamespaceAndPath(Rampblocks.MOD_ID, "combined_ramp");
        COMBINED_RAMP_BLOCK = Registry.register(
                BuiltInRegistries.BLOCK,
                combinedRampId,
                new com.ndrsbox.rampblocks.block.CombinedRampBlock(
                        BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
                                .noOcclusion()
                                .setId(ResourceKey.create(Registries.BLOCK, combinedRampId))
                )
        );

        Identifier combinedVerticalId = Identifier.fromNamespaceAndPath(Rampblocks.MOD_ID, "combined_vertical_ramp");
        COMBINED_VERTICAL_RAMP_BLOCK = Registry.register(
                BuiltInRegistries.BLOCK,
                combinedVerticalId,
                new com.ndrsbox.rampblocks.block.CombinedVerticalRampBlock(
                        BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
                                .setId(ResourceKey.create(Registries.BLOCK, combinedVerticalId))
                )
        );

        Identifier combinedGlassRampId = Identifier.fromNamespaceAndPath(Rampblocks.MOD_ID, "combined_glass_ramp");
        COMBINED_GLASS_RAMP_BLOCK = Registry.register(
                BuiltInRegistries.BLOCK,
                combinedGlassRampId,
                new com.ndrsbox.rampblocks.block.CombinedRampBlock(
                        BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)
                                .noOcclusion()
                                .setId(ResourceKey.create(Registries.BLOCK, combinedGlassRampId))
                )
        );

        Identifier combinedSlabId = Identifier.fromNamespaceAndPath(Rampblocks.MOD_ID, "combined_slab");
        COMBINED_SLAB_BLOCK = Registry.register(
                BuiltInRegistries.BLOCK,
                combinedSlabId,
                new com.ndrsbox.rampblocks.block.CombinedSlabBlock(
                        BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB)
                                .setId(ResourceKey.create(Registries.BLOCK, combinedSlabId))
                )
        );

        COMBINED_BLOCK_ENTITY = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                Identifier.fromNamespaceAndPath(Rampblocks.MOD_ID, "combined_block_entity"),
                net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder.create(
                        com.ndrsbox.rampblocks.block.entity.CombinedBlockEntity::new,
                        COMBINED_RAMP_BLOCK,
                        COMBINED_SLAB_BLOCK,
                        COMBINED_GLASS_RAMP_BLOCK,
                        COMBINED_VERTICAL_RAMP_BLOCK
                ).build()
        );

    }

    private static void registerTab(
            ResourceKey<CreativeModeTab> tabKey, String title, Block iconBase, List<String> shapeTypes
    ) {
        String primaryShape = shapeTypes.getFirst();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, tabKey, FabricCreativeModeTab.builder()
                .title(Component.literal(title))
                .icon(() -> {
                    RampEntry iconEntry = BY_RAMP_BLOCK.values().stream()
                            .filter(e -> e.baseBlock() == iconBase && e.shapeType().equals(primaryShape))
                            .findFirst()
                            .orElse(ENTRIES.getFirst());
                    return new ItemStack(iconEntry.rampBlock());
                })
                .displayItems((params, output) -> {
                    for (String shape : shapeTypes) {
                        for (RampEntry entry : ENTRIES) {
                            if (entry.shapeType().equals(shape)) {
                                output.accept(entry.rampBlock());
                            }
                        }
                    }
                })
                .build()
        );
    }


    private static void registerVariant(
            Block baseBlock, Identifier baseId, String name,
            String shapeType, String labelSuffix,
            java.util.function.Function<BlockBehaviour.Properties, Block> factory
    ) {
        Identifier rampId = Identifier.fromNamespaceAndPath(Rampblocks.MOD_ID, name);
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, rampId);
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, rampId);

        Block block = factory.apply(
                BlockBehaviour.Properties.ofFullCopy(baseBlock)
                        .mapColor(baseBlock.defaultMapColor())
                        .lightLevel(state -> baseBlock.defaultBlockState().getLightEmission())
                        .noOcclusion()
                        .forceSolidOn()
                        .setId(blockKey)
        );
        Registry.register(BuiltInRegistries.BLOCK, blockKey, block);

        BlockItem item = new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);

        RampEntry entry = new RampEntry(rampId, baseId, block, baseBlock, shapeType, labelSuffix);
        ENTRIES.add(entry);
        BY_RAMP_BLOCK.put(block, entry);
    }


    private static boolean isEligibleCubeBlock(Block block) {
            if (EXCLUDED_BLOCKS.contains(block)
                    || block == Blocks.AIR
                    || block == Blocks.VOID_AIR
                    || block == Blocks.CAVE_AIR
                    || block == Blocks.BARRIER) {
                return false;
            }
        // Exclude special behavior blocks that break when turned into stairs
        if (block instanceof EntityBlock
                || block instanceof FallingBlock
                || block instanceof LiquidBlock
                || block instanceof LeavesBlock
                || block instanceof TransparentBlock
                || block instanceof InfestedBlock
                || block instanceof SlimeBlock) {
            return false;
        }

        BlockState state = block.defaultBlockState();
        // Exclude unbreakable technical blocks (bedrock, command blocks, etc.)
        if (state.getDestroySpeed(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) < 0.0f) {
            return false;
        }
        // Must be a full 1x1x1 solid cube (automatically includes logs, pillars, planks, stone, grass, terracotta, copper, etc.)
        return state.canOcclude() && state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }

    public static List<RampEntry> entries() {
        return Collections.unmodifiableList(ENTRIES);
    }

    public static RampEntry getEntry(Block block) {
        return BY_RAMP_BLOCK.get(block);
    }

}
