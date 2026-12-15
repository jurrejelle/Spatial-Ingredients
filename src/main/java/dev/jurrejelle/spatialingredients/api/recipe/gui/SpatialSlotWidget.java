package dev.jurrejelle.spatialingredients.api.recipe.gui;

import dev.jurrejelle.spatialingredients.api.recipe.ingredient.SpatialIngredient;
import dev.jurrejelle.spatialingredients.common.machine.multiblock.part.SpatialHatchPartMachine;

import com.gregtechceu.gtceu.api.capability.recipe.IO;

import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Items;

import brachy.modularui.api.IPanelHandler;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.drawable.ItemDrawable;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.RichTooltip;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.SchemaWidget;
import org.jetbrains.annotations.Nullable;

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
        overlay(new ItemDrawable(Items.GRASS_BLOCK).asIcon().size(16));
        tooltipBuilder(this::buildTooltip);
        onMousePressed((context, button) -> {
            openSchema();
            return true;
        });
        setEnabled(false);
    }

    public void setIngredient(SpatialIngredient ingredient) {
        this.ingredient = ingredient;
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
        return new ModularPanel<>(getName() + "_schema")
                .pos(0, 0)
                .size(recipePanel.getArea().width, recipePanel.getArea().height)
                .background(GuiTextures.DISPLAY)
                .padding(2)
                .child(new SchemaWidget(new SpatialHatchPartMachine.SpatialAreaRenderer(ingredient))
                        .yaw(Mth.PI / 6)
                        .full())
                .child(ButtonWidget.panelCloseButton());
    }

    private void buildTooltip(RichTooltip tooltip) {
        if (ingredient == null) return;
        var size = ingredient.getSize();
        tooltip.addLine(Component.translatable(io == IO.IN ?
                "spatialingredients.gui.recipe.spatial_input" :
                "spatialingredients.gui.recipe.spatial_output", size.getX(), size.getY(), size.getZ()));
        ingredient.getBlockCounts().forEach((block, count) -> tooltip
                .addLine(Component.literal(count + "x ").append(block.getName())));
        if (io == IO.IN && ingredient.getOrientations().size() > 1) {
            tooltip.addLine(Component.translatable("spatialingredients.gui.recipe.any_orientation"));
        }
        tooltip.addLine(Component.translatable("spatialingredients.gui.recipe.show_blocks"));
    }
}
