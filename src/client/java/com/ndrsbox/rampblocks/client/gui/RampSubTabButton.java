package com.ndrsbox.rampblocks.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class RampSubTabButton extends AbstractWidget {
    private final RampSubTab subTab;
    private final Runnable onSelect;
    private boolean selected;

    public RampSubTabButton(int x, int y, RampSubTab subTab, boolean selected, Runnable onSelect) {
        super(x, y, 22, 16, Component.literal(subTab.getLabel()));
        this.subTab = subTab;
        this.selected = selected;
        this.onSelect = onSelect;
        this.setTooltip(Tooltip.create(Component.literal(subTab.getLabel())));
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        // Pop out 2px to the left when selected, matching vanilla Creative tabs
        int drawX = this.selected ? this.getX() - 2 : this.getX();
        int rightEdge = this.getX() + this.width;

        int fillColor = this.selected ? 0xFFC6C6C6 : (this.isHovered() ? 0xFFA5A5A5 : 0xFF8B8B8B);
        int highlightColor = this.selected ? 0xFFFFFFFF : 0xFFB8B8B8;
        int shadowColor = 0xFF555555;

        // Outer dark border (left, top, bottom; open on the right to join the GUI panel)
        graphics.fill(drawX, this.getY(), rightEdge, this.getY() + this.height, 0xFF2B2B2B);
        // Inner bevel + face
        graphics.fill(drawX + 1, this.getY() + 1, rightEdge, this.getY() + this.height - 1, fillColor);
        graphics.fill(drawX + 1, this.getY() + 1, rightEdge, this.getY() + 2, highlightColor);
        graphics.fill(drawX + 1, this.getY() + this.height - 2, rightEdge, this.getY() + this.height - 1, shadowColor);

        // Render 16x16 item scaled to 12x12 centered inside the 22x16 tab
        graphics.pose().pushMatrix();
        graphics.pose().translate(drawX + 5.0f, this.getY() + 2.0f);
        graphics.pose().scale(0.75f, 0.75f);
        graphics.item(this.subTab.getIcon(), 0, 0);
        graphics.pose().popMatrix();
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        this.onSelect.run();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
