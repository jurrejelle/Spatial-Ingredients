package dev.jurrejelle.spatialingredients.api.recipe.gui;

import dev.jurrejelle.spatialingredients.api.recipe.ingredient.SpatialIngredient;
import dev.jurrejelle.spatialingredients.common.machine.multiblock.part.SpatialHatchPartMachine;

import com.gregtechceu.gtceu.api.capability.recipe.IO;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import brachy.modularui.api.IPanelHandler;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.drawable.ItemDrawable;
import brachy.modularui.drawable.text.RichText;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.RichTooltip;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.SchemaWidget;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A button in a recipe viewer that shows the blocks of a {@link SpatialIngredient}. Hidden until it has an ingredient.
 */
public class SpatialSlotWidget extends ButtonWidget<SpatialSlotWidget> {

    private final IO io;
    private @Nullable SpatialIngredient ingredient;
    private @Nullable IPanelHandler schemaPanel;

    public SpatialSlotWidget(IO io) {
        this.io = io;
        size(18);
        tooltipBuilder(this::buildTooltip);
        onMousePressed((context, button) -> {
            openSchema();
            return true;
        });
        setEnabled(false);
    }

    public void setIngredient(SpatialIngredient ingredient) {
        this.ingredient = ingredient;
        List<ItemStack> stacks = ingredient.getSortedBlockCounts()
                .stream()
                .map(entry -> new ItemStack(entry.getKey(), entry.getValue()))
                .toList();
        overlay(new ItemDrawable().items(stacks).asIcon().size(16));
        setEnabled(true);
    }

    private void openSchema() {
        if (schemaPanel == null) {
            schemaPanel = IPanelHandler.simple(getPanel(), (parent, player) -> buildSchemaPanel(parent), true);
        }
        schemaPanel.openPanel();
    }

    private ModularPanel<?> buildSchemaPanel(ModularPanel<?> recipePanel) {
        // recipe viewers only pass on clicks inside the recipe, so the panel has to cover it exactly
        assert ingredient != null;
        return new ModularPanel<>(getName() + "_schema")
                .pos(0, 0)
                .size(recipePanel.getArea().width, recipePanel.getArea().height)
                .background(GuiTextures.DISPLAY)
                .padding(2)
                .child(new SchemaWidget(new SpatialHatchPartMachine.SpatialAreaRenderer(ingredient))
                        .yaw(Mth.PI / 6)
                        .pitch(Mth.PI / 6)
                        .scale(3.5f * ingredient.getMaxDimension() / 2)
                        .full())
                .child(ButtonWidget.panelCloseButton());
    }

    private void buildTooltip(RichTooltip tooltip) {
        if (ingredient == null) return;
        var size = ingredient.getSize();
        tooltip.addLine(Component.translatable(io == IO.IN ?
                "spatialingredients.gui.recipe.spatial_input" :
                "spatialingredients.gui.recipe.spatial_output", size.getX(), size.getY(), size.getZ()));
        RichText row = new RichText();
        int icons = 0;
        for (var entry : ingredient.getBlockCounts().entrySet()) {
            if (entry.getKey().asItem() == Items.AIR) continue;
            if (icons > 0) row.space();
            row.addDrawable(new ItemDrawable(entry.getKey(), entry.getValue()).asIcon().size(16));
            icons++;
        }
        if (icons > 0) {
            int spaceWidth = Minecraft.getInstance().font.width(Text.SPACE);
            tooltip.addDrawableLine(row.asIcon().size(16 * icons + spaceWidth * (icons - 1), 16));
        }
        if (io == IO.IN && ingredient.getOrientations().size() > 1) {
            tooltip.addLine(Component.translatable("spatialingredients.gui.recipe.any_orientation"));
        }
        tooltip.addLine(Component.translatable("spatialingredients.gui.recipe.show_blocks"));
    }
}
