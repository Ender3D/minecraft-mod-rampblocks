package com.ndrsbox.rampblocks.client.gui;

import com.ndrsbox.rampblocks.registry.RampRegistry;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public enum RampSubTab {
    ALL("All Shapes", null),
    RAMP("Standard Ramps", "ramp"),
    GENTLE("Gentle Ramps", "gentle_ramp"),
    VERTICAL("Vertical Ramps", "vertical_ramp"),
    HALF_VERTICAL("Half Vertical Ramps", "half_vertical_ramp"),
    PYRAMID("Pyramid Caps", "pyramid_ramp"),
    RIDGE("Ridge Caps", "ridge_ramp"),
    WALL_SPIKE("Wall Spikes", "wall_spike"),
    GLASS_PANES("Glass Panes", "ramp_pane");
    // or check shapeType.endsWith("_pane") in matches()


    private final String label;
    private final String shapeType;
    private ItemStack cachedIcon;

    RampSubTab(String label, String shapeType) {
        this.label = label;
        this.shapeType = shapeType;
    }

    public String getLabel() {
        return this.label;
    }

    public ItemStack getIcon() {
        if (this.cachedIcon == null) {
            if (this == ALL) {
                this.cachedIcon = new ItemStack(Items.OAK_PLANKS);
            } else if (this == GLASS_PANES) {
                this.cachedIcon = new ItemStack(Items.GLASS_PANE);
            } else {
                this.cachedIcon = RampRegistry.entries().stream()
                        .filter(e -> e.baseBlock() == Blocks.OAK_PLANKS && e.shapeType().equals(this.shapeType))
                        .findFirst()
                        .map(e -> new ItemStack(e.rampBlock()))
                        .orElseGet(() -> new ItemStack(Items.OAK_PLANKS));
            }
        }
        return this.cachedIcon;
    }

    public boolean matches(ItemStack stack) {
        if (this == ALL) {
            return true;
        }
        if (stack.getItem() instanceof BlockItem blockItem) {
            RampRegistry.RampEntry entry = RampRegistry.getEntry(blockItem.getBlock());
            if (entry == null) return false;
            if (this == GLASS_PANES) {
                return entry.shapeType().endsWith("_pane");
            }
            return this.shapeType.equals(entry.shapeType());
        }
        return false;
    }
}
