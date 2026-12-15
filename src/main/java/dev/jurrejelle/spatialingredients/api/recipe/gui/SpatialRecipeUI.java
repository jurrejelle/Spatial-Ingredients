package dev.jurrejelle.spatialingredients.api.recipe.gui;

import dev.jurrejelle.spatialingredients.api.capability.recipe.SpatialRecipeCapability;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.recipe.gui.CapabilityContentBuilder;
import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeTypeUILayout;
import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeViewerWidget;
import com.gregtechceu.gtceu.api.recipe.gui.RecipeViewerCapabilityLayoutBuilder;

/**
 * Recipe viewer display of {@link SpatialRecipeCapability}.
 */
public class SpatialRecipeUI {

    public static final RecipeViewerCapabilityLayoutBuilder LAYOUT = (layout, widget, io) -> {
        var column = io == IO.IN ? widget.inputColumn : widget.outputColumn;
        column.collapseDisabledChildren();
        for (int i = 0; i < layout.getRecipeType().getMaxSlots(SpatialRecipeCapability.CAP, io); i++) {
            column.child(new SpatialSlotWidget(io)
                    .name(GTRecipeViewerWidget.capabilityWidgetName(SpatialRecipeCapability.CAP, io, i)));
        }
    };

    public static final CapabilityContentBuilder CONTENT = (widget, content, io, perTick, recipeType, recipe,
                                                            chanceTier, recipeTier) -> {
        if (widget instanceof SpatialSlotWidget slot) {
            slot.setIngredient(SpatialRecipeCapability.CAP.of(content.content()));
        }
    };

    /**
     * Adds the spatial slots to a recipe type's UI. Recipe types need this in addition to a max size for the
     * capability:
     * {@code .UI(SpatialRecipeUI::addSpatialSlots)}
     */
    public static GTRecipeTypeUILayout.Builder addSpatialSlots(GTRecipeTypeUILayout.Builder builder) {
        return builder
                .setRecipeViewerLayoutCapabilityLayoutBuilder(SpatialRecipeCapability.CAP, LAYOUT)
                .setCapabilityContentBuilder(SpatialRecipeCapability.CAP, CONTENT);
    }
}
