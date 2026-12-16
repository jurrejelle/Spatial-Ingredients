package dev.jurrejelle.spatialingredients.api.recipe.gui;

import dev.jurrejelle.spatialingredients.api.capability.recipe.SpatialRecipeCapability;
import dev.jurrejelle.spatialingredients.api.recipe.ingredient.SpatialIngredient;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.gui.CapabilityContentBuilder;
import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeViewerWidget;
import com.gregtechceu.gtceu.api.recipe.gui.RecipeUIModifier;
import com.gregtechceu.gtceu.api.recipe.gui.RecipeViewerCapabilityLayoutBuilder;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.network.chat.Component;

import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.layout.Flow;

/**
 * Recipe viewer display of {@link SpatialRecipeCapability}.
 */
public class SpatialRecipeUI {

    public static final RecipeViewerCapabilityLayoutBuilder LAYOUT = (layout, widget, io) -> {
        var column = io == IO.IN ? widget.inputColumn : widget.outputColumn;
        var row = Flow.row();
        row.collapseDisabledChildren()
                .coverChildren();
        for (int i = 0; i < layout.getRecipeType().getMaxSlots(SpatialRecipeCapability.CAP, io); i++) {
            row.child(new SpatialSlotWidget(io)
                    .name(GTRecipeViewerWidget.capabilityWidgetName(SpatialRecipeCapability.CAP, io, i)));
        }
        column.coverChildren()
                .child(row);
    };

    public static final CapabilityContentBuilder CONTENT = (widget, content, io, perTick, recipeType, recipe,
                                                            chanceTier, recipeTier) -> {
        if (widget instanceof SpatialSlotWidget slot) {
            slot.setIngredient(SpatialRecipeCapability.CAP.of(content.content()));
        }
    };

    public static final RecipeUIModifier TEXT_MODIFIER = (recipe, widget) -> {
        if (recipe.data.getBoolean(SpatialIngredient.ALLOW_OVERLAP_TAG))
            widget.textComponents
                    .child(new TextWidget<>(Component.translatable("spatialingredients.gui.recipe.allows_overlap")));
    };

    /**
     * Adds the spatial slots to every recipe type that allows spatial ingredients, unless it has its own.
     */
    public static void registerDefaults() {
        for (GTRecipeType type : GTRegistries.RECIPE_TYPES) {
            if (type.getMaxInputs(SpatialRecipeCapability.CAP) == 0 &&
                    type.getMaxOutputs(SpatialRecipeCapability.CAP) == 0) {
                continue;
            }
            var info = type.getUiLayout().capabilityInfo(SpatialRecipeCapability.CAP);
            if (info.recipeViewerLayoutBuilder == null) info.recipeViewerLayoutBuilder = LAYOUT;
            if (info.capabilityWidgetBuilder == null) info.capabilityWidgetBuilder = CONTENT;
            type.getUiLayout().getRecipeUIModifiers().add(TEXT_MODIFIER);
        }
    }
}
