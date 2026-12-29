package com.ndrsbox.rampblocks.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

public class RampMaterialFilterButton extends AbstractWidget {
    private final Supplier<RampMaterialFilter> currentFilter;
    private final Runnable onCycleForward;
    private final Runnable onCycleBackward;

    public RampMaterialFilterButton(
            int x, int y,
            Supplier<RampMaterialFilter> currentFilter,
            Runnable onCycleForward,
            Runnable onCycleBackward
    ) {
        super(x, y, 14, 14, Component.literal("Material Filter"));
        this.currentFilter = currentFilter;
        this.onCycleForward = onCycleForward;
        this.onCycleBackward = onCycleBackward;
        this.refreshTooltip();
    }

    public void refreshTooltip() {
        RampMaterialFilter filter = this.currentFilter.get();
        this.setTooltip(Tooltip.create(Component.literal("Filter: " + filter.getLabel() + "\n(Click to cycle)")));
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        RampMaterialFilter filter = this.currentFilter.get();
        boolean active = filter != RampMaterialFilter.ALL;

        int bg = this.isHovered() ? 0xFFA5A5A5 : (active ? 0xFFB8B8B8 : 0xFF8B8B8B);
        int topEdge = active ? 0xFFFFFFFF : 0xFFC6C6C6;
        int bottomEdge = 0xFF373737;

        // 1px outer dark frame + vanilla bevel
        graphics.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, 0xFF2B2B2B);
        graphics.fill(this.getX() + 1, this.getY() + 1, this.getX() + this.width - 1, this.getY() + this.height - 1, bg);
        graphics.fill(this.getX() + 1, this.getY() + 1, this.getX() + this.width - 1, this.getY() + 2, topEdge);
        graphics.fill(this.getX() + 1, this.getY() + this.height - 2, this.getX() + this.width - 1, this.getY() + this.height - 1, bottomEdge);

        // Render 16x16 material icon scaled to 10x10 inside the 14x14 button
        graphics.pose().pushMatrix();
        graphics.pose().translate(this.getX() + 2.0f, this.getY() + 2.0f);
        graphics.pose().scale(0.625f, 0.625f);
        graphics.item(filter.getIcon(), 0, 0);
        graphics.pose().popMatrix();
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 1) {
            this.onCycleBackward.run();
        } else {
            this.onCycleForward.run();
        }
        this.refreshTooltip();
    }

    @Override
    protected boolean isValidClickButton(net.minecraft.client.input.MouseButtonInfo button) {
        return button.button() == 0 || button.button() == 1;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
