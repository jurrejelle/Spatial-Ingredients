package dev.jurrejelle.spatialingredients.gtbridge;

import dev.jurrejelle.spatialingredients.SpatialIngredients;
import dev.jurrejelle.spatialingredients.api.capability.recipe.SpatialRecipeCapability;
import dev.jurrejelle.spatialingredients.api.recipe.gui.SpatialRecipeUI;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.MULTIBLOCK;

public class SpatialRecipeTypes {

    public static final GTRecipeType LARGE_SPATIAL_RECIPES = GTRecipeTypes
            .register(SpatialIngredients.id("large_spatial_reactor"), MULTIBLOCK)
            .setMaxIOSize(1, 1, 0, 0)
            .setMaxSize(IO.IN, SpatialRecipeCapability.CAP, 1)
            .setMaxSize(IO.OUT, SpatialRecipeCapability.CAP, 1)
            .setEUIO(IO.IN)
            .UI(SpatialRecipeUI::addSpatialSlots);

    public static void init() {}
}
