package com.ndrsbox.rampblocks.client.gui;

import com.ndrsbox.rampblocks.registry.RampRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;
import java.util.function.Supplier;

public enum RampMaterialFilter {
    ALL("All Materials", () -> new ItemStack(Items.GRASS_BLOCK), block -> true),
    WOOD("Wood & Planks", () -> new ItemStack(Items.OAK_PLANKS), RampMaterialFilter::isWood),
    STONE("Stone & Bricks", () -> new ItemStack(Items.STONE_BRICKS), RampMaterialFilter::isStone),
    METALS("Copper & Metals", () -> new ItemStack(Items.IRON_BLOCK), RampMaterialFilter::isMetal),
    COLORED("Terracotta, Concrete & Wool", () -> new ItemStack(Items.TERRACOTTA), RampMaterialFilter::isColored);


    private final String label;
    private final Supplier<ItemStack> iconSupplier;
    private final Predicate<Block> blockPredicate;
    private ItemStack cachedIcon;

    RampMaterialFilter(String label, Supplier<ItemStack> iconSupplier, Predicate<Block> blockPredicate) {
        this.label = label;
        this.iconSupplier = iconSupplier;
        this.blockPredicate = blockPredicate;
    }

    public String getLabel() {
        return this.label;
    }

    public ItemStack getIcon() {
        if (this.cachedIcon == null) {
            this.cachedIcon = this.iconSupplier.get();
        }
        return this.cachedIcon;
    }

    public RampMaterialFilter next() {
        RampMaterialFilter[] values = values();
        return values[(this.ordinal() + 1) % values.length];
    }

    public RampMaterialFilter previous() {
        RampMaterialFilter[] values = values();
        return values[(this.ordinal() - 1 + values.length) % values.length];
    }

    public boolean matches(ItemStack stack) {
        if (this == ALL) {
            return true;
        }
        if (stack.getItem() instanceof BlockItem blockItem) {
            RampRegistry.RampEntry entry = RampRegistry.getEntry(blockItem.getBlock());
            return entry != null && this.blockPredicate.test(entry.baseBlock());
        }
        return false;
    }

    private static boolean isWood(Block block) {
        BlockState state = block.defaultBlockState();
        String path = BuiltInRegistries.BLOCK.getKey(block).getPath();
        return state.is(BlockTags.PLANKS)
                || state.is(BlockTags.LOGS)
                || path.contains("wood")
                || path.contains("hyphae")
                || path.contains("stem")
                || path.contains("bamboo");
    }

    private static boolean isStone(Block block) {
        BlockState state = block.defaultBlockState();
        String path = BuiltInRegistries.BLOCK.getKey(block).getPath();
        return state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(BlockTags.BASE_STONE_NETHER)
                || state.is(BlockTags.STONE_BRICKS)
                || path.contains("stone")
                || path.contains("brick")
                || path.contains("deepslate")
                || path.contains("blackstone")
                || path.contains("tuff")
                || path.contains("andesite")
                || path.contains("diorite")
                || path.contains("granite")
                || path.contains("prismarine")
                || path.contains("quartz")
                || path.contains("purpur")
                || path.contains("basalt")
                || path.contains("calcite")
                || path.contains("obsidian");
    }

    private static boolean isMetal(Block block) {
        String path = BuiltInRegistries.BLOCK.getKey(block).getPath();
        return path.contains("copper")
                || path.contains("iron")
                || path.contains("gold")
                || path.contains("diamond")
                || path.contains("emerald")
                || path.contains("netherite")
                || path.contains("amethyst")
                || path.contains("lapis")
                || path.contains("redstone_block")
                || path.contains("coal_block")
                || path.contains("raw_");
    }

    private static boolean isColored(Block block) {
        BlockState state = block.defaultBlockState();
        String path = BuiltInRegistries.BLOCK.getKey(block).getPath();
        return state.is(BlockTags.TERRACOTTA)
                || state.is(BlockTags.WOOL)
                || path.contains("concrete")
                || path.contains("glazed_terracotta");
    }
}
