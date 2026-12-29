package com.ndrsbox.rampblocks.client.mixin;

import com.ndrsbox.rampblocks.client.gui.RampMaterialFilter;
import com.ndrsbox.rampblocks.client.gui.RampMaterialFilterButton;
import com.ndrsbox.rampblocks.client.gui.RampSubTab;
import com.ndrsbox.rampblocks.client.gui.RampSubTabButton;
import com.ndrsbox.rampblocks.registry.RampRegistry;
import net.fabricmc.fabric.api.client.creativetab.v1.FabricCreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Redirect;
import java.util.ArrayList;
import java.util.List;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin extends AbstractContainerScreen<CreativeModeInventoryScreen.ItemPickerMenu> {

    @Shadow private float scrollOffs;

    @Unique private final List<RampSubTabButton> rampblocks$subTabButtons = new ArrayList<>();
    @Unique private static RampSubTab rampblocks$activeSubTab = RampSubTab.ALL;
    @Unique private RampMaterialFilterButton rampblocks$materialButton;
    @Unique private static RampMaterialFilter rampblocks$activeMaterial = RampMaterialFilter.ALL;

    protected CreativeModeInventoryScreenMixin(CreativeModeInventoryScreen.ItemPickerMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void rampblocks$initSubTabs(CallbackInfo ci) {
        this.rampblocks$subTabButtons.clear();
        RampSubTab[] tabs = RampSubTab.values();

        // Flush against the left edge of the 195x136 Creative GUI (8 * 17px = 136px)
        int startX = this.leftPos - 21;
        int startY = this.topPos;

        for (int i = 0; i < tabs.length; i++) {
            RampSubTab tab = tabs[i];
            RampSubTabButton btn = new RampSubTabButton(
                    startX,
                    startY + (i * 17),
                    tab,
                    tab == rampblocks$activeSubTab,
                    () -> {
                        rampblocks$activeSubTab = tab;
                        this.rampblocks$refreshSelection();
                        this.rampblocks$applyFilter();
                    }
            );
            btn.visible = false;
            this.addRenderableWidget(btn);
            this.rampblocks$subTabButtons.add(btn);
        }

        this.rampblocks$materialButton = new RampMaterialFilterButton(
                this.leftPos + 150,
                this.topPos + 3,
                () -> rampblocks$activeMaterial,
                () -> {
                    rampblocks$activeMaterial = rampblocks$activeMaterial.next();
                    this.rampblocks$applyFilter();
                },
                () -> {
                    rampblocks$activeMaterial = rampblocks$activeMaterial.previous();
                    this.rampblocks$applyFilter();
                }
        );
        this.rampblocks$materialButton.visible = false;
        this.addRenderableWidget(this.rampblocks$materialButton);

        this.rampblocks$updateVisibility();
        if (this.rampblocks$isOurTabSelected()) {
            this.rampblocks$applyFilter();
        }
    }

    @Inject(method = "selectTab", at = @At("TAIL"))
    private void rampblocks$onSelectTab(CreativeModeTab tab, CallbackInfo ci) {
        this.rampblocks$updateVisibility();
        if (this.rampblocks$isOurTab(tab)) {
            this.rampblocks$applyFilter();
        }
    }

    @Unique
    private boolean rampblocks$isOurTabSelected() {
        return this.rampblocks$isOurTab(((FabricCreativeModeInventoryScreen) this).getSelectedTab());
    }

    @Unique
    private boolean rampblocks$isOurTab(CreativeModeTab tab) {
        CreativeModeTab rampTab = BuiltInRegistries.CREATIVE_MODE_TAB.getValue(RampRegistry.RAMP_TAB_KEY);
        return tab != null && tab == rampTab;
    }

    @Unique
    private void rampblocks$updateVisibility() {
        boolean visible = this.rampblocks$isOurTabSelected();
        for (RampSubTabButton btn : this.rampblocks$subTabButtons) {
            btn.visible = visible;
        }
        if (this.rampblocks$materialButton != null) {
            this.rampblocks$materialButton.visible = visible;
        }
    }

    @Unique
    private void rampblocks$refreshSelection() {
        RampSubTab[] tabs = RampSubTab.values();
        for (int i = 0; i < this.rampblocks$subTabButtons.size(); i++) {
            this.rampblocks$subTabButtons.get(i).setSelected(tabs[i] == rampblocks$activeSubTab);
        }
    }

    @Unique
    private void rampblocks$applyFilter() {
        CreativeModeTab rampTab = BuiltInRegistries.CREATIVE_MODE_TAB.getValue(RampRegistry.RAMP_TAB_KEY);
        if (rampTab == null) return;

        this.menu.items.clear();
        for (ItemStack stack : rampTab.getDisplayItems()) {
            if (rampblocks$activeSubTab.matches(stack) && rampblocks$activeMaterial.matches(stack)) {
                this.menu.items.add(stack);
            }
        }
        this.scrollOffs = 0.0F;
        this.menu.scrollTo(0.0F);
    }

    @Redirect(
            method = "extractLabels",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/CreativeModeTab;getDisplayName()Lnet/minecraft/network/chat/Component;"
            )
    )
    private Component rampblocks$getDynamicTabTitle(CreativeModeTab tab) {
        if (this.rampblocks$isOurTab(tab) && rampblocks$activeSubTab != RampSubTab.ALL) {
            return Component.literal(rampblocks$activeSubTab.getLabel());
        }
        return tab.getDisplayName();
    }

}
